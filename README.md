# ClearMail (CM) v1.0.0

**On-Device Gmail & SMS Smart Guard + Personalized Bulk Mailer**
Developed & Designed by **Sudip Das** (`github.com/sudip9933das`)

## Core Features
- **100% On-Device Privacy:** Zero backend servers. Metadata-first scoring (`0–100`) runs locally on your phone using Room DB and DataStore.
- **Smart Scoring Engine:** Evaluates VIP whitelist, BlackHole blocklist, urgent/junk keywords, sender frequency & reply ratio, `List-Unsubscribe` headers, and SMS telemarketer prefixes.
- **Auto-Suggestions Engine:** Automatically recommends blocking noisy senders, marking OTP/Bank senders as VIP, and enabling Keep Newest rules.
- **Bundles & Heavy Mail Slicer:** Group Gmail + SMS by sender, Junk, `> 5 MB` heavy attachments, Newsletters, and OTPs. Includes **Keep Newest** and **One-Tap BlackHole** (also creates a Gmail auto-filter when connected).
- **SMS Dual Mode:** Works in Companion Mode (`READ_SMS` / `RECEIVE_SMS` for alerts + 1-tap Copy OTP) or optional Full SMS Handler Mode (`ROLE_SMS` for native inbox deletion).
- **Personalized Bulk Mail (Mail Merge):** Guided 3-step wizard (`Template` → `Recipients & Fields` → `Preview & Send`) with `{{variable}}` detection, CSV import, missing-field warnings, individual previews, and **Human-Like Randomized Delays** (Min–Max interval + batch cooling pauses).
- **GitHub In-App Auto-Updater:** Checks `releases/latest`, displays an update badge dot on Settings + Home banner, downloads the APK with progress, and launches the Android installer via `FileProvider`.
- **In-App Policies & Legal:** Privacy Policy, Google API Limited Use Disclosure, Permissions Guide, Terms of Use, Data Safety Summary, Open-Source Licenses, and Developer Credits.

## One-Time Google Cloud Setup (For Live Gmail API)
1. Go to [Google Cloud Console](https://console.cloud.google.com/) and create a free project named **ClearMail**.
2. Enable **Gmail API** under *APIs & Services → Library*.
3. Configure **OAuth Consent Screen** (External → add your own email under **Test Users**; no verification or fee required for personal use).
4. Add scopes: `gmail.modify` and `gmail.send`.
5. Create an **OAuth 2.0 Client ID** for **Android** with:
   - Package name: `com.sudipdas.clearmail`
   - SHA-1 fingerprint of your debug/release keystore.

## Build & Push via GitHub Actions (Termux)
Every push to `main` triggers `.github/workflows/android-build.yml`, compiles the APK, and publishes a **GitHub Release** that the in-app updater automatically detects.

```bash
unzip ClearMail-v1.0.0.zip -d ClearMail && cd ClearMail
git init && git add . && git commit -m "Initial ClearMail v1.0.0"
git branch -M main && git remote add origin https://github.com/streetzone/ClearMail.git
git push -u origin main
```

---
*Created by Sudip Das • 100% On-Device Architecture*
