# MotionPrompt BYOK

[![Google Gemini API](https://img.shields.io/badge/Powered%20by-Google%20Gemini%20API-4285F4?style=flat-square&logo=googlegemini&logoColor=white)](https://aistudio.google.com/apikey)
[![Latest Release](https://img.shields.io/github/v/release/rzzzrrx/MotionPrompt?style=flat-square&color=7C3AED)](https://github.com/rzzzrrx/MotionPrompt/releases/latest)
[![Build Debug APK](https://img.shields.io/github/actions/workflow/status/rzzzrrx/MotionPrompt/build-apk.yml?style=flat-square&label=build)](https://github.com/rzzzrrx/MotionPrompt/actions/workflows/build-apk.yml)
[![Android API 26+](https://img.shields.io/badge/Android-API%2026%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![License: MIT](https://img.shields.io/badge/License-MIT-06B6D4?style=flat-square)](LICENSE)

**MotionPrompt BYOK** is a native dark-mode Android app (**Kotlin · Jetpack Compose · Material 3**) built specifically for the **Google Gemini API**. Bring your own free or paid Gemini API key from Google AI Studio to turn any video idea into a structured, copy-ready **AI animation prompt chain** (Design Bible, Storyboard, Voiceover Script, Scene Prompts, and Final Assembly) powered by **Gemini 4** and **Gemini 3.5**—with zero backend servers or subscriptions.

## Download

Download the latest **`MotionPrompt.apk`** from the [**GitHub Releases**](https://github.com/rzzzrrx/MotionPrompt/releases/latest) page and install it on any Android 8.0+ (API 26+) device.

> **Try it immediately without an API key:** The app ships with a pre-loaded sample project (**"Petit Planet - 45s Cozy Space Explainer"**) so you can explore the Design Bible, Storyboard, Scene Prompts, one-tap Copy, Done checkboxes, and Markdown Share right away.

## BYOK Gemini API Key Setup

MotionPrompt BYOK contains **zero hardcoded API keys** and requires **no Firebase or backend server**. Your key is encrypted locally on your device using **Google Tink (`AES256_GCM` + Android Keystore)** and stored in **Jetpack DataStore**, and is sent only directly to the Gemini Developer REST API (`x-goog-api-key` header).

1. Create a Gemini API key in [Google AI Studio](https://aistudio.google.com/apikey).
2. Open **MotionPrompt BYOK** and tap the **`Add Key`** pill in the top bar.
3. Paste your API key into the masked input field and tap **`Test Key`** (automatically verifies and saves on success) or **`Save Key`**.
4. Pick your preferred generation model:
   - **`gemini-4-hydrogen`** *(Default · Free & Paid Tier)* for full prompt-chain generation.
   - **`gemini-3.5-flash-lite`** *(Fast & Cheap)* for lower-cost generation and instant one-card **Refine** edits.
   - **`gemini-4-neon`** *(Gemini 4 Neon — Paid Tier Only)* for maximum reasoning quality with a billing-enabled Gemini API key.
5. You can remove your key from the device at any time via **`Clear Key`**.

## Features

- **Strict JSON Prompt Chain Generation (`responseSchema`)**:
  - **Phase A · Design Bible**: Hex color palette swatches, persistent background rules, plain-language motion & easing direction, and a strict **bottom 22% caption safe zone**.
  - **Storyboard & Script**: 6–8s scene timeline with timestamps, voiceover lines, visual beats, and a one-tap **Copy Script** button.
  - **Scene Prompts (1..N)**: Copy-ready universal animation prompts with transition-in, framing, second-by-second motion beats, negative constraints, and caption sync.
  - **Final Assembly Prompt**: Master timeline stitching, persistent background layering, audio ducking, and caption sync.
- **One-Tap Workflow**: Copy button, persistent **Done** checkboxes (Room database), and per-card **Refine** powered by `gemini-3.5-flash-lite`.
- **Flexible Brief Builder**: Topic, Duration (`30s` / `45s` / `60s`), Aspect Ratio (`9:16` / `16:9`), Visual Style (`Space Explainer`, `Cozy Game Promo`, `Minimal Tech`, or `Custom`), Language (`English` / `Indonesian`), and optional **Target AI** (`Universal (Any AI)`, `AI Video (Veo / Runway / Kling)`, or `Code Animation (Remotion / Three.js)`).
- **Markdown Export**: Share the complete prompt pack via the Android Share Sheet.

## Building & Publishing Releases (GitHub Actions)

Every push to `main` automatically builds `app/build/outputs/apk/debug/app-debug.apk` via [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) and uploads it as a 7-day workflow artifact.

To publish a versioned GitHub Release with **`MotionPrompt.apk`** attached:

```bash
git tag v1.0.0
git push origin v1.0.0
```

## License

Licensed under the [MIT License](LICENSE).
