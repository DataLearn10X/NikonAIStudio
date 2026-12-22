# Nikon AI Studio — Roadmap & Scope

**Last updated:** 2026-12-22
**Source of truth for phases and budgets:** `NikonAIStudio-MASTER-PROMPT-v2.md`
(§5 hard budgets, §7 scope control, §14 phases + DoD).
**Related:** [`STATUS.md`](STATUS.md) · [`BENCHMARKS.md`](BENCHMARKS.md) ·
[`DECISIONS.md`](DECISIONS.md) · [`DEPENDENCIES.md`](DEPENDENCIES.md)

Status legend: **Done (code + release)** — implemented, built, released; device
proof may still be pending. **Staging** — evaluated outside `app/` only; not in
the app. **Not started** — no code yet. **Gate** — waiting on a previous DoD.

## 1. Phase dashboard (as of 2026-12-22)

| Phase | Status | Done | Left / gate |
|---|---|---|---|
| 0 — Environment & first APK | Code + release done; device proof pending | GitHub repo, CI, signed `v0.1.0`, docs, release verification | S25 Ultra install/launch/dark-UI/airplane-mode proof; offline keystore-backup confirmation |
| 1 — Working editor | Code + release done (`v0.2.0`); **device proof 0/15** | 11 sliders, compare (toggle + hold), undo/redo/reset, Room history, JPEG 90/95/100 export, EXIF metadata writer, offline manifest, Diagnostics | `docs/PHASE-1-TESTING.md` steps 1–15 on the Galaxy S25 Ultra (real Nikon JPEGs, 20 MP export ≤ 15 s, gravity/EXIF checks, Airplane mode) |
| 2 — AI engine | **Not started in `app/`**; staging prep done | NAFNet-SIDD-width32 FP16 candidate + model card; ORT 1.32.0 audit, manifest stripping + R8 check; benchmark harness APK; PC sanity + tiling prototype; golden vectors; integration plan | **Gate:** Phase 1 device evidence **and** S25 Ultra benchmark (12 MP ≤ 30 s, memory ≤ ~400 MB, cancellation). Then integrate ORT + tiled denoise + measured quality delta |
| 3 — Intelligent editing | Not started | — | **Gate:** Phase 2 DoD. Rule-based Director: scene class (portrait/landscape/wildlife/other), clipping/noise/sharpness, face/skin regions, white balance, preset + strength recommendation, user override, guardrails |
| 4 — Professional editing | Not started | Real-ESRGAN staging PC evaluation + streaming tile/strip 2x prototype + real-photo seam/consistency test + aligned partial edge-tile variant + measured 12 MP PC runs tile 256/512 (PC only, 5 non-Nikon stills vs full-image ref: interior pixels bit-identical; replicate-pad edge tiles max 12–181 u8, aligned partial edge tiles max 2–9 u8 with 0 edge pixels >10 u8 on all 5; seams 0.15–0.80 u8; measured 12 MP → 48 MP runs tile 256 349.0 s / 629.4 s and tile 512 426.0 s vs earlier 323.6 s / 343.3 s extrapolations and 60 s budget; peak working set 297.8–329.6 MiB tile 256, 458.7 MiB tile 512) | **Gate:** Phase 3 DoD. 5 presets tuned + benchmarked, batch editing, advanced export controls (24 MP default / 50 MP hard cap), AI 2x upscale (input ≤ 12 MP, ≤ 60 s), experimental 4x (input ≤ 3 MP), guardrail tests |
| 5 — Testing & release | Not started | — | 30-photo Nikon Z50 II test set (0/30), Samsung comparison protocol, airplane-mode test, battery/thermal/memory tests, final signed release, backup + rollback docs |

**Current blocker:** no Galaxy S25 Ultra ADB connection (`adb devices -l`
and `adb mdns services` empty; no present Samsung/ADB USB device, re-checked
2026-12-22 12:59; the PnP list only has stale `Present=False` entries with no
ADB interface). Everything phone-dependent waits on enabling USB debugging /
wireless pairing.

