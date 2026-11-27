// World Hop's gate for Chupi (D53, D54): the only place that counts Chupi's questions and the only place that holds
// Chupi's AI keys. A Cloudflare Worker with one Durable Object class, QuotaWindow. No dependencies.
//
//   GET  /v1/chupi/quota  this headset's questions: contract version 1 (contract/quota_*.json)
//   POST /v1/chupi/ask    one question: counted first, then Claude's answer streamed back (contract/ask_request.json)
//
// Every request names its headset with X-WorldHop-Headset: 64 hex characters, the app's HeadsetId (a SHA-256 of the
// headset's ANDROID_ID, never the raw value). The gate keys its count on an HMAC of that ID with HEADSET_ID_SECRET, so
// what it stores names no headset outside it. Any doubt (a missing secret, a setting out of bounds, an exception)
// refuses: the gate fails closed.

import { Refused, chatBody, checkConversation, claudeHeaders, CLAUDE_URL, LIMITS, parseTemplate, prepare, promptLayerRequest } from "./chat.js";
import { QuotaWindow } from "./quota_window.js";

export { QuotaWindow };

export const QUOTA_PATH = "/v1/chupi/quota";
export const ASK_PATH = "/v1/chupi/ask";
export const HEADSET_HEADER = "X-WorldHop-Headset";
export const CONTRACT_VERSION = 1;

/**
 * Whether the gate takes questions at all. A constant, not a setting (D53): turning it off is a code change and a
 * deploy. Since D54 it's on; the gate still takes none without both AI keys, and PAUSE_ASKS="true" pauses every
 * question at once from the dashboard (a setting that can only close the gate, never open it).
 */
export const ASK_OPEN = true;

const GLOBAL = "global";
const HOUR_MS = 3_600_000;
const TEMPLATE_TTL_MS = 10 * 60_000;
const RETRY_DELAY_MS = 2_000;
const OVERLOADED_STATUS = 529;

const DEFAULTS = { HEADSET_LIMIT: 3, WINDOW_HOURS: 24, ADDRESS_LIMIT: 12, GLOBAL_LIMIT: 300 };
const BOUNDS = { HEADSET_LIMIT: [1, 100], WINDOW_HOURS: [1, 168], ADDRESS_LIMIT: [1, 10_000], GLOBAL_LIMIT: [1, 100_000] };
const MIN_SECRET_CHARS = 32;

export default { fetch: handle };

export async function handle(request, env) {
  const { pathname } = new URL(request.url);
  try {
    if (pathname === QUOTA_PATH) return request.method === "GET" ? await quota(request, env) : refuse(405, "method");
    if (pathname === ASK_PATH) return request.method === "POST" ? await ask(request, env) : refuse(405, "method");
    return refuse(404, "not_found");
  } catch {
    return refuse(500, "gate");
  }
}

/**
 * The gate's settings, from its `[vars]` (wrangler.toml) and its secrets, or null when one is missing or out of
 * bounds. A window is shared by every limit: a headset's, an address's and everyone's together. [ai] holds the AI keys
 * and the template's name and label, or null without both keys (then no question is taken).
 */
export function settings(env) {
  if (typeof env?.HEADSET_ID_SECRET !== "string" || env.HEADSET_ID_SECRET.length < MIN_SECRET_CHARS) return null;
  const out = {};
  for (const [name, fallback] of Object.entries(DEFAULTS)) {
    const raw = env[name];
    const value = raw === undefined || raw === "" ? fallback : Number(raw);
    const [lo, hi] = BOUNDS[name];
    if (!Number.isInteger(value) || value < lo || value > hi) return null;
    out[name] = value;
  }
  const key = (name) => (typeof env[name] === "string" && env[name].trim() !== "" ? env[name].trim() : null);
  const anthropic = key("ANTHROPIC_API_KEY");
  const promptLayer = key("PROMPTLAYER_API_KEY");
  return {
    headsetLimit: out.HEADSET_LIMIT,
    windowMs: out.WINDOW_HOURS * HOUR_MS,
    addressLimit: out.ADDRESS_LIMIT,
    globalLimit: out.GLOBAL_LIMIT,
    secret: env.HEADSET_ID_SECRET,
    paused: env.PAUSE_ASKS === "true",
    ai:
      anthropic && promptLayer
        ? { anthropic, promptLayer, name: key("PROMPT_NAME") ?? "globehop-companion", label: key("PROMPT_LABEL") ?? "prod" }
        : null,
  };
}

