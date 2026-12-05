package com.motionprompt.byok.domain.model

enum class GeminiModel(
    val apiId: String,
    val displayName: String,
    val subtitle: String,
    val requiresPaidTier: Boolean = false,
    val omitSamplingOverrides: Boolean = false,
) {
    GEMINI_4_HYDROGEN(
        apiId = "gemini-4-hydrogen",
        displayName = "gemini-4-hydrogen",
        subtitle = "Default · Best quality for free & paid tiers",
        omitSamplingOverrides = true,
    ),
    GEMINI_3_5_FLASH_LITE(
        apiId = "gemini-3.5-flash-lite",
        displayName = "gemini-3.5-flash-lite",
        subtitle = "Fast & Cheap · Great for rapid iteration",
    ),
    GEMINI_4_NEON(
        apiId = "gemini-4-neon",
        displayName = "Gemini 4 Neon — Paid Tier Only",
        subtitle = "gemini-4-neon · Highest quality (requires billed API key)",
        requiresPaidTier = true,
        omitSamplingOverrides = true,
    );

    companion object {
        val DEFAULT: GeminiModel = GEMINI_4_HYDROGEN
        val REFINEMENT: GeminiModel = GEMINI_3_5_FLASH_LITE

        fun fromApiId(id: String?): GeminiModel =
            entries.firstOrNull { it.apiId == id } ?: DEFAULT
    }
}
