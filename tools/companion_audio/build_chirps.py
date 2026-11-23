"""Synthesize Chupi's placeholder sounds (D50, C2): app/src/main/assets/audio/chupi/.

  python -I tools/companion_audio/build_chirps.py [--out app/src/main/assets/audio/chupi] [--audition <file.wav>]
  python -I tools/companion_audio/build_chirps.py --self-test [--out <dir>]

Standard library only. Every sound in docs/prompts/companion_lines.md ("Chupi's sounds"), each with variants so it never
repeats exactly, as 16-bit mono WAV at RATE, named PH_chupi_<sound>_<n>.wav (placeholders: recorded sounds replace
them file for file). sounds.json lists each sound's files, their lengths in ms and whether it loops; the app reads it,
so a recorded set may have other files or counts.

  - talking is phrases, one per sentence: talk_<short|medium|long>_<statement|question|exclaim>, about 0.55, 1.15 and
    1.9 s, rising at the end of a question and brighter at the end of an exclamation;
  - the loops (thinking, wing_hover, wing_dart) are mixed round their own length, so they repeat without a seam;
  - one-shots start and end silent, and every sound is levelled to its kind's loudness (LOUDNESS).

--audition writes one file with every sound in order (the loops three times) and a .txt of what plays when.
"""
import json
import math
import os
import random
import struct
import sys
import wave

RATE = 32000
NYQUIST_GUARD = 0.45 * RATE
DEFAULT_OUT = os.path.join("app", "src", "main", "assets", "audio", "chupi")
PEAK_CEILING = 10 ** (-1.0 / 20)  # -1 dBFS
MAX_TOTAL_BYTES = 4_500_000

# active RMS (dBFS) each kind of sound is levelled to
LOUDNESS = {"chirp": -17.0, "talk": -18.0, "thinking": -25.0, "sleepy": -24.0, "wing_hover": -34.0,
            "wing_dart": -30.0, "whoosh": -24.0}


# ---------------------------------------------------------------- building blocks
def smooth(x):
    x = min(1.0, max(0.0, x))
    return x * x * (3 - 2 * x)


def pitch_at(shape, f0, f1, u):
    if shape == "exp":
        return f0 * (f1 / f0) ** u
    if shape == "ease":
        return f0 * (f1 / f0) ** smooth(u)
    if shape == "arch":  # up to f1 and back toward f0
        return f0 + (f1 - f0) * math.sin(math.pi * u)
    if shape == "late":  # holds, then turns up (a question's end)
        return f0 * (f1 / f0) ** (u ** 2.2)
    return f0 + (f1 - f0) * u


def chirp(f0, f1, dur, shape="exp", amp=1.0, attack=0.12, release=0.4, harm=(1.0, 0.22, 0.06),
          vib_hz=0.0, vib=0.0, trem_hz=0.0, trem=0.0):
    """One bird note: a pitch glide with a few harmonics, a smooth attack and a curved release."""
    n = max(1, int(dur * RATE))
    out = [0.0] * n
    ph = 0.0
    att = max(attack, 0.003 / dur)
    rel = max(release, 0.004 / dur)
    for i in range(n):
        u = i / n
        f = pitch_at(shape, f0, f1, u)
        if vib:
            f *= 1.0 + vib * math.sin(2 * math.pi * vib_hz * i / RATE)
        ph += 2 * math.pi * f / RATE
        env = smooth(u / att) * smooth((1.0 - u) / rel) ** 1.4
        if trem:
            env *= 1.0 - trem * (0.5 - 0.5 * math.cos(2 * math.pi * trem_hz * i / RATE))
        s = 0.0
        for k, h in enumerate(harm, 1):
            if h and k * f < NYQUIST_GUARD:
                s += h * math.sin(k * ph)
        out[i] = amp * env * s
    return out


def noise_band(n, rng, lo_hz, hi_hz, periodic=False):
    """Band-limited noise: white noise through a two-pole low-pass and a one-pole high-pass. With periodic, the filters
    run over the buffer twice and the second pass is kept, so the result repeats without a seam."""
    white = [rng.uniform(-1, 1) for _ in range(n)]
    a_lp = math.exp(-2 * math.pi * hi_hz / RATE)
    a_hp = math.exp(-2 * math.pi * lo_hz / RATE)
    out = [0.0] * n
    y1 = y2 = hp_x = hp_y = 0.0
    for pass_ in range(2 if periodic else 1):
        for i in range(n):
            y1 = (1 - a_lp) * white[i] + a_lp * y1
            y2 = (1 - a_lp) * y1 + a_lp * y2
            hp_y = a_hp * (hp_y + y2 - hp_x)
            hp_x = y2
            out[i] = hp_y
    peak = max(abs(v) for v in out) or 1.0
    return [v / peak for v in out]