## 2. Feature backlog (including user-approved additions, 2026-12-17)

On 2026-12-17 the user approved adding the suggested Tier 1–3 features
(recorded in `DECISIONS.md`). They are scheduled into the existing phases or a
post-Phase 5 **Generative Lab**, never in front of the current gates.

### Tier 1 — fits the existing plan (natural DSLR look)

| Feature | Planned phase | Staging status (2026-12-17) | Notes |
|---|---|---|---|
| AI Denoise | Phase 2 | NAFNet w32 FP16 staged; PC sanity 20.36 → 26.88 dB on synthetic; tiling prototype PSNR 40.65 dB tiled vs full; on-device benchmark pending | 12 MP ≤ 30 s; strength/blend control likely needed (texture smoothing seen on synthetic) |
| AI 2x Upscale | Phase 4 (master prompt "later phases") | Real-ESRGAN PC eval done: `realesr-general-x4v3` (2.3 MiB, BSD-3) leading candidate, 512² tile 4.53 s PC, 12 MP PC estimate ≈285 s vs 60 s budget; `RealESRGAN_x2plus` 64 MB and slower → not preferred. Streaming tile/strip prototype 2026-12-18 (`docs/REALESRGAN-2X-PIPELINE.md`, `logs/upscale-streaming-pc-eval.json`): tile 256 provisional, 32 px overlap, cosine feather blend, fixed carries; self-tests 17/17; synthetic tile-256 PSNR 63.3 dB vs full-image ref (mean diff 0.027 u8, no visible seams); logical 12 MP → 48 MP buffers 256.9 MiB (excl. ORT overhead); Real-photo seam/consistency tests 2026-12-18 (`logs/upscale-real-pc-eval.json`, `logs/upscale-edge-pc-eval.json`): 5 non-Nikon stills, tile-256 vs full-image ref; replicate-pad edge tiles 37.29–63.67 dB / SSIM 0.994–0.9998 / max 12–181 u8 with interior bit-identical and all max-diff pixels in the right/bottom padded edge band (Flowers 16.4% >10 u8, Window 2.8%); aligned partial edge-tile variant (edge tiles as valid partial crops, no padding, dynamic H/W) improves to 57.24–67.91 dB / 0.99960–0.99990 / mean 0.010–0.086 u8 / max 2–9 u8, seams 0.15–0.80 u8, 0 edge pixels >10 u8 on all 5, faster on these small images; tile-512 Obama crop 71.091 dB / max 2 (from 61.003 / 69); fake-model exactness 10/10; model still smooths noisy flower grain. Measured 12 MP PC run 2026-12-19 (`logs/upscale-full12-pc-eval.json` + `-run1.json`): 4000×3000 → 8000×6000, 252 tiles; 349.0 s (5.8 min) / 629.4 s (10.5 min), replacing the earlier 323.6 s extrapolation (per-tile profile showed background contention; blocks 2–6 steady 1,125 ms/tile → ~5.0 min projected); dynamic partial shapes (192×256, 256×88, 192×88) work on ORT 1.32.0 CPU EP and cost roughly with area; peak process working set 297.8–329.6 MiB, peak pagefile ~670 MiB; tile 512 (`logs/upscale-full12-tile512-pc-eval.json` + `.log`): 426.0 s, peak working set 458.7 MiB / pagefile 1,116.7 MiB, 63 tiles (48 full 512×512 + 15 partial), first block contended, last block mean 3,226 ms/tile → ~203 s projected, so possibly faster steady-state but >400 MB peak; tile 256 stays provisional default; still ~5–10× over 60 s budget | input ≤ 12 MP; 2x of 12 MP = 48 MP (> 24 MP default cap, ≤ 50 MP hard cap) → explicit opt-in; PC only, no ground truth — Android dynamic-shape edge tiles (PC CPU EP accepted the shapes) + real Nikon photos + S25 Ultra benchmark + 48 MP export pending |
| AI Director (auto enhance) | Phase 3 | Not started | Rule-based v1 per master prompt; scene classification, clipping, noise, sharpness, skin detection; recommendation + strength + manual override |
| 5 Natural Presets | Phase 4 | Not started | Nikon Natural Pro, Golden Travel, Landscape Pro, Portrait Natural, Low Light Recovery |
| Portrait Soft look | Phase 4 (preset) | Not started | Existing Texture/Clarity negative + low Sharpening + skin protection; no extra model |
| Skin-tone protection + highlight/shadow recovery | Phase 3 | Not started | Guardrail: skin ΔE2000 ≤ 3, no plastic skin, protect highlights |
| JPEG artifact reduction + luminance-only sharpening | Phase 2/3 detail engine | PC prototype + eval done 2026-12-20, staging only (`NikonAIStudio-staging/docs/DETAIL-FINISHING-PROTOTYPE.md`): boundary-only JPEG deblock is safe but modest (q55 +0.028 dB, q75 clean-reference +0.027 dB, blockiness ratio drop 0.20/0.13, clean-image change ≤0.29 u8, cannot repair heavy 4:2:0 chroma loss); luma-only unsharp with **5×5 local min/max clamp** removes measured overshoot (0.00% vs naive 8.7–15.0% pixels >1 u8, max 0 vs 110–140 u8) while keeping 64–69% of added HF energy (radius σ≈1.0 px, amount ≤80). **JVM reference + golden vectors done 2026-12-20:** pure-Java `tools/classical_check/ClassicalCore.java` + `ClassicalCheck` pass 14/14 golden cases (max diff 0.000124 u8) + 8/8 self-tests (clamp5 overshoot 0 vs naive 41.1 u8); PC JVM timing sanity 33–310 ms/MP per filter (single-threaded, synthetic); staging bench-harness v0.3.0 bundles the same reference + 14-case golden file for ART parity/timing (built/verified 2026-12-20, not yet run on a phone); desktop shim pre-check of the harness glue passes 14/14 + 8/8 (`logs/classical-bench-shim.json`, 2026-12-21); **20.7 MP strip-streaming + parallel prototype done 2026-12-21** (`ClassicalStream`/`StreamCheck`): 120/120 bit-exact parity vs the full-frame reference chain; synthetic 5568×3712 PC JVM timing under `-Xmx384m` (stripRows 16, two ARGB buffers 78.8 MB each, 159 MB live heap after GC): detail 1t 15,448.6 ms / 4t 6,623.0 / 8t 5,423.5; finishing 12,100.6 / 3,598.8 / 2,415.1; all six ops 27,295.9 / 9,791.3 / 7,783.5; single-thread misses ≤15 s, 4-thread fits on PC only (no ART/JPEG encode/Bitmap I/O) | Halo-controlled, luminance-only; complements denoise. Current `ColorPipeline` sharpening is luma-only but has no explicit clamp; real Nikon JPEGs + Kotlin/Android port + performance work + device timing pending (PC JVM strip-streaming prototype: 120/120 bit-exact parity, 4-thread 6.6 s detail / 9.8 s all ops on synthetic 20.7 MP under a 384 MB heap, but no ART/JPEG encode/Bitmap I/O — phone ≤15 s export still needs a leaner/fused Kotlin port and device measurement); **harness v0.5.0 (2026-12-21):** stream parity/timings bundled in the staging bench-harness (`classical.streamParity` 120/120 bit-exact, `classical.streamTimings` synthetic 20.67 MP chain `all` 1t 17,828.2 ms / 4t 7,018.9 / 8t 7,828.9 under `-Xmx512m`; release APK 117,691,097 B, zero permissions, not yet on a phone) |

