package com.motionprompt.byok.domain.model

enum class ThinkingDepth(
    val apiValue: String,
    val label: String,
    val description: String,
) {
    LOW(
        apiValue = "LOW",
        label = "Low",
        description = "Faster responses with lighter reasoning",
    ),
    MEDIUM(
        apiValue = "MEDIUM",
        label = "Medium",
        description = "Balanced speed & reasoning (default)",
    ),
    HIGH(
        apiValue = "HIGH",
        label = "High",
        description = "Deepest reasoning, slower responses",
    );

    companion object {
        val DEFAULT: ThinkingDepth = MEDIUM

        fun fromApiValue(value: String?): ThinkingDepth =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: DEFAULT
    }
}

enum class GeminiModel(
    val apiId: String,
    val displayName: String,
    val subtitle: String,
    val requiresPaidTier: Boolean = false,
    val omitSamplingOverrides: Boolean = false,
    val supportsThinkingLevel: Boolean = false,
    val defaultDailyRequestCap: Int = 25,
    val defaultDailyTokenCap: Long = 250_000L,
) {
    GEMINI_4_HYDROGEN(
        apiId = "gemini-4-hydrogen",
        displayName = "gemini-4-hydrogen",
        subtitle = "Best Free Quality · Default for free & paid tiers",
        omitSamplingOverrides = true,
        supportsThinkingLevel = true,
        defaultDailyRequestCap = 25,
        defaultDailyTokenCap = 250_000L,
    ),
    GEMINI_3_8_FLASH(
        apiId = "gemini-3.8-flash",
        displayName = "gemini-3.8-flash",
        subtitle = "Balanced Free · Fast & capable everyday model",
        defaultDailyRequestCap = 50,
        defaultDailyTokenCap = 500_000L,
    ),
    GEMINI_3_5_FLASH_LITE(
        apiId = "gemini-3.5-flash-lite",
        displayName = "gemini-3.5-flash-lite",
        subtitle = "Highest Free Quota / Fast · Great for rapid iteration",
        defaultDailyRequestCap = 200,
        defaultDailyTokenCap = 1_000_000L,
    ),
    GEMINI_4_NEON(
        apiId = "gemini-4-neon",
        displayName = "Gemini 4 Neon — Paid Tier Only",
        subtitle = "gemini-4-neon · Highest quality (requires billed API key)",
        requiresPaidTier = true,
        omitSamplingOverrides = true,
        supportsThinkingLevel = true,
        defaultDailyRequestCap = 100,
        defaultDailyTokenCap = 2_000_000L,
    );

    companion object {
        val DEFAULT: GeminiModel = GEMINI_4_HYDROGEN
        val REFINEMENT: GeminiModel = GEMINI_3_5_FLASH_LITE

        fun fromApiId(id: String?): GeminiModel =
            entries.firstOrNull { it.apiId == id } ?: DEFAULT
    }
}
