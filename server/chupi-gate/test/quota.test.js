import assert from "node:assert/strict";
import { test } from "node:test";
import { kept, release, reserve, view } from "../src/quota.js";

const HOUR = 3_600_000;
const DAY = 24 * HOUR;
const NOW = 1_795_700_000_000;

test("a window keeps the last 24 hours and counts toward the limit", () => {
  const times = [NOW - DAY, NOW - DAY + 1, NOW - HOUR];
  assert.deepEqual(kept(times, NOW, DAY), [NOW - DAY + 1, NOW - HOUR]);
  assert.deepEqual(view(times, NOW, 3, DAY), { used: 2, left: 1, nextFreeAt: NOW + 1, now: NOW });
});

test("an empty window has every question and no next", () => {
  assert.deepEqual(view([], NOW, 3, DAY), { used: 0, left: 3, nextFreeAt: null, now: NOW });
  assert.deepEqual(view(undefined, NOW, 3, DAY), { used: 0, left: 3, nextFreeAt: null, now: NOW });
});

test("reserve counts up to the limit and never past it", () => {
  let times = [];
  for (let i = 0; i < 3; i++) {
    const r = reserve(times, NOW + i, 3, DAY);
    assert.equal(r.ok, true);
    times = r.times;
  }
  const fourth = reserve(times, NOW + 10, 3, DAY);
  assert.equal(fourth.ok, false);
  assert.equal(fourth.view.left, 0);
  assert.equal(fourth.view.nextFreeAt, NOW + DAY);
  assert.equal(fourth.times.length, 3);
});

test("the oldest question frees up exactly a window after it was asked", () => {
  const times = [NOW, NOW + HOUR, NOW + 2 * HOUR];
  assert.equal(reserve(times, NOW + DAY - 1, 3, DAY).ok, false);
  const r = reserve(times, NOW + DAY, 3, DAY);
  assert.equal(r.ok, true);
  assert.deepEqual(r.times, [NOW + HOUR, NOW + 2 * HOUR, NOW + DAY]);
});

test("a clock that steps back still counts what was asked", () => {
  const times = [NOW + HOUR];
  const v = view(times, NOW, 3, DAY);
  assert.equal(v.used, 1);
  assert.ok(v.nextFreeAt <= NOW + DAY);
});

test("a limit lowered below what's counted waits for enough to age out", () => {
  const times = [NOW - 3 * HOUR, NOW - 2 * HOUR, NOW - HOUR];
  const v = view(times, NOW, 2, DAY);
  assert.equal(v.left, 0);
  assert.equal(v.nextFreeAt, NOW - 2 * HOUR + DAY);
});

test("release gives back one counted time, and only a known one", () => {
  assert.deepEqual(release([NOW, NOW, NOW + 1], NOW), { ok: true, times: [NOW, NOW + 1] });
  assert.deepEqual(release([NOW], NOW + 5), { ok: false, times: [NOW] });
});

test("junk in storage never frees a question", () => {
  assert.deepEqual(kept([NaN, "x", null, NOW], NOW, DAY), [NOW]);
});
