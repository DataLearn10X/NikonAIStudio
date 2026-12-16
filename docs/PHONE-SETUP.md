# Phase 0 setup checklist (PC + Galaxy S25 Ultra)

This checklist finishes Phase 0. Everything that can be done without your
GitHub account and without the phone is already prepared locally.

## What is already ready

| Item | Exact path / status |
|---|---|
| Project source | `C:\Users\SHUBHAM S\Documents\NikonAIStudio` |
| Personal release keystore | `C:\Users\SHUBHAM S\Documents\NikonAIStudio-signing\release.keystore` |
| Base64 copy for GitHub secret | `C:\Users\SHUBHAM S\Documents\NikonAIStudio-signing\keystore-base64.txt` |
| Passwords + alias for GitHub secrets | `C:\Users\SHUBHAM S\Documents\NikonAIStudio-signing\signing-secrets.txt` |
| Local signed preview APK (optional UI check) | `C:\Users\SHUBHAM S\Documents\NikonAIStudio-signing\local-preview\NikonAIStudio-v0.1.0-local-preview.apk` |
| Local unsigned/module build | Passing: `lintDebug`, `assembleDebug`, `assembleRelease`, R8 shrinking |
| CI workflows | `.github\workflows\build.yml`, `.github\workflows\release.yml` |

**Security rule:** the `NikonAIStudio-signing` folder is deliberately outside
the Git project. Never copy `release.keystore`, `keystore-base64.txt`, or
`signing-secrets.txt` into `NikonAIStudio` or upload them to GitHub.

## Step 1 — Optional: preview the dark UI right now

If you want to see the Phase 0 screen before setting up GitHub:

1. Copy `NikonAIStudio-v0.1.0-local-preview.apk` to the S25 Ultra (USB cable or
   your preferred file transfer).
2. Tap the APK on the phone and allow installation from that source when asked.
3. Confirm the dark charcoal + gold home screen appears.
4. This local preview is **not** the Phase 0 CI acceptance APK. The GitHub
   Release APK is still required. If the later CI APK refuses to install over
   this preview, uninstall the preview first (no user data exists yet).

## Step 2 — Create the GitHub repository (Android Chrome)

1. Open Chrome on the S25 Ultra and sign in at <https://github.com>.
2. Go to <https://github.com/new>.
3. Repository name: `NikonAIStudio`.
4. Visibility: **Public** (recommended — standard GitHub-hosted runners are free
   for public repositories; no source secrets are stored in the repo).
5. Do **not** tick README, .gitignore, or license. Tap **Create repository**.
6. Keep the repository URL:
   `https://github.com/<YOUR_GITHUB_USERNAME>/NikonAIStudio.git`.

## Step 3 — Push this project once from the PC

Git is installed on this PC. Nothing is committed yet. Run these commands in
PowerShell, replacing the placeholders:

```powershell
cd "C:\Users\SHUBHAM S\Documents\NikonAIStudio"
git init
git branch -M main
git config user.name "YOUR NAME"
git config user.email "YOUR_GITHUB_EMAIL"
git add .
git status --short
git commit -m "Phase 0: Nikon AI Studio scaffold"
git remote add origin https://github.com/<YOUR_GITHUB_USERNAME>/NikonAIStudio.git
git push -u origin main
```

Before `git commit`, check that `git status --short` shows only project source,
workflow, and docs files — **no** `.jks`, `.keystore`, `signing-secrets.txt`,
`keystore-base64.txt`, APK, or `build/` files. If Git opens a browser sign-in,
sign in and approve it.

Pushing to `main` triggers the **Build** workflow automatically.

## Step 4 — Add four repository secrets (Android Chrome)

Open the repo in Chrome → **Settings** → **Secrets and variables → Actions** →
**New repository secret**. Add exactly:

| Name | Value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | Entire contents of `keystore-base64.txt` (one long line, no spaces/newlines needed) |
| `ANDROID_KEYSTORE_PASSWORD` | Password from `signing-secrets.txt` |
| `ANDROID_KEY_ALIAS` | `nikonaistudio` |
| `ANDROID_KEY_PASSWORD` | Same password as `ANDROID_KEYSTORE_PASSWORD` |

Never paste these values into chat, screenshots, issues, commit messages, or
workflow files. The workflow prints only whether each secret exists.

## Step 5 — Check the Build workflow (Android Chrome)

1. Open the repo → **Actions** → **Build**.
2. Wait for the run on `main` to finish green.
3. Confirm the run shows:
   - lint passed (`lintDebug`),
   - debug APK built,
   - `android.permission.INTERNET` not present,
   - `native-code: 'arm64-v8a'`.
4. Share the run URL or a screenshot of the green run.

## Step 6 — Create the signed release

From PowerShell on the PC (or a Codespaces terminal):

```powershell
cd "C:\Users\SHUBHAM S\Documents\NikonAIStudio"
git tag -a v0.1.0 -m "Phase 0: first signed APK"
git push origin v0.1.0
```

Then in Chrome → **Actions** → **Release** confirm the run is green. Open
**Releases** and verify these two assets exist:

- `NikonAIStudio-v0.1.0.apk`
- `NikonAIStudio-v0.1.0.apk.sha256`

The Release workflow fails fast if any of the four secrets are missing.

## Step 7 — Install on the Galaxy S25 Ultra

1. In Android Chrome open
   `https://github.com/<YOUR_GITHUB_USERNAME>/NikonAIStudio/releases`.
2. Open release `Nikon AI Studio v0.1.0` → **Assets** → tap
   `NikonAIStudio-v0.1.0.apk` → download.
3. Open the download notification → tap the APK → allow Chrome to install
   unknown apps if asked → **Install**.
4. If Play Protect warns about an unknown app, choose **More details → Install
   anyway** (expected for a personal self-signed app).
5. Tap **Open**.

## Step 8 — Phase 0 proof to send back

Send these four items (screenshots or exact confirmations; no secrets):

1. Green **Build** run URL.
2. Green **Release** run URL + GitHub Releases page showing both assets.
3. Home screen screenshot showing the dark charcoal + gold UI, **OFFLINE**
   badge, and version footer.
4. Confirmation that **Airplane mode** was enabled, the app was removed from
   Recents, reopened, and did not crash (with a second screenshot if possible).

## Step 9 — Back up the signing key offline

This is part of the Phase 0 Definition of Done.

1. Copy `release.keystore` **and** the password/alias record
   (`signing-secrets.txt`) to at least **two offline, private locations**:
   - a password manager secure note/attachment, and
   - an encrypted archive on a USB drive or external disk kept offline.
2. Do not store them in GitHub, public cloud folders, email, chat, or plain
   photo gallery.
3. Verify you can open `release.keystore` with the saved password (for example
   in KeyStore Explorer or `keytool -list`), without printing the password.
4. Once GitHub secrets are verified and offline backup is confirmed, delete
   `keystore-base64.txt` and `signing-secrets.txt` from the PC if you do not
   need them there. Keep `release.keystore` and the offline backups.

**Why this matters:** Android only allows an installed app to be updated by an
APK signed with the same key. If the keystore or its password is lost, existing
installs cannot be updated without uninstalling them first, which deletes
app-private data.

## Current blocker summary

- CI proof is pending because this PC has no GitHub login/repository access yet.
- Device proof is pending because the S25 Ultra is not connected to this PC.
- Offline backup confirmation is pending until you copy the key to two safe
  offline locations.