def place(dst, src, at, gain=1.0, wrap=False):
    start = int(at * RATE)
    n = len(dst)
    for i, v in enumerate(src):
        j = start + i
        if wrap:
            dst[j % n] += gain * v
        elif j < n:
            dst[j] += gain * v
        else:
            dst.append(gain * v)
            n += 1
    return dst


def seq(parts, lead=0.004, tail=0.02):
    """Notes and gaps in order: each part is a list of samples or a float (seconds of silence)."""
    out = [0.0] * int(lead * RATE)
    for p in parts:
        out.extend([0.0] * int(p * RATE) if isinstance(p, float) else p)
    out.extend([0.0] * int(tail * RATE))
    return out


def level(samples, kind):
    """Scale to the kind's active loudness (RMS over the 10 ms windows that aren't near-silent), then cap the peak."""
    win = RATE // 100
    rms = [math.sqrt(sum(v * v for v in samples[i:i + win]) / win) for i in range(0, len(samples) - win + 1, win)]
    top = max(rms) if rms else 0.0
    active = [r for r in rms if r > top * 0.1] or [top]
    current = math.sqrt(sum(r * r for r in active) / len(active)) or 1e-9
    gain = 10 ** (LOUDNESS[kind] / 20) / current
    peak = max(abs(v) for v in samples) * gain
    if peak > PEAK_CEILING:
        gain *= PEAK_CEILING / peak
    return [v * gain for v in samples]


# ---------------------------------------------------------------- the sounds
def vary(rng, x, spread):
    return x * rng.uniform(1 - spread, 1 + spread)


def s_greeting(rng):
    k = rng.uniform(0.92, 1.1)
    parts = []
    if rng.random() < 0.4:
        parts += [chirp(3.4e3 * k, 3.0e3 * k, 0.03, amp=0.5), 0.025]
    parts += [chirp(2.6e3 * k, 3.5e3 * k, vary(rng, 0.09, 0.15), "ease"), vary(rng, 0.04, 0.2),
              chirp(3.9e3 * k, 5.3e3 * k, vary(rng, 0.14, 0.15), "arch", vib_hz=28, vib=0.015)]
    return seq(parts)


def s_goodbye(rng):
    k = rng.uniform(0.9, 1.08)
    return seq([chirp(4.4e3 * k, 3.8e3 * k, vary(rng, 0.11, 0.15), "lin"), vary(rng, 0.05, 0.2),
                chirp(3.4e3 * k, 2.2e3 * k, vary(rng, 0.19, 0.15), "exp", release=0.55, vib_hz=7, vib=0.02)])


def s_happy(rng):
    notes = rng.randint(6, 9)
    lo, hi = vary(rng, 2.8e3, 0.06), vary(rng, 4.9e3, 0.06)
    parts = []
    for j in range(notes):
        base = lo * (hi / lo) ** (j / (notes - 1))
        parts += [chirp(base * 0.9, base * 1.12, vary(rng, 0.032, 0.12), "exp", amp=0.8 + 0.2 * j / notes),
                  vary(rng, 0.014, 0.25)]
    return seq(parts[:-1])


def s_excited(rng):
    notes = rng.randint(10, 13)
    hi, lo = vary(rng, 5.4e3, 0.05), vary(rng, 2.7e3, 0.06)
    parts = []
    for j in range(notes):
        base = hi * (lo / hi) ** (j / (notes - 1))
        parts += [chirp(base * 1.1, base * 0.92, vary(rng, 0.028, 0.12), "arch"), vary(rng, 0.011, 0.25)]
    parts += [0.03, chirp(3.0e3, vary(rng, 5.6e3, 0.05), 0.12, "ease")]
    out = seq(parts)
    flutter = noise_band(int(0.35 * RATE), rng, 400, 2200)
    for i in range(len(flutter)):
        u = i / len(flutter)
        flutter[i] *= (0.5 - 0.5 * math.cos(2 * math.pi * 48 * i / RATE)) * smooth(u / 0.15) * smooth((1 - u) / 0.5)
    return place(out, flutter, 0.0, gain=0.18)


