# Phase 1 — Phone test guide (Galaxy S25 Ultra)

**Purpose:** collect the real-device evidence needed for the Phase 1 Definition
of Done. Phase 1 is **not** marked complete until these checks are done on the
phone.

**DoD:** a real Nikon JPEG imports, EXIF orientation is correct, the sliders
work, before/after works, undo/redo works, JPEG 95 export succeeds, the original
is untouched, and a 20 MP export finishes in 15 seconds or less.

## Before you start

1. Install the signed Phase 1 APK from GitHub Releases
   (`NikonAIStudio-v0.2.0.apk`) on the Galaxy S25 Ultra. If v0.1.0 is already
   installed, the update installs over it because the package and signing key
   are the same.
2. Turn on **Airplane mode** for the whole test so the offline claim is proven
   at the same time.
3. Have at least one real Nikon Z50 II full-resolution JPEG in Gallery,
   including one **portrait-orientation** shot (camera turned sideways) and one
   photo with fine detail (leaves, fabric, text).
4. Optional: open the exported file with Samsung Gallery to inspect it.

## Test steps and evidence

| # | Step | What to check | Evidence to send |
|---|---|---|---|
| 1 | Open the app | Home screen shows the dark charcoal + gold UI, `OFFLINE` badge, Import button, Diagnostics link | Screenshot |
| 2 | Tap **Import Nikon JPEG** | Android Photo Picker opens; choose a real Nikon JPEG | Screenshot of picker or editor |
| 3 | Import finishes | Editor opens with the photo upright, correct aspect ratio, filename, dimensions and camera model in the top bar | Screenshot |
| 4 | Import a portrait-orientation JPEG | Photo is upright (not rotated 90°); dimensions in the top bar are the display orientation | Screenshot |
| 5 | Move each slider | All 11 sliders work: Light (Exposure, Contrast, Highlights, Shadows), Colour (Temperature, Tint, Saturation, Vibrance), Detail (Texture, Clarity, Sharpening). Preview responds while dragging | 1–2 screenshots |
| 6 | Before/after | Toggle **Compare** shows `BEFORE`; press and hold the photo shows `BEFORE` and releasing returns to `AFTER` | Screenshot of BEFORE state |
| 7 | Undo/redo | Change two sliders, tap **Undo** twice (values go back), tap **Redo** twice (values return). `Reset` returns everything to neutral | Short note / screenshot |
| 8 | Leave and reopen | Press Back to Home; the photo appears under Recent photos with an `EDITED` badge. Reopen it: sliders and history are still there. Force-close the app and reopen: history is still there | Short note |
| 9 | Export at quality 95 | Tap **Export**, keep quality 95, tap **Export JPEG**. Progress completes; success dialog shows filename, dimensions, quality, size and **export time** | Screenshot of success dialog |
| 10 | Export time ≤ 15 s | The dialog shows the measured time. A 20.9 MP Z50 II JPEG must be **15.0 s or less** | Include in screenshot |
| 11 | Original untouched | The success dialog says the original was verified unchanged with SHA-256. In Gallery, the original is still in its original album and unchanged; the export is a new file in `Pictures/NikonAIStudio` | Note + screenshot |
| 12 | Exported metadata | Open the exported file details in Gallery/Samsung Gallery: camera model and capture date present; `Software` = `Nikon AI Studio` if your Gallery shows it | Screenshot / note |
| 13 | Airplane mode | Everything above worked with Airplane mode on; no network prompt or crash | Note |
| 14 | Diagnostics → **Run check** | JPEG encoder check finishes for quality 90, 95 and 100 with sampling (`4:2:0`, `4:4:4`, …) and file sizes | Screenshot |
| 15 | Diagnostics → **Share log** | Share sheet opens; share the log to yourself (or save it) and send it back for the record | Log file / screenshot |
| 16 | Export quality 100 | Optional sanity check: export at 100 completes, file is larger than 95 | Note |

## How to record the results

Send back:

- the screenshots listed above (especially the export success dialog with the
  measured time, and the Diagnostics encoder check),
- the shared `studio.log` file,
- the phone model and Android build number (shown at the top of Diagnostics).

Results will be copied into `docs/BENCHMARKS.md` and `docs/STATUS.md`.

## Known limitations in Phase 1 (expected, not bugs)

- Non-JPEG files (HEIC, RAW/NEF, PNG) are rejected with a clear message.
  JPEG is the only supported import in Phase 1.
- No AI denoise or upscaling yet — that is Phase 2.
- Export is capped at 24 MP (the 24 MP default from the master prompt). A
  20.9 MP Z50 II JPEG is exported at its full original resolution. Files larger
  than 24 MP are scaled down and the success dialog says so.
- No foreground service yet: keep the app open while exporting. A cancelled or
  failed export deletes its partial file.
- If the GPU preview shader fails to compile on a device, the preview shows the
  original with a small notice while export still applies all edits on the CPU.
  The log records `SHADER` errors.
- Slider preview is a 2048 px proxy; export always re-decodes the original.
