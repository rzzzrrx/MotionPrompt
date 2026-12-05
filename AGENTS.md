# MotionPrompt Android Rules
- Build a native Android app using Kotlin, Jetpack Compose, Material 3 (dark mode), and Kotlin DSL (`build.gradle.kts`).
- NEVER use the legacy `generative-ai-android` SDK (it is deprecated and unmaintained).
- Use `gemini-4-hydrogen` for structured prompt-chain generation, `gemini-3.5-flash-lite` for fast scene refinements, and `gemini-3.8-flash-tts` for optional voiceover audio.
- NEVER hardcode API keys in Kotlin source files or `build.gradle.kts`. Read keys strictly from gitignored `local.properties` or secure on-device settings.
- Use Room database for local project history and Kotlinx Serialization for strict JSON parsing.