def s_curious(rng):
    k = rng.uniform(0.9, 1.1)
    parts = []
    if rng.random() < 0.35:
        parts += [chirp(3.2e3 * k, 2.8e3 * k, 0.035, amp=0.55), 0.03]
    parts += [chirp(2.4e3 * k, 4.3e3 * k, vary(rng, 0.19, 0.15), "late", release=0.25)]
    return seq(parts)


def s_thinking(rng, seconds=2.0):
    n = int(seconds * RATE)
    out = [0.0] * n
    t = rng.uniform(0.0, 0.2)
    while t < seconds - 0.05:
        dur = rng.uniform(0.06, 0.14)
        f0 = rng.uniform(1.6e3, 2.5e3)
        f1 = f0 * rng.uniform(0.82, 1.25)
        note = chirp(f0, f1, dur, rng.choice(["arch", "exp", "lin"]), amp=rng.uniform(0.6, 1.0), attack=0.25,
                     release=0.5, harm=(1.0, 0.12), trem_hz=16, trem=0.5)
        place(out, note, t, wrap=True)
        t += dur + rng.uniform(0.06, 0.22)
    return out


def s_yes(rng):
    k = rng.uniform(0.92, 1.08)
    return seq([chirp(2.6e3 * k, 3.2e3 * k, vary(rng, 0.07, 0.12)), vary(rng, 0.035, 0.2),
                chirp(3.2e3 * k, 4.3e3 * k, vary(rng, 0.09, 0.12), "ease")])


def s_no(rng):
    k = rng.uniform(0.92, 1.08)
    return seq([chirp(3.6e3 * k, 3.0e3 * k, vary(rng, 0.08, 0.12), "lin"), vary(rng, 0.045, 0.2),
                chirp(2.8e3 * k, 2.0e3 * k, vary(rng, 0.12, 0.12), "exp", release=0.5)])


def s_oops(rng):
    k = rng.uniform(0.9, 1.08)
    return seq([chirp(2.0e3 * k, 2.6e3 * k, 0.04, "lin", amp=0.6), 0.02,
                chirp(2.5e3 * k, 1.3e3 * k, vary(rng, 0.38, 0.12), "exp", release=0.5, vib_hz=rng.uniform(8, 10),
                      vib=0.06, harm=(1.0, 0.3, 0.1))])


def s_surprise(rng):
    k = rng.uniform(0.92, 1.08)
    parts = [chirp(4.8e3 * k, 6.6e3 * k, vary(rng, 0.06, 0.12), "exp", attack=0.05, harm=(1.0, 0.15))]
    if rng.random() < 0.6:
        parts += [0.05, chirp(5.4e3 * k, 6.0e3 * k, 0.035, "arch", amp=0.45, harm=(1.0, 0.1))]
    return seq(parts)


def s_attention(rng):
    k = rng.uniform(0.92, 1.08)
    rise = rng.choice([1.0, 1.06])
    parts = []
    for j in range(3):
        f = 3.6e3 * k * rise ** j
        parts += [chirp(f, f * 1.18, vary(rng, 0.035, 0.1), "arch", attack=0.08), vary(rng, 0.055, 0.15)]
    return seq(parts[:-1])


def s_playful(rng):
    k = rng.uniform(0.92, 1.08)
    hi_lo = (4.0e3 * k, 3.2e3 * k)
    parts = []
    for j in range(rng.randint(5, 8)):
        f = hi_lo[j % 2]
        parts += [chirp(f, f * 1.15, vary(rng, 0.025, 0.15), "arch", attack=0.08), vary(rng, 0.03, 0.2)]
    return seq(parts[:-1])


def s_sleepy(rng):
    parts = []
    f = rng.uniform(2.2e3, 2.5e3)
    for j in range(rng.randint(2, 3)):
        parts += [chirp(f, f * 0.85, vary(rng, 0.22, 0.15), "arch", amp=1.0 - 0.15 * j, attack=0.35, release=0.55,
                        harm=(1.0, 0.1)), vary(rng, 0.26, 0.15)]
        f *= 0.9
    parts += [chirp(f * 0.95, f * 0.6, 0.32, "exp", amp=0.6, attack=0.3, release=0.6, harm=(1.0,))]
    return seq(parts)


