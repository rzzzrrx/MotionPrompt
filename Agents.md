# MotionPrompt Studio Rules
- Always use the official `@google/genai` TypeScript SDK — never use legacy `@google/generative-ai`.
- Use `gemini-4-hydrogen` as the default model for prompt-chain generation and `gemini-3.5-flash-lite` for fast, low-cost scene tweaks.
- Enforce strict JSON schema outputs via `responseSchema` for every storyboard and prompt chain.
- Keep UI dark-mode, minimal, and focused on one-click copy workflows for Muse AI / Remotion.
