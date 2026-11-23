# Chupi's sounds (D50, C2)

`build_chirps.py` synthesizes Chupi's placeholder sounds into `app/src/main/assets/audio/chupi/`, with the standard library only. They follow `docs/prompts/companion_lines.md` ("Chupi's sounds"), and recorded sounds can replace them file for file.

## Commands
Run from the repo root (`python` on Windows, `python3` on the Mac).
- **Build:** `python -I tools/companion_audio/build_chirps.py`. It takes about 7 s, rewrites every `PH_chupi_*.wav` and `sounds.json`, and ends with the self-test. Add `--audition build/chupi_audition.wav` for one file with every sound in order (the loops three times, so you hear the seam) and a `.txt` saying what plays when. `build/` is git-ignored.
- **Check:** `python -I tools/companion_audio/build_chirps.py --self-test`.

## The files
- **Format:** 16-bit mono WAV at 32 kHz (the SDK reads WAV; `spatial-sdk_resource-management_audio-resource.md`), about 3.0 MB for 70 files.
- **Names:** `PH_chupi_<sound>_<n>.wav`. The variants are seeded, so a rebuild gives the same sounds.
- **`sounds.json`:** each sound's files, their lengths in ms and whether it loops. The app reads it, so a recorded set can have other files and counts:
  ```json
  {"version": 1, "rate": 32000, "sounds": {"greeting": {"loop": false, "files": [{"file": "PH_chupi_greeting_1.wav", "ms": 325}]}}}
  ```

| Sound | Files | What it is |
| --- | --- | --- |
| `greeting` | 4 | A bright two-note "chee-wee", sometimes with a grace note |
| `goodbye` | 3 | Two falling notes |
| `happy` | 4 | A quick trill climbing about 2.8 → 4.9 kHz |
| `excited` | 4 | A falling cascade, a rising chirp at the end, a wing flutter under it |
| `curious` | 5 | One chirp that turns up at the end |
| `thinking` | 2 | Soft burbles, a 2.0 s loop |
| `yes` / `no` | 3 / 3 | Two rising notes, two falling notes |
| `oops` | 3 | A low, wobbly fall |
| `surprise` | 3 | A sharp high peep, 4.8 → 6.6 kHz |
| `attention` | 3 | Three quick chips |
| `playful` | 4 | Chip-chip-chip, high and low by turns |
| `sleepy` | 3 | Slow, soft tweets and a sigh |
| `wing_hover` | 1 | The hum while hovering: a 45 Hz wingbeat's harmonics and whirr, a 1.0 s loop |
| `wing_dart` | 1 | The hum while darting: 58 Hz, brighter and louder, a 1.0 s loop |
| `take_off` / `landing` | 3 / 3 | A whoosh; a flutter that settles, with a tick |
| `talk_<short\|medium\|long>_<statement\|question\|exclaim>` | 2 each | Chirped syllables in words, one phrase per sentence (about 0.55, 1.15 and 1.9 s): a statement falls gently, a question turns up at the end, an exclamation ends brighter |

- **Loops** mix their notes round their own length, and the wing hums fit whole cycles of every part. So they repeat with no seam.
- **One-shots** start and end silent.
- **Loudness:** each kind is levelled to an active loudness (`LOUDNESS`: chirps −17 dBFS, talk −18, thinking −25, sleepy −24, the hover hum −31, the dart hum −25, whooshes −24), with peaks at most −1 dBFS.

## The self-test
- **The manifest:** its ids are the catalog's; every listed file exists and every WAV is listed; each sound loops or doesn't as the catalog says.
- **Each file:**
  - it's mono 16-bit at 32 kHz;
  - its length matches its `ms` and the sound's bounds;
  - its peak is between −26 and −1 dBFS;
  - a one-shot starts and ends silent, and a loop has no seam;
  - the synthesized set has each sound's variant count.
- **The total** is at most 4.5 MB.

## Replacing them with recordings
Keep the sound ids, use mono files (a spatial source plays one channel), and rewrite `sounds.json` with the new files and lengths. Drop the `PH_` prefix: the self-test then accepts `chupi_<sound>_<n>.wav` names and any number of files a sound.
