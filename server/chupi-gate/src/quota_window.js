import { kept, release, reserve, view } from "./quota.js";

const KEY = "times";

/**
 * One rolling window of counted questions (D53), named by the gate: a headset's (`h:<hmac>`), an address's
 * (`a:<hmac>`) or every headset's together (`global`). A Durable Object runs one request at a time, and while it waits
 * on its own storage no other request starts (its input gates), so a reserve's check and its write can't interleave
 * with another's: a window never holds more than its limit, however many requests arrive at once.
 *
 * Its clock is the gate's (`Date.now()` on Cloudflare's machine). Nothing a request carries says what time it is.
 * Tests pass `env.TEST_CLOCK`, a function; a deployed gate's settings are strings, so they can't set it.
 */
export class QuotaWindow {
  constructor(state, env) {
    this.state = state;
    this.env = env;
  }

  now() {
    return typeof this.env?.TEST_CLOCK === "function" ? this.env.TEST_CLOCK() : Date.now();
  }

  async fetch(request) {
    const { pathname } = new URL(request.url);
    const body = await request.json();
    const { limit, windowMs } = body;
    if (!Number.isInteger(limit) || limit < 1 || !Number.isInteger(windowMs) || windowMs < 1) {
      return Response.json({ error: "gate" }, { status: 500 });
    }
    const stored = (await this.state.storage.get(KEY)) ?? [];
    const now = this.now();
    switch (pathname) {
      case "/peek":
        return Response.json(view(stored, now, limit, windowMs));
      case "/reserve": {
        const r = reserve(stored, now, limit, windowMs);
        if (r.ok) await this.state.storage.put(KEY, r.times);
        return Response.json({ ok: r.ok, at: r.at, ...r.view });
      }
      case "/release": {
        const r = release(kept(stored, now, windowMs), body.at);
        if (r.ok) await this.state.storage.put(KEY, r.times);
        return Response.json({ ok: r.ok, ...view(r.times, now, limit, windowMs) });
      }
      default:
        return Response.json({ error: "not_found" }, { status: 404 });
    }
  }
}
