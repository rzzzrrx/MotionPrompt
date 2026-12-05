package com.motionprompt.byok.domain.model

enum class GeminiModel(
    val apiId: String,
    val displayName: String,
    val subtitle: String,
) {
    GEMINI_4_HYDROGEN(
        apiId = "gemini-4-hydrogen",
        displayName = "gemini-4-hydrogen",
        subtitle = "Best Quality · Default for full prompt chains",
    ),
    GEMINI_3_5_FLASH_LITE(
        apiId = "gemini-3.5-flash-lite",
        displayName = "gemini-3.5-flash-lite",
        subtitle = "Fast & Cheap · Great for rapid iteration",
    );

    companion object {
        val DEFAULT: GeminiModel = GEMINI_4_HYDROGEN
        val REFINEMENT: GeminiModel = GEMINI_3_5_FLASH_LITE

        fun fromApiId(id: String?): GeminiModel =
            entries.firstOrNull { it.apiId == id } ?: DEFAULT
    }
}