### Tier 2 — approved, small models or classical algorithms

| Feature | Planned phase | Staging status (2026-12-17) | Notes |
|---|---|---|---|
| AI Portrait Background Blur (bokeh) | After Phase 4 (optional module) | Staged: MediaPipe selfie segmentation (Apache-2.0, 0.25–0.46 MB, 3–12 ms PC) and MODNet (Apache-2.0, 25.9 MB fp32 / 13.0 MB fp16 / 6.6 MB quantized, 0.34–0.99 s PC), SHA-256 verified. Multi-portrait PC test 2026-12-18 (5 real stills): MediaPipe good on 3/5 but **all-zero mask** on a face-obscured helmet close-up; MODNet failed one portrait (3.5% coverage) + body holes on another; quantized inconsistent | **Mask-sanity guardrail prototype 2026-12-18 (`logs/portrait-guardrail-pc-eval.json`): 7/7 self-tests; on 15 masks (5 stills × 3 models) 10 accepted (3 warnings) / 5 rejected, matching earlier visual-review classification 15/15; hard rejects empty/<5% coverage, >85% coverage, largest foreground component <80% or bbox fill <35%; soft warnings for enclosed holes >3% of foreground and coverage >70%. Structural safety only, not a quality guarantee (singer/MODNet dress holes still pass with warning; 15 masks only).** Default OFF; manual toggle + strength, visible preview, "no subject found / check mask edges" UI messages; real Nikon portraits (glasses/group/full-body) + S25 Ultra timing must be tested; no new dependency; not approved for app |
| Gentle skin smoothing | Phase 3/4 | PC prototype + eval done 2026-12-20, staging only: guided filter r=4, ε=0.04 + coarse YCbCr mask (2 portraits); **default strength 0.35 passes strict guardrail** (HF luma retention 0.858 / 0.934 ≥ 0.80; every masked-skin ΔE00 ≤ 3.0, max 2.978 / 1.979; 0.5 fails on Obama at 4.41) | Face/skin mask + mild edge-preserving smoothing; strength clamp + skin guardrail. **Coarse mask leaks onto warm/red backgrounds** → production needs portrait/skin analysis + feature protection; only 2 non-Nikon portraits; JVM reference passes 14/14 golden cases incl. skin crop masks (0 mismatches) + 8/8 self-tests, PC JVM skin 145 ms/MP sanity; no Android code; harness v0.3.0 bundles the reference for ART parity/timing (built/verified, not yet run on phone) |
| Lens finishing | Phase 4 | PC prototype + eval done 2026-12-20, staging only: vignette k 0.15 corner drop mean 7.1 code; grain σ 1.5 code mean \|ΔY\| 0.99 / p99 3.45; natural contrast k 0.5 monotonic (min slope 0.896); all within ≤0.1% extra highlight clipping guardrail (max 0.0000 / −0.0004%) | Vignette, subtle film grain, natural contrast; **off by default**; grain must be attenuated/off on skin (no artificial skin texture). **Deterministic grain RNG/seed policy reference done 2026-12-21** (`ClassicalGrain`: counter-based SplitMix64 + 4-uniform CLT, seed V1 `4E494B4F4E5F4752`; golden 4/4, self-tests 10/10 incl. tile-exact 1–4096 and mask=1 zero change; PC-only timings); bundled with `ClassicalCore` in bench-harness v0.4.0 (grain golden/self-tests/timings sub-blocks; desktop shim re-checked 2026-12-21, release APK 117,691,097 B, not yet on phone). **Preview-display grain policy reference done 2026-12-22, updated with export-σ sweep:** adaptive `ClassicalGrain.previewSigma = sigma_export / s^p`, `p(σ)=clamp(0.60*(σ-0.30), 0, 0.75)` (identity at s≤1 or σ≤0.30; p(1.2)=0.54); 48-case PC numpy study at σ=1.2 (naive 1.28–2.45× too strong, σ/s collapses to 0.12× at 480×600; fixed p=0.55 BOX/LANCZOS 32/32 within ±25%; bilinear targets average 1.258×, off-baseline). Follow-up 224-case BOX+LANCZOS sweep across export σ=0.2–1.5 on 5 public non-Nikon stills: fixed p=0.55 has 22 zero-ratio cases (lower-σ preview grain rounds away), mean 0.802, 139/224 within ±20%; adaptive law mean 1.023, mean abs log 0.076, 200/224 within ±20%, 223/224 within ±30%, range 0.716–1.352, zero-ratio 0/224, per-σ means 0.976–1.062; default σ=1.2 adaptive mean 1.056 (32/32 within ±30%). Formula fitted/reported on the same 224-case grid; export σ outside 0.2–1.5 unvalidated; `GrainCheck` golden 4/4 + self-tests 11/11 incl. `preview_sigma_policy`. Follow-up 224-case BILINEAR+BICUBIC sweep: BICUBIC close to law (mean 1.073, abs log 0.100, 96/112 within ±20%, 109/112 within ±30%, range 0.756–1.318); BILINEAR off-law (mean 1.199, abs log 0.180, 57/112 ±20%, 85/112 ±30%, range 0.820–1.497; stronger slopes 0.80–1.00 collapse at Obama 480×600 σ=1.5 to 0.26–0.35× vs 0.82×), combined 4-filter 448 cases adaptive A mean 1.080, abs log 0.108, 353/448 ±20%, 417/448 ±30%; law unchanged; preview resampler should be pinned area/Lanczos-like and calibrated on device; PC only; harness v0.5.0 snapshot predates `previewSigma` and was not rebuilt. Remaining: pin/calibrate the Android preview resampler (current Phase 1 code uses platform ImageDecoder.setTargetSize), export σ outside 0.2–1.5 validation, independent validation set, Kotlin/Android preview resampler + grain port, ART parity on phone, real Nikon photos |

