// Chupi's questions in a rolling window (D53): pure functions over the times, in ms on the gate's clock, when
// questions were counted. QuotaWindow (a Durable Object) keeps the times; nothing here reads a clock.

/**
 * The counted times still inside the window that ends at `now`, oldest first. A time after `now` (the clock stepped
 * back) still counts: the window errs toward counting, never toward a free question.
 */
export function kept(times, now, windowMs) {
  return (Array.isArray(times) ? times : [])
    .filter((t) => Number.isFinite(t) && t > now - windowMs)
    .sort((a, b) => a - b);
}

/**
 * What the window holds at `now`: `used`, `left` = max(0, limit - used), and `nextFreeAt`, when `left` next grows
 * (null while nothing is counted). With `left` 0 that's when enough of the oldest have aged out to free one, so a
 * limit lowered below what's counted still waits for them. It's never more than a window after `now`.
 */
export function view(times, now, limit, windowMs) {
  const k = kept(times, now, windowMs);
  const used = k.length;
  const left = Math.max(0, limit - used);
  let nextFreeAt = null;
  if (used > 0) {
    const oldest = left > 0 ? k[0] : k[used - limit];
    nextFreeAt = Math.min(Math.max(oldest + windowMs, now + 1), now + windowMs);
  }
  return { used, left, nextFreeAt, now };
}

/**
 * Counts one question at `now` if the window has room. The answer's `times` are what to store: the window's own,
 * pruned, plus `now` when it was counted (`ok`). A full window counts nothing.
 */
export function reserve(times, now, limit, windowMs) {
  const k = kept(times, now, windowMs);
  if (k.length >= limit) return { ok: false, at: null, times: k, view: view(k, now, limit, windowMs) };
  const next = [...k, now];
  return { ok: true, at: now, times: next, view: view(next, now, limit, windowMs) };
}

/** Gives back one question counted at `at`, for a request Claude never took. Unknown times give back nothing. */
export function release(times, at) {
  const list = Array.isArray(times) ? times : [];
  const i = list.indexOf(at);
  if (i < 0) return { ok: false, times: list };
  return { ok: true, times: list.filter((_, j) => j !== i) };
}