def s_wings(rng, beat_hz, center_hz, width_hz, noise_gain, seconds=1.0):
    """A hummingbird's hum, soft (the human found the first, buzzy one unnerving up close, 2026-11-22): the wingbeat's
    harmonics shaped round [center_hz] so nothing sharp rings above it, a gentle airy whoosh pulsed at the beat, and a
    slow swell. Whole cycles of every part fit the loop."""
    n = int(seconds * RATE)
    noise = noise_band(n, rng, 120, 900, periodic=True)
    out = [0.0] * n
    harmonics = [k for k in range(1, 24) if k * beat_hz < 1200]
    amps = {k: math.exp(-((k * beat_hz - center_hz) / width_hz) ** 2) for k in harmonics}
    phases = {k: rng.uniform(0, 2 * math.pi) for k in harmonics}
    for i in range(n):
        t = i / RATE
        s = sum(amps[k] * math.sin(2 * math.pi * k * beat_hz * t + phases[k]) for k in harmonics)
        pulse = 1.0 - 0.3 * (0.5 - 0.5 * math.cos(2 * math.pi * beat_hz * t))
        swell = 1.0 + 0.08 * math.sin(2 * math.pi * 1 * t) + 0.04 * math.sin(2 * math.pi * 3 * t + 1.0)
        out[i] = swell * (s + noise_gain * noise[i] * pulse)
    return out


def s_take_off(rng):
    dur = vary(rng, 0.34, 0.12)
    n = int(dur * RATE)
    noise = noise_band(n, rng, 500, 3500)
    out = [0.0] * n
    beat = rng.uniform(44, 56)
    for i in range(n):
        u = i / n
        flutter = 0.55 + 0.45 * (0.5 - 0.5 * math.cos(2 * math.pi * beat * i / RATE))
        out[i] = noise[i] * flutter * smooth(u / 0.35) * smooth((1 - u) / 0.55) * (0.6 + 0.4 * u)
    return seq([out])


def s_landing(rng):
    dur = vary(rng, 0.28, 0.12)
    n = int(dur * RATE)
    noise = noise_band(n, rng, 350, 2600)
    out = [0.0] * n
    beat = rng.uniform(36, 44)
    for i in range(n):
        u = i / n
        flutter = 0.5 - 0.5 * math.cos(2 * math.pi * beat * (1 - 0.4 * u) * i / RATE)
        out[i] = noise[i] * flutter * smooth(u / 0.1) * (1 - u) ** 1.5
    tick = chirp(3.1e3, 2.6e3, 0.018, "lin", amp=0.35, attack=0.1, release=0.6)
    return place(seq([out, 0.03]), tick, dur * 0.9)


TALK_SECONDS = {"short": 0.55, "medium": 1.15, "long": 1.9}


def s_talk(rng, length, ending):
    """A phrase of chirped syllables, grouped in words, falling gently (a statement), turning up at the end (a
    question) or brighter at the end (an exclamation)."""
    target = vary(rng, TALK_SECONDS[length], 0.08)
    base0 = rng.uniform(2.9e3, 3.4e3) * (1.1 if ending == "exclaim" else 1.0)
    out = [0.0] * int(0.004 * RATE)
    t = 0.0
    words = []
    while t < target - 0.2 or not words:
        sylls = rng.choice([1, 2, 2, 3])
        dur = sum(rng.uniform(0.055, 0.1) for _ in range(sylls)) + 0.018 * (sylls - 1)
        words.append(sylls)
        t += dur + rng.uniform(0.055, 0.09)
    for w, sylls in enumerate(words):
        last_word = w == len(words) - 1
        for s in range(sylls):
            last = last_word and s == sylls - 1
            progress = len(out) / RATE / max(target, 0.1)
            base = base0 * (1.0 - (0.14 * progress if ending == "statement" else 0.04 * progress))
            f = base * rng.uniform(0.88, 1.15)
            shape = rng.choice(["exp", "arch", "lin", "ease"])
            spread = rng.uniform(0.06, 0.2)
            f0, f1 = (f * (1 - spread), f * (1 + spread)) if rng.random() < 0.5 else (f * (1 + spread), f * (1 - spread))
            dur = rng.uniform(0.055, 0.1)
            amp = rng.uniform(0.75, 1.0)
            if last and ending == "question":
                f0, f1, shape, dur, amp = f * 0.95, f * 1.5, "late", 0.14, 1.0
            elif last and ending == "exclaim":
                f0, f1, shape, dur, amp = f * 1.05, f * 1.45, "arch", 0.11, 1.0
            elif last:
                f0, f1, shape, dur = f * 1.02, f * 0.82, "exp", 0.1
            out.extend(chirp(f0, f1, dur, shape, amp=amp, attack=0.1, release=0.4, vib_hz=24, vib=0.01))
            if not last:
                out.extend([0.0] * int(rng.uniform(0.012, 0.025) * RATE))
        if not last_word:
            out.extend([0.0] * int(rng.uniform(0.055, 0.09) * RATE))
    out.extend([0.0] * int(0.02 * RATE))
    return out