### Tier 3 — Generative Lab (explicitly approved, separate from enhancement)

| Feature | Planned phase | Staging status (2026-12-17) | Notes |
|---|---|---|---|
| Small Object Cleanup (MI-GAN inpainting with user mask brush; scope decided 2026-12-20) | Post-Phase 5, separate "Generative Lab" | LaMa 92.6–208 MB does not fit. Compact candidate staged: **MI-GAN 512 pipeline** (`techycoder/migan-inpainting` mirror of `andraniksargsyan/migan`; upstream `Picsart-AI-Research/MI-GAN` MIT, code + weights licenses verified) 28,079,181 B, ORT-loadable (uint8 image + mask → uint8 result, dynamic H/W, ~1.4 s/512² PC). Release harness + MI-GAN = 118.3 MB vs 150 MB cap on paper. Synthetic 96² checker-hole test 6.35→19.37 dB / 5.83→21.40 dB (outside mask ≤4 u8) — smoke only. DeepFill v2 rejected (ORT load fails). **Real-photo tests 2026-12-18 (`logs/inpaint-real-pc-eval.json`): 1.2–1.8 s/crop PC; small objects on simple backgrounds OK (wall statue clean; logo/mic smeared up close); large/complex objects fail (lighthouse + walking woman left ghosts; 192 px hole smeared) → not a reliable people remover** | **User scope decision 2026-12-20: option (a) — scoped strictly as a guardrailed "Small Object Cleanup" tool, NOT a people remover; no LaMa-class package now; deferral to post-Phase 5 Generative Lab.** Staging model card + design/benchmark checklist written 2026-12-20 (`models/candidates/inpaint-small/MODEL-CARD.md`, `docs/SMALL-OBJECT-CLEANUP-SPEC.md`). Evaluation-only, not approved for `app/`. **Full-res ROI + paste-back prototype 2026-12-18 (`logs/inpaint-roi-pc-eval.json`): 1.42–1.61 s/crop PC; draft guardrails (area ≤8% of 512² ROI, bbox side ≤224 px) matched 10/10 earlier visual verdicts (6 accepted, 4 rejected); outside ROI byte-identical, feather halo max 2 u8; only a small-object cleanup candidate, 10 hand-made masks not a validation set.** S25 Ultra benchmark and real release-APK size check pending. Guardrails below are mandatory |
| Sky replacement / generative expand | Not requested explicitly; same guardrails if requested later | — | Master prompt lists these as out-of-scope unless explicitly approved |

