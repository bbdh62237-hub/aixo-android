# Modifications to AirPilot

This repository is a modified fork of [AirPilot](https://github.com/0PeterAdel/airpilot) by Peter Adel, licensed under the Apache License 2.0. Per Section 4(b) of the license, this file records what we changed.

Base: AirPilot v1.5.0 (upstream commit `1b45ef4`).

## 2027-01-01 — first Aixo build

1. **Identity.** App name is `Aixo` (Arabic `أكسو`) instead of `AirPilot`, in both the English and Arabic resources.
2. **Application ID.** `com.aixo.assistant` (debug variant: `com.aixo.assistant.debug`), so it installs alongside the upstream app instead of colliding with it. The Kotlin package `io.airpilot.android` is unchanged in this build to keep the diff reviewable.
3. **Launcher mark.** New adaptive-icon foreground `ic_aixo_mark` (our own letterform). The upstream Orb/cursor drawable is no longer used as the app icon.
4. **Palette.** Accent colours moved to Aixo's sky blue (`#0EA5E9`, `#38BDF8`) and the launcher background to `#05080D`. The OLED black canvas is unchanged.
5. **Voice and language.** The Smart Vision and Gemini Live system prompts now default to Egyptian colloquial Arabic, and the identity block states plainly that this is a modified AirPilot fork rather than presenting upstream work as ours. The upstream "praise the creator" block was removed.
6. **Wake word.** Default phrase is `يا أكسو`, and the preset list is Arabic-first.
7. **Update channel.** The mandatory-updater now points at this repository's releases, not upstream, so an Aixo build can never be pushed onto AirPilot's release train (or the reverse).
8. **Links.** In-app GitHub and privacy links point here.
9. **CI.** Added `.github/workflows/aixo-apk.yml`, which builds and publishes the APK on every push to `main`.

## Known gaps in this build

- The floating in-app orb indicator is still upstream UI (named in the upstream trademark notice) and is scheduled for replacement.
- The app still talks to model providers directly. The Aixo server endpoint is not wired yet, so there is no shared memory between the phone, the WhatsApp bot and the web chat.
- No custom signing key yet: builds are debug-signed.
