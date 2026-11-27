// A Durable Object namespace for tests: real QuotaWindow objects over in-memory storage, each running one request at
// a time, as Cloudflare runs them; and PromptLayer and Claude stand-ins.
import { readFileSync } from "node:fs";
import { forgetTemplate } from "../src/index.js";
import { QuotaWindow } from "../src/quota_window.js";

class MemoryStorage {
  constructor() {
    this.map = new Map();
  }
  async get(key) {
    return structuredClone(this.map.get(key));
  }
  async put(key, value) {
    this.map.set(key, structuredClone(value));
  }
}

class FakeObject {
  constructor(env) {
    this.storage = new MemoryStorage();
    this.object = new QuotaWindow({ storage: this.storage }, env);
    this.queue = Promise.resolve();
  }
  fetch(url, init) {
    const run = () => this.object.fetch(new Request(url, init));
    const next = this.queue.then(run, run);
    this.queue = next.catch(() => {});
    return next;
  }
}

export class FakeNamespace {
  constructor() {
    this.objects = new Map();
    this.env = null;
  }
  idFromName(name) {
    return { name };
  }
  get(id) {
    if (!this.objects.has(id.name)) this.objects.set(id.name, new FakeObject(this.env));
    return this.objects.get(id.name);
  }
}

export const SECRET = "test-secret-that-is-at-least-32-chars-long";
export const NOW = 1_795_700_000_000;
export const HOUR = 3_600_000;

const TEMPLATE = readFileSync(new URL("../contract/promptlayer_companion.json", import.meta.url), "utf8");
export const STREAM = readFileSync(new URL("../../../core/src/test/resources/claude/stream_live_chupi.txt", import.meta.url), "utf8");

/**
 * PromptLayer and Claude for tests: every call is recorded in `calls`, and `claude` lists the answers Claude gives in
 * turn (a status, or "network" for a broken connection); after the list runs out it streams STREAM.
 */
export function fakeNet() {
  const net = { calls: [], claude: [], promptLayer: 200 };
  net.fetch = async (url, init) => {
    net.calls.push({ url, init });
    if (url.startsWith("https://api.promptlayer.com/")) {
      return net.promptLayer === 200 ? new Response(TEMPLATE, { status: 200 }) : new Response("{}", { status: net.promptLayer });
    }
    const next = net.claude.shift() ?? 200;
    if (next === "network") throw new TypeError("network");
    if (next === 200) return new Response(STREAM, { status: 200, headers: { "content-type": "text/event-stream" } });
    const type = next === 529 ? "overloaded_error" : next === 429 ? "rate_limit_error" : "api_error";
    return new Response(JSON.stringify({ type: "error", error: { type, message: "x" } }), { status: next });
  };
  return net;
}

/** An env like a deployed gate's, with both AI keys, a clock the test moves, and fake PromptLayer and Claude. */
export function fakeEnv(vars = {}) {
  forgetTemplate();
  const ns = new FakeNamespace();
  const clock = { now: NOW };
  const net = fakeNet();
  const env = {
    QUOTA: ns,
    HEADSET_ID_SECRET: SECRET,
    ANTHROPIC_API_KEY: "test-anthropic-key",
    PROMPTLAYER_API_KEY: "test-promptlayer-key",
    TEST_CLOCK: () => clock.now,
    TEST_FETCH: net.fetch,
    TEST_SLEEP: async () => {},
    ...vars,
  };
  ns.env = env;
  return { env, clock, net };
}

export const HEADSET = "a".repeat(64);
export const OTHER_HEADSET = "b".repeat(64);

export const ASK_BODY = readFileSync(new URL("../contract/ask_request.json", import.meta.url), "utf8");

export function request(path, { method = "GET", headset = HEADSET, headers = {}, body } = {}) {
  const h = { ...headers };
  if (headset !== null) h["X-WorldHop-Headset"] = headset;
  return new Request("https://gate.example" + path, { method, headers: h, body: method === "POST" ? (body ?? ASK_BODY) : undefined });
}