**Generative guardrails (master prompt §7 and §16 rules 8, 20):**
1. Separate code package, separate UI section ("Generative Lab"), visually
   distinct from enhancement tools.
2. Default OFF; never auto-applied; explicit per-action opt-in/confirmation.
3. UI label "AI-generated"; exported file carries an AI-generated metadata tag
   (separate from the enhancement-only path).
4. Original never overwritten; non-destructive history entry; export as new
   file to `Pictures/NikonAIStudio`.
5. Offline only; verified license; model card with on-device benchmark before
   integration.
6. Hard budgets still apply (≤ 150 MB APK, memory, thermal). If it cannot fit,
   propose a bounded version or separate package — never silently exceed.

## 3. Priority order

1. Phone proof: Phase 0 device + keystore backup; Phase 1 steps 1–15 (`v0.2.0`).
2. NAFNet on-device benchmark → Phase 2 AI denoise in the app (ORT hardened,
   tiled, cancellable, quality delta on real Nikon JPEGs).
3. Phase 3 Director rules + skin protection + highlight/shadow recovery.
4. Phase 4: 5 presets, Portrait Soft, lens finishing, batch editing, advanced
   export, AI 2x upscale (streaming tile/strip PC prototype + 5-still
   real-photo seam test + aligned partial edge-tile variant + measured 12 MP
   PC runs tile 256 349.0 s / 629.4 s and tile 512 426.0 s done; real Nikon
   quality + Android dynamic-shape check + S25 Ultra benchmark-gated),
   experimental 4x.
