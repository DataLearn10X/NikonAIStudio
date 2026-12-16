# Phone-only workflow verification

**Verified on:** 2026-12-16 (UTC)
**Scope:** Phase 0 decision for building and installing Nikon AI Studio without Android Studio.

Free tiers and app availability change. Re-check the official links below before
depending on any quota or tool. GitHub API facts were read on 2026-12-16.

## 1. Verification table

| Option | Verified status on 2026-12-16 | What it means for this project | Official source |
|---|---|---|---|
| **GitHub Actions** (cloud build) | Standard GitHub-hosted runners are **free for public repositories**. On GitHub Free **private** repositories, usage draws from **$12 USD/month included compute usage** (a money allowance, not a fixed number of minutes). Private repos also get **500 MB** artifact storage (shared with Packages) and **10 GB** Actions cache per repository. | Primary build engine. Use a **public** repo for zero runner cost. A private repo can work within the $12 included usage, but extra usage can be billed. | [Actions billing](https://docs.github.com/en/billing/concepts/product-billing/github-actions) · [Hosted runners reference](https://docs.github.com/en/actions/reference/runners/github-hosted-runners) |
| **GitHub Releases** (APK delivery) | Releases are based on Git tags. One release can hold up to **1,000 assets**; each asset must be **under 2 GiB**. There is **no total release size or bandwidth limit**. | Push a `v*` tag → `release.yml` builds the signed APK, verifies it, and attaches `NikonAIStudio-vX.Y.Z.apk` plus its SHA-256 file. | [About releases](https://docs.github.com/en/repositories/releasing-projects-on-github/about-releases) |
| **GitHub Codespaces** (optional browser terminal) | GitHub Free personal accounts include **120 hours compute** and **15 GB-month storage**. | Optional fallback editor/terminal in Chrome. Useful for pushing a tag or editing files from a phone. Not an Android emulator, and the mobile browser UI is cramped. | [Codespaces billing](https://docs.github.com/en/billing/concepts/product-billing/github-codespaces) · [Codespaces overview](https://docs.github.com/en/codespaces/overview) |
| **AndroidIDE** | Repository **archived**; last push **2024-10-18**; latest release `v2.7.1-beta` published **2024-01-20**; GPL-3.0. The project site also shows as archived. | **Do not use.** No longer maintained. | [GitHub repo](https://github.com/AndroidIDEOfficial/AndroidIDE) · [androidide.com](https://androidide.com/) |
| **CodeAssist** | **Active.** Latest release `v3.56.0` published **2026-12-16**; last push **2026-12-16**; GPL-3.0; 2,329 stars. | Optional experimental on-device code editor. Not part of our build pipeline and not tested for this project. | [GitHub repo](https://github.com/tyron12233/CodeAssist) · [v3.56.0 release](https://github.com/tyron12233/CodeAssist/releases/tag/v3.56.0) |
| **AIDE** | Google Play listing `com.aide.ui` returned **HTTP 404** on 2026-12-16. `android-ide.com` still returned HTTP 200, but the Play listing was not available. | **Do not rely on it.** No working Play Store install path was verified. | [Play listing (404)](https://play.google.com/store/apps/details?id=com.aide.ui) · [android-ide.com](https://android-ide.com/) |
| **Firebase Studio** | Still labelled **Preview**. Official docs state **new workspace creation and user signup are no longer supported** (existing workspaces only). | **Not suitable as the fallback.** A new user cannot create a fresh workspace. | [Firebase Studio docs](https://firebase.google.com/docs/studio) |
| **Google Cloud Shell** (chosen fallback) | Default quota is **50 hours per week**, reset every 7 days. Includes **5 GB free persistent disk storage** mounted as `$HOME`. Browser-based Linux shell/VM; no Android emulator. | **Fallback** if Codespaces is unavailable or its quota runs out. Can run Git, JDK 17, Gradle, and `git push`. | [Cloud Shell quotas and limits](https://cloud.google.com/shell/docs/quotas-limits) · [Cloud Shell](https://cloud.google.com/shell) |

## 2. Primary recommendation

**Use GitHub website + GitHub Actions + GitHub Releases, managed from Android
Chrome. Create the repository as Public.**

Why this one:

- Public repositories get standard GitHub-hosted runners for free, so there is
  no monthly compute-credit maths to worry about.
- The source code contains no photos, passwords, or signing keys. The keystore
  stays outside the repository and inside GitHub Actions secrets.
- Every push is checked automatically (lint + debug build + offline/ABI checks).
- A version tag produces a signed release APK that can be downloaded directly
  from the Releases page in Chrome and installed on the Galaxy S25 Ultra.
- Older releases stay available for rollback.

**Private repo option:** If the repository must be private, GitHub Free includes
$12 USD/month of compute usage plus 500 MB artifact storage and 10 GB cache.
This small Compose build should fit, but usage beyond the included amount can be
billed. Set a spending limit of $0 if you want a hard stop.

## 3. Exact Android Chrome workflow

The project already exists locally at
`C:\Users\SHUBHAM S\Documents\NikonAIStudio`. The first upload is a one-time PC
push because mobile Chrome cannot reliably upload a nested Android project tree.
After that, the workflow below is browser-first from Android Chrome.

### Step A — Create the empty repository (Android Chrome)

1. Open Chrome and go to <https://github.com/new> (sign in or create a free
   GitHub account first).
2. **Repository name:** `NikonAIStudio`.
3. Choose **Public**.
4. Leave **Add a README file**, **Add .gitignore**, and **Choose a license**
   unchecked — those files already exist in this project.
5. Tap **Create repository**.
6. Copy the repository URL shown, for example
   `https://github.com/<YOUR_GITHUB_USERNAME>/NikonAIStudio.git`.

### Step B — First push from this PC (one time)

In Windows PowerShell on this PC:

```powershell
cd "C:\Users\SHUBHAM S\Documents\NikonAIStudio"
git init
git branch -M main
git config user.name "YOUR NAME"
git config user.email "YOUR_GITHUB_EMAIL"
git add .
git commit -m "Phase 0: Nikon AI Studio scaffold"
git remote add origin https://github.com/<YOUR_GITHUB_USERNAME>/NikonAIStudio.git
git push -u origin main
```

- Use the same email as your GitHub account (or your GitHub noreply email).
- If a browser sign-in window opens, sign in to GitHub and approve it.
- `.gitignore` excludes build outputs and all keystore/secret file patterns.
- Never add `release.keystore`, `keystore-base64.txt`, `signing-secrets.txt`, or
  any password to the repository.

### Step C — Add the four signing secrets (Android Chrome)

1. Open `https://github.com/<YOUR_GITHUB_USERNAME>/NikonAIStudio` in Chrome.
2. Tap the **Settings** tab (gear icon; if tabs are hidden, use the repository
   menu).
3. Under **Security**, open **Secrets and variables → Actions**.
4. Tap **New repository secret** for each of these four names:

   | Secret name | Value source |
   |---|---|
   | `ANDROID_KEYSTORE_BASE64` | Contents of `C:\Users\SHUBHAM S\Documents\NikonAIStudio-signing\keystore-base64.txt` |
   | `ANDROID_KEYSTORE_PASSWORD` | Password line in `signing-secrets.txt` |
   | `ANDROID_KEY_ALIAS` | `nikonaistudio` |
   | `ANDROID_KEY_PASSWORD` | Same password as `ANDROID_KEYSTORE_PASSWORD` |

5. Do not paste any secret into chat, screenshots, an issue, or a file inside
   the repository.

### Step D — Verify the automatic build (Android Chrome)

1. Open the **Actions** tab.
2. Tap the workflow **Build** and open the latest run triggered by your push.
3. Wait for the green check. It runs `lintDebug`, builds the debug APK, checks
   that `android.permission.INTERNET` is absent, and checks `arm64-v8a` is the
   only native ABI.
4. If it is red, open the failed step and share the error text (no secrets).

### Step E — Create the signed release (tag push)

From the PC terminal (or a Codespaces terminal opened from Chrome):

```powershell
cd "C:\Users\SHUBHAM S\Documents\NikonAIStudio"
git tag -a v0.1.0 -m "Phase 0: first signed APK"
git push origin v0.1.0
```

This triggers **Release** (`release.yml`). It builds a signed release APK with
`versionName = 0.1.0` and `versionCode = run number`, verifies the signature,
permissions, SDK levels and ABI, then publishes a GitHub Release with:

- `NikonAIStudio-v0.1.0.apk`
- `NikonAIStudio-v0.1.0.apk.sha256`

### Step F — Download and install from GitHub Releases (Android Chrome)

1. In Chrome, open
   `https://github.com/<YOUR_GITHUB_USERNAME>/NikonAIStudio/releases`.
2. Tap the release **Nikon AI Studio v0.1.0**.
3. Under **Assets**, tap `NikonAIStudio-v0.1.0.apk`.
4. If Chrome asks, tap **Download** or **Download anyway**.
5. Open the Chrome download notification (or **Downloads** from the three-dot
   menu) and tap the APK.
6. If Android blocks the install, tap **Settings → Allow from this source**,
   enable Chrome, go back, and tap **Install** again.
7. If Google Play Protect shows an unknown-app warning, tap **More details →
   Install anyway**. This is expected for a personal self-signed app that is not
   distributed through the Play Store.
8. Tap **Open** when installation finishes.

### Step G — Offline proof on the Galaxy S25 Ultra

1. Confirm the dark charcoal + gold home screen appears with the **OFFLINE**
   badge and the version label at the bottom.
2. Turn on **Airplane mode**.
3. Remove Nikon AI Studio from **Recents**, then reopen it from the app drawer.
4. Confirm it launches again with no crash and the offline UI is fully visible.
5. Take one screenshot of the home screen and one after the airplane-mode
   relaunch. Share them (or confirm both checks) as Phase 0 evidence.

## 4. Fallback workflow (only if Codespaces is unavailable)

1. Open <https://shell.cloud.google.com> in Android Chrome.
2. Clone the repository, edit files with `nano`, and `git push` as usual.
3. Use the same GitHub Actions and GitHub Releases pages for build, release, and
   APK download.
4. Cloud Shell gives 50 hours/week and 5 GB persistent storage. It does not run
   an Android emulator, so the real S25 Ultra is still the test device.

## 5. Rollback

Keep every release on the Releases page. To roll back, install the previous
release APK. If Android refuses to install an older `versionCode` on top of a
newer one, uninstalling first clears app data — during Phase 0 there is no user
data to lose, but in later phases exports are stored in shared storage and must
be kept.