# id: (kind, loop, variants, recipe)
def catalog():
    c = {
        "greeting": ("chirp", False, 4, s_greeting),
        "goodbye": ("chirp", False, 3, s_goodbye),
        "happy": ("chirp", False, 4, s_happy),
        "excited": ("chirp", False, 4, s_excited),
        "curious": ("chirp", False, 5, s_curious),
        "thinking": ("thinking", True, 2, s_thinking),
        "yes": ("chirp", False, 3, s_yes),
        "no": ("chirp", False, 3, s_no),
        "oops": ("chirp", False, 3, s_oops),
        "surprise": ("chirp", False, 3, s_surprise),
        "attention": ("chirp", False, 3, s_attention),
        "playful": ("chirp", False, 4, s_playful),
        "sleepy": ("sleepy", False, 3, s_sleepy),
        "wing_hover": ("wing_hover", True, 1, lambda rng: s_wings(rng, 48, 190, 120, 0.35)),
        "wing_dart": ("wing_dart", True, 1, lambda rng: s_wings(rng, 56, 240, 150, 0.45)),
        "take_off": ("whoosh", False, 3, s_take_off),
        "landing": ("whoosh", False, 3, s_landing),
    }
    for length in TALK_SECONDS:
        for ending in ("statement", "question", "exclaim"):
            c["talk_%s_%s" % (length, ending)] = ("talk", False, 2,
                                                  lambda rng, l=length, e=ending: s_talk(rng, l, e))
    return c


# duration bounds (s) the self-test holds each sound to
def bounds(sound_id):
    if sound_id.startswith("talk_"):
        length = sound_id.split("_")[1]
        return {"short": (0.3, 0.95), "medium": (0.85, 1.6), "long": (1.5, 2.5)}[length]
    return {"thinking": (2.0, 2.0), "wing_hover": (1.0, 1.0), "wing_dart": (1.0, 1.0), "sleepy": (0.8, 2.2),
            "oops": (0.3, 0.7)}.get(sound_id, (0.06, 0.8))


# ---------------------------------------------------------------- files
def write_wav(path, samples):
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(b"".join(struct.pack("<h", int(round(max(-1.0, min(1.0, s)) * 32767))) for s in samples))