5. Tier 2 optional AI Portrait Background Blur (after real-portrait validation).
6. Phase 5: 30-photo test set, Samsung comparison, battery/thermal/memory,
   final signed release, rollback docs.
7. Post-Phase 5: Generative Lab — **Small Object Cleanup** only (user scope
   decision 2026-12-20): MI-GAN (28 MB, MIT, fits APK math on paper) with
   mandatory guardrails (one small object per 512×512 ROI, ≤8% mask area,
   bbox side ≤224 px, default OFF, explicit opt-in per action, "AI-generated"
   label + metadata tag, original untouched, offline, separate code/UI).
   It passed only small/simple real-photo tests and failed large
   objects/people; it is explicitly NOT a people remover, and the separate
   LaMa-class offline package option was not chosen. Still evaluation-only /
   post-Phase 5; real-device benchmark, release-APK size check and real
   validation set pending before any app work.

## 4. Hard budgets (unchanged, master prompt §5)

| Resource | Budget |
|---|---|
| Preview proxy | ≤ 2048 px long edge |
| Peak working memory | ≤ ~400 MB |
| Single bitmap | ≤ 500 MB |
| Export output | 50 MP hard cap, 24 MP default |
| 2x upscaling | input ≤ 12 MP, ≤ 60 s |
| 4x upscaling | input ≤ 3 MP, ≤ 60 s class budget, labelled "experimental" |
| AI tile size | 512 px with 32 px overlap, feathered blending |
| AI denoise (12 MP) | ≤ 30 s |
| Non-AI full-res export (20 MP) | ≤ 15 s |
| APK size | ≤ 150 MB with bundled models |
| ABI | `arm64-v8a` only |
| Offline | no `INTERNET` permission (and no `ACCESS_NETWORK_STATE` once ORT is added) |

## 5. How progress is reported

Every work session updates `docs/STATUS.md` ("Progress at a glance") with:
what is running now, what completed, and what is still pending/blocked.
Phone-dependent evidence is never claimed without screenshots/logs.
