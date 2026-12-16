# Phase 0 finish checklist (Galaxy S25 Ultra)

GitHub setup, CI, and the signed Release are **already done** (2026-12-16).
Only the phone install/proof and offline keystore backup are left.

## Already done (no action needed)

| Item | Status / exact location |
|---|---|
| Public GitHub repository | <https://github.com/DataLearn10X/NikonAIStudio> |
| Source pushed to `main` | Commits `185720e` (scaffold) and `4107d05` (executable `gradlew`) |
| Four repository secrets added | Present; values never printed or committed |
| Build workflow (`build.yml`) | **Green** on attempt 2: <https://github.com/DataLearn10X/NikonAIStudio/actions/runs/49868378752> |
| Signed Release workflow (`release.yml`) | **Green** on attempt 2: <https://github.com/DataLearn10X/NikonAIStudio/actions/runs/49869389791> |
| Git tag | `v0.1.0` pushed |
| GitHub Release | <https://github.com/DataLearn10X/NikonAIStudio/releases/tag/v0.1.0> |
| Release assets | `NikonAIStudio-v0.1.0.apk` (1,428,359 bytes) + `NikonAIStudio-v0.1.0.apk.sha256` |
| Release APK SHA-256 | `a6c1ba03ff6ad1b6311f484f260c0f64eb33b2fafa5ccf98614dc51e06da409d` |
| Release APK re-verified locally | v2 signature valid, same signer cert as local keystore/preview, no `INTERNET`, `arm64-v8a` only, `versionCode=1`, `versionName=0.1.0`, minSdk 34, targetSdk 37 |
| Project source | `C:\Users\SHUBHAM S\Documents\NikonAIStudio` |
| Personal release keystore | `C:\Users\SHUBHAM S\Documents\NikonAIStudio-signing\release.keystore` |
| Passwords + alias record | `C:\Users\SHUBHAM S\Documents\NikonAIStudio-signing\signing-secrets.txt` |

**Security rule:** the `NikonAIStudio-signing` folder is deliberately outside
the Git project. Never copy `release.keystore`, `keystore-base64.txt`,
`signing-secrets.txt`, or any password into `NikonAIStudio`, chat, screenshots,
or GitHub.

Note: the earlier local preview APK has the same signer certificate and same
versionCode (1) as the GitHub Release APK. If the preview is already installed,
installing the Release APK should update it; if Android refuses, uninstall the
preview first (no user data exists yet).

## Step 7 — Install on the Galaxy S25 Ultra (remaining)

1. On the phone in Android Chrome, open the Release page:
   <https://github.com/DataLearn10X/NikonAIStudio/releases/tag/v0.1.0>
2. Under **Assets**, tap `NikonAIStudio-v0.1.0.apk` and download it.
3. Open the Chrome download notification (or Chrome menu → **Downloads**) and
   tap the APK.
4. If Android blocks the install, tap **Settings → Allow from this source**,
   enable Chrome, go back, and tap **Install** again.
5. If Play Protect warns about an unknown app, choose **More details → Install
   anyway** (expected for a personal self-signed app not distributed via Play).
6. Tap **Open**.

## Step 8 — Phase 0 proof to send back (remaining)

Send these three items (screenshots or exact confirmations; no secrets):

1. Home screen screenshot showing the dark charcoal + gold UI, **OFFLINE**
   badge, and version footer (`v0.1.0` or `0.1.0`).
2. Turn on **Airplane mode**, remove Nikon AI Studio from **Recents**, reopen
   it from the app drawer; confirm it launches with no crash (second screenshot
   if possible).
3. Confirmation that the keystore backup below is done.

## Step 9 — Back up the signing key offline (remaining)

This is part of the Phase 0 Definition of Done.

1. Copy `release.keystore` **and** the password/alias record
   (`signing-secrets.txt`) to at least **two offline, private locations**:
   - a password manager secure note/attachment, and
   - an encrypted archive on a USB drive or external disk kept offline.
2. Do not store them in GitHub, public cloud folders, email, chat, or plain
   photo gallery.
3. Verify you can open `release.keystore` with the saved password (for example
   in KeyStore Explorer or `keytool -list`), without printing the password.
4. Once the offline backup is confirmed, you may delete `keystore-base64.txt`
   and `signing-secrets.txt` from the PC if you do not need them there. Keep
   `release.keystore` and the offline backups.

**Why this matters:** Android only allows an installed app to be updated by an
APK signed with the same key. If the keystore or its password is lost, existing
installs cannot be updated without uninstalling them first, which deletes
app-private data.

## Current blocker summary

- CI and signed GitHub Release: **done and verified**.
- Device proof: **pending** — S25 Ultra is not connected to this PC.
- Offline backup confirmation: **pending** — requires you to copy the key and
  password record to two safe offline locations.
