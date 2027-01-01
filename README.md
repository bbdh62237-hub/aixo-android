# Aixo — أكسو

A personal Android assistant, built for one owner. It wakes on **"يا أكسو"**, hears you, sees the screen, and acts on the phone.

This is a **modified fork** of [AirPilot](https://github.com/0PeterAdel/airpilot) by Peter Adel (Apache License 2.0). The engine is his work. The name, the look, the Egyptian Arabic default and the Aixo brain are ours. Everything we changed is listed in [MODIFICATIONS.md](MODIFICATIONS.md), and the original [NOTICE](NOTICE) is kept in full.

## Build

Every push to `main` runs GitHub Actions, which assembles a debug-signed APK and publishes it as a release asset:

https://github.com/bbdh62237-hub/aixo-android/releases

Local build needs JDK 21 and Android SDK 37 (compileSdk 37, minSdk 30 = Android 11 and up):

```bash
./gradlew :app:assembleDebug
```

## Install on the phone (Samsung, Android 13+)

1. Download the newest `Aixo-*.apk` from Releases.
2. Open **App info → ⋮ → Allow restricted settings** for the file manager or browser you downloaded with, then install.
3. Open Aixo → **Get started** → paste a free Google AI Studio Gemini key (or connect OpenRouter / Groq / Ollama).
4. Settings → Accessibility → Installed apps → **Aixo Controls** → ON. Then set Battery to **No restrictions**.
5. Wake word: menu → **Wake Word & Voice Match** → download the on-device model pack, set the phrase to **يا أكسو**, enroll your voice.

## Why this repo exists

The phone app is the first half of Aixo. The brain is the Aixo server (memory, files, sites, WhatsApp), so the phone does not need its own per-device API key forever. Today the app answers through the providers it supports; the Aixo endpoint is the next step.

## Attribution and trademarks

- Upstream project: **AirPilot**, Copyright 2026 Peter Adel / AirPilot Contributors, Apache License 2.0. Source: https://github.com/0PeterAdel/airpilot
- This fork is not affiliated with or endorsed by the upstream author.
- The upstream NOTICE reserves the "AirPilot" name and its Orb/cursor marks. This fork does not use them to brand the product: the app name, the launcher mark and the accent palette are ours. The floating in-app orb indicator is still upstream UI and is scheduled for replacement.

## Privacy

No analytics, no server of ours in the loop. API keys are encrypted on device with AndroidKeyStore. See the upstream security model in [SECURITY.md](SECURITY.md).