def read_wav(path):
    with wave.open(path, "rb") as w:
        fmt = (w.getnchannels(), w.getsampwidth(), w.getframerate())
        raw = w.readframes(w.getnframes())
    return fmt, [v / 32767 for v in struct.unpack("<%dh" % (len(raw) // 2), raw)]


def build(out_dir, audition=None):
    os.makedirs(out_dir, exist_ok=True)
    for name in os.listdir(out_dir):
        if name.startswith("PH_chupi_") and name.endswith(".wav"):
            os.remove(os.path.join(out_dir, name))
    manifest = {"version": 1, "rate": RATE, "format": "wav pcm16 mono",
                "builder": "tools/companion_audio/build_chirps.py", "sounds": {}}
    played = []
    for sound_id, (kind, loop, variants, recipe) in catalog().items():
        files = []
        for v in range(1, variants + 1):
            rng = random.Random("%s/%d" % (sound_id, v))
            samples = level(recipe(rng), kind)
            name = "PH_chupi_%s_%d.wav" % (sound_id, v)
            write_wav(os.path.join(out_dir, name), samples)
            files.append({"file": name, "ms": round(1000 * len(samples) / RATE)})
            played.append((sound_id, name, loop, samples))
        manifest["sounds"][sound_id] = {"loop": loop, "files": files}
        print("%-24s %d file(s) %s" % (sound_id, len(files), ", ".join("%d ms" % f["ms"] for f in files)))
    with open(os.path.join(out_dir, "sounds.json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(manifest, f, indent=2)
        f.write("\n")
    if audition:
        mix, lines, t = [], [], 0.0
        for sound_id, name, loop, samples in played:
            reps = 3 if loop else 1
            lines.append("%7.2f s  %s%s" % (t, name, "  (x3, the seam twice)" if loop else ""))
            for _ in range(reps):
                mix.extend(samples)
            mix.extend([0.0] * int(0.35 * RATE))
            t = len(mix) / RATE
        write_wav(audition, mix)
        with open(os.path.splitext(audition)[0] + ".txt", "w", encoding="utf-8", newline="\n") as f:
            f.write("Chupi's placeholder sounds in order (%s, %.1f s)\n" % (os.path.basename(audition), t))
            f.write("\n".join(lines) + "\n")
        print("audition", audition, "%.1f s" % t)
    return self_test(out_dir)


# ---------------------------------------------------------------- the self-test
def self_test(out_dir):
    problems = []

    def check(ok, msg):
        if not ok:
            problems.append(msg)

    path = os.path.join(out_dir, "sounds.json")
    if not os.path.exists(path):
        print("self-test: no %s" % path)
        return ["no sounds.json"]
    manifest = json.load(open(path, encoding="utf-8"))
    cat = catalog()
    sounds = manifest.get("sounds", {})
    check(manifest.get("version") == 1 and manifest.get("rate") == RATE, "manifest version or rate")
    check(sorted(sounds) == sorted(cat), "sounds %s differ from the catalog" % sorted(set(sounds) ^ set(cat)))
    listed = set()
    total = 0
    for sound_id, entry in sounds.items():
        if sound_id not in cat:
            continue
        kind, loop, variants, _ = cat[sound_id]
        check(entry.get("loop") == loop, "%s: loop should be %s" % (sound_id, loop))
        check(len(entry["files"]) >= 1, "%s: no files" % sound_id)
        if all(f["file"].startswith("PH_chupi_") for f in entry["files"]):  # a recorded set may have other counts
            check(len(entry["files"]) == variants, "%s: %d files, expected %d" % (sound_id, len(entry["files"]), variants))
        lo, hi = bounds(sound_id)
        for f in entry["files"]:
            name = f["file"]
            listed.add(name)
            check(name.startswith(("PH_chupi_%s_" % sound_id, "chupi_%s_" % sound_id)), "%s: odd name %s" % (sound_id, name))
            fp = os.path.join(out_dir, name)
            if not os.path.exists(fp):
                problems.append("%s is missing" % name)
                continue
            total += os.path.getsize(fp)
            fmt, s = read_wav(fp)
            check(fmt == (1, 2, RATE), "%s: format %s, expected mono 16-bit %d Hz" % (name, fmt, RATE))
            secs = len(s) / RATE
            check(abs(round(1000 * secs) - f["ms"]) <= 1, "%s: %d ms listed, %d ms long" % (name, f["ms"], 1000 * secs))
            check(lo - 1e-3 <= secs <= hi + 1e-3, "%s: %.3f s, expected %.2f..%.2f" % (name, secs, lo, hi))
            peak = max(abs(v) for v in s)
            check(peak <= PEAK_CEILING + 1e-3, "%s: peak %.3f over -1 dBFS" % (name, peak))
            check(peak >= 0.05, "%s: nearly silent (peak %.3f)" % (name, peak))
            edge = int(0.002 * RATE)
            step = max(abs(a - b) for a, b in zip(s, s[1:]))
            if loop:
                seam = abs(s[0] - s[-1])
                check(seam <= 1.5 * step + 1e-4, "%s: a seam of %.4f (largest step %.4f)" % (name, seam, step))
            else:
                check(max(abs(v) for v in s[:edge] + s[-edge:]) < 0.01 * max(peak, 1e-6) + 1e-4,
                      "%s: doesn't start and end silent" % name)
    extra = sorted(n for n in os.listdir(out_dir) if n.endswith(".wav") and n not in listed)
    check(not extra, "files not in sounds.json: %s" % extra)
    check(total <= MAX_TOTAL_BYTES, "%d bytes of sounds, over %d" % (total, MAX_TOTAL_BYTES))
    print("chupi sounds: %d sounds, %d files, %d bytes" % (len(sounds), len(listed), total))
    print("self-test:", "ok" if not problems else "%d problem(s)" % len(problems))
    for p in problems:
        print("  -", p)
    return problems


def main():
    argv = sys.argv[1:]

    def opt(name, default=None):
        return argv[argv.index(name) + 1] if name in argv else default

    out = opt("--out", DEFAULT_OUT)
    if "--self-test" in argv:
        sys.exit(1 if self_test(out) else 0)
    sys.exit(1 if build(out, opt("--audition")) else 0)


if __name__ == "__main__":
    main()
