# Chupi C0 probes (D50, 2026-11-21)

Headset PB321XPGL6110024G (PICO OS 6.2.0, API 36), worn, debug build with `debug/probes/ChupiProbe.kt` and `SpeechProbe.kt`, driven by DBG `probe_chupi <step>`. The emulator wasn't used (the human's choice).

| # | Question | Answer | Evidence |
| --- | --- | --- | --- |
| 1 | Does the detailed hummingbird load, and draw in the room? | `Entity.load` on IO: 217 ms (1,218 ms the first time after install); 1 skeleton root, clips `probe_flap`, `probe_nod`; it draws in the room, lit by it, 0.25 m across | `18_events_part_b1.txt`, `12_flap_in_room.png` |
| 2 | glTF clips, loops, once, cross-fade, events? | `playAnimation(res, AnimationPlayConfig(fade, CROSSFADE))`: loops by default (`Looped` ×3 logged), `repeat(0)` plays once and fires `Completed`, a 0.3 s cross-fade back to the loop | `18_events_part_b1.txt` |
| 3 | Can code turn a bone? | Yes. `findEntity("bone_2")` finds the neck; its rotation set every frame in `PostSystemUpdate` wins over a playing clip and the skin follows (head up 35° while flapping) | `13_joint_hold_while_flapping.png`, `14_joint_no_clip.png` |
| 4 | Do windows draw over Stage content? | Yes. Chupi 0.8 m in front of the globe's center doesn't show | `15_front_of_globe.png` |
| 5 | Where is the globe in the room? | `globe.root.convertPositionTo(Vector3.ZERO, stageRoot)` = (0.021, 1.181, −2.029) m with the Stage open; meaningless while it's closed | `18_events_part_b1.txt` |
| 6 | A bubble that follows Chupi, with a button? | `AttachmentPanelComponent(context)` + an Android View: shown, and its button took 7 pinches. The Application context crashes it ("must be activity or system app context"); the Stage's `SpatialStubActivity` works | `18_events_part_b1.txt`, `10_crash.txt` (the first run) |
| 7 | A chirp from Chupi? | `ObjectAudioComponent` + `AudioResource.load(name, "asset://chupi_probe/PH_chirp_probe.wav")` + `playAudio`: playing. Heard? The human's check | `18_events_part_b1.txt` |
| 8 | Head pose in Full Space? | `HMDTrackingProvider` (`com.pico.spatial.tracking.hmd`): start SUCCESS, SUPPORTED; raw (−0.024, 1.549, −0.034); `root.convertPositionFrom(raw, null)` gave z −0.290, to settle in C3 | `18_events_part_b1.txt` |
| 9 | Can Android's SpeechRecognizer hear "Chupi"? | No. Service `com.qualcomm.qti.voiceai.speech`, not on-device; RECORD_AUDIO through PICO's `PicoGrantPermissionsActivity`; with it granted, errors 11 and 4: the service has no speech model ("model size 0 … no existing model to use", `initSession` fails) | `20_events_part_b2.txt`, `22_events_listen_granted.txt` |

Memory: 307,900 KB TOTAL PSS with the globe, the tour card and Chupi (`17_meminfo.txt`); no headset baseline without Chupi yet.

The first run (`09_events_part_a.txt`, `10_crash.txt`) had the headset asleep: the Stage was refused and its screenshots failed (on the headset `capture screenshot` needs `--spatial --size`), so it has no images. `11_launch.png` to `16_bubble.png` are the worn run's.