const open = (s) => ASK_OPEN && s.ai !== null;

async function quota(request, env) {
  const s = settings(env);
  if (!s) return refuse(500, "not_configured");
  const headset = await headsetName(request, s.secret);
  if (!headset) return refuse(400, "bad_headset");
  const [h, g] = await Promise.all([
    call(env, headset, "/peek", s.headsetLimit, s.windowMs),
    call(env, GLOBAL, "/peek", s.globalLimit, s.windowMs),
  ]);
  return answer(200, {
    version: CONTRACT_VERSION,
    open: open(s),
    limit: s.headsetLimit,
    window_ms: s.windowMs,
    used: h.used,
    left: h.left,
    now: h.now,
    next_free_at: h.nextFreeAt,
    paused: s.paused || g.left === 0,
  });
}

/**
 * One question to Chupi, in this order, each step refusing before anything is spent:
 * 1. the headset's ID, the gate's state (closed without the AI keys: `403 not_open`; `PAUSE_ASKS`: `503 paused`);
 * 2. the body: at most MAX_BODY_BYTES (`413 too_large`), a conversation as the app builds it (`400 bad_conversation`);
 * 3. the count, atomically in the headset's, the address's and everyone's windows (`429 used_up` with when the next
 *    frees up; `503 paused` for the address's or everyone's);
 * 4. the template from PromptLayer (`502 prompt`) and Claude (`502 claude` with its status and error type), retried
 *    once after RETRY_DELAY_MS for an overload. A question Claude never took is given back.
 * Then Claude's stream goes back to the app as it comes (text/event-stream). A stream that breaks later stays counted.
 */
async function ask(request, env) {
  const s = settings(env);
  if (!s) return refuse(500, "not_configured");
  const headset = await headsetName(request, s.secret);
  if (!headset) return refuse(400, "bad_headset");
  if (!open(s)) return refuse(403, "not_open");
  if (s.paused) return refuse(503, "paused");

  const text = await request.text();
  if (new TextEncoder().encode(text).length > LIMITS.MAX_BODY_BYTES) return refuse(413, "too_large");
  let messages;
  try {
    messages = checkConversation(JSON.parse(text));
  } catch (e) {
    return answer(400, { error: "bad_conversation", detail: e instanceof Refused ? e.detail : "json" });
  }

  const windows = await windowsFor(request, s);
  const counted = await reserveAll(env, windows);
  if (!counted.ok) {
    if (counted.full === headset) return answer(429, { error: "used_up", now: counted.view.now, next_free_at: counted.view.nextFreeAt });
    return refuse(503, "paused");
  }

  const deps = depsOf(env);
  let prompt;
  try {
    prompt = prepare(await template(s.ai, deps));
  } catch (e) {
    await releaseAll(env, counted.taken);
    forgetTemplate();
    return answer(502, { error: "prompt", detail: e instanceof Refused ? e.detail : "fetch" });
  }

  const body = chatBody(prompt, messages);
  let reply;
  try {
    reply = await deps.fetch(CLAUDE_URL, { method: "POST", headers: claudeHeaders(s.ai.anthropic), body });
    if (!reply.ok && (await overloaded(reply))) {
      await deps.sleep(RETRY_DELAY_MS);
      reply = await deps.fetch(CLAUDE_URL, { method: "POST", headers: claudeHeaders(s.ai.anthropic), body });
    }
  } catch {
    await releaseAll(env, counted.taken);
    return answer(502, { error: "claude", status: 0, type: "network" });
  }
  if (!reply.ok) {
    await releaseAll(env, counted.taken);
    return answer(502, { error: "claude", status: reply.status, type: await errorType(reply) });
  }
  const headers = { "content-type": "text/event-stream; charset=utf-8", "cache-control": "no-store", "x-chupi-model": prompt.model };
  if (prompt.substitutedFrom) headers["x-chupi-substituted-from"] = prompt.substitutedFrom;
  if (prompt.promptVersion !== null) headers["x-chupi-prompt-version"] = String(prompt.promptVersion);
  return new Response(reply.body, { status: 200, headers });
}

/** Tests pass `env.TEST_FETCH` and `env.TEST_SLEEP`, functions; a deployed gate's settings are strings, so they can't. */
function depsOf(env) {
  return {
    fetch: typeof env.TEST_FETCH === "function" ? env.TEST_FETCH : (url, init) => fetch(url, init),
    sleep: typeof env.TEST_SLEEP === "function" ? env.TEST_SLEEP : (ms) => new Promise((r) => setTimeout(r, ms)),
    now: typeof env.TEST_CLOCK === "function" ? env.TEST_CLOCK : () => Date.now(),
  };
}

let kept = null;

/** The template, kept TEMPLATE_TTL_MS in this isolate (PromptLayerSource's rule). */
async function template(ai, deps) {
  const now = deps.now();
  if (kept && kept.key === ai.name + "@" + ai.label && now - kept.at < TEMPLATE_TTL_MS) return kept.template;
  const { url, init } = promptLayerRequest(ai.promptLayer, ai.name, ai.label);
  const reply = await deps.fetch(url, init);
  if (!reply.ok) throw new Refused("http_" + reply.status);
  const parsed = parseTemplate(await reply.json(), ai.name);
  kept = { key: ai.name + "@" + ai.label, at: now, template: parsed };
  return parsed;
}

/** A template that broke a rule may be fixed by the next question: fetch it again then. */
export function forgetTemplate() {
  kept = null;
}

async function overloaded(reply) {
  if (reply.status === OVERLOADED_STATUS) return true;
  return (await errorType(reply.clone())) === "overloaded_error";
}

async function errorType(reply) {
  try {
    const json = await reply.json();
    return typeof json?.error?.type === "string" ? json.error.type : null;
  } catch {
    return null;
  }
}

/**
 * The windows one question counts against, in the order they're counted: the headset's, its address's (a forged
 * headset ID still comes from somewhere) and everyone's together.
 */
export async function windowsFor(request, s) {
  const headset = await headsetName(request, s.secret);
  if (!headset) return null;
  const address = request.headers.get("CF-Connecting-IP") ?? "unknown";
  return [
    { name: headset, limit: s.headsetLimit, windowMs: s.windowMs },
    { name: "a:" + (await hmacHex(s.secret, "address:" + address)), limit: s.addressLimit, windowMs: s.windowMs },
    { name: GLOBAL, limit: s.globalLimit, windowMs: s.windowMs },
  ];
}

/**
 * Counts one question in every window, or in none: when one is full, those already counted are given back, and the
 * answer names the full one. Each window counts atomically (QuotaWindow), so no window ever passes its limit; a gate
 * that dies between two windows leaves the first one counted, erring toward fewer questions, never more.
 */
export async function reserveAll(env, windows) {
  const taken = [];
  for (const w of windows) {
    const r = await call(env, w.name, "/reserve", w.limit, w.windowMs);
    if (!r.ok) {
      await releaseAll(env, taken);
      return { ok: false, full: w.name, view: r, taken: [] };
    }
    taken.push({ ...w, at: r.at });
  }
  return { ok: true, full: null, taken };
}

/** Gives back what reserveAll counted, for a request Claude never took. */
export async function releaseAll(env, taken) {
  for (const t of taken) await call(env, t.name, "/release", t.limit, t.windowMs, { at: t.at });
}

async function call(env, name, path, limit, windowMs, extra = {}) {
  const stub = env.QUOTA.get(env.QUOTA.idFromName(name));
  const reply = await stub.fetch("https://quota" + path, {
    method: "POST",
    headers: { "content-type": "application/json" },
    body: JSON.stringify({ limit, windowMs, ...extra }),
  });
  if (!reply.ok) throw new Error("quota window " + reply.status);
  return reply.json();
}

/** `h:` and the HMAC of the request's headset ID, or null for a missing or malformed one. */
export async function headsetName(request, secret) {
  const id = request.headers.get(HEADSET_HEADER);
  if (typeof id !== "string" || !/^[0-9a-f]{64}$/.test(id)) return null;
  return "h:" + (await hmacHex(secret, "headset:" + id));
}

async function hmacHex(secret, text) {
  const enc = new TextEncoder();
  const key = await crypto.subtle.importKey("raw", enc.encode(secret), { name: "HMAC", hash: "SHA-256" }, false, ["sign"]);
  const mac = new Uint8Array(await crypto.subtle.sign("HMAC", key, enc.encode(text)));
  return Array.from(mac, (b) => b.toString(16).padStart(2, "0")).join("");
}

function answer(status, body) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "content-type": "application/json; charset=utf-8", "cache-control": "no-store" },
  });
}

function refuse(status, code) {
  return answer(status, { error: code });
}
