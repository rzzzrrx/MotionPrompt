package com.motionprompt.byok.domain.usage

import com.motionprompt.byok.domain.model.GeminiModel

object UsageCostCalculator {

    data class ModelPricing(
        val inputUsdPerMillion: Double,
        val outputUsdPerMillion: Double,
    )

    private val pricingByModelId: Map<String, ModelPricing> = mapOf(
        GeminiModel.GEMINI_4_NEON.apiId to ModelPricing(
            inputUsdPerMillion = 3.00,
            outputUsdPerMillion = 15.00,
        ),
        GeminiModel.GEMINI_4_HYDROGEN.apiId to ModelPricing(
            inputUsdPerMillion = 1.50,
            outputUsdPerMillion = 7.50,
        ),
        GeminiModel.GEMINI_3_8_FLASH.apiId to ModelPricing(
            inputUsdPerMillion = 0.75,
            outputUsdPerMillion = 3.75,
        ),
        GeminiModel.GEMINI_3_5_FLASH_LITE.apiId to ModelPricing(
            inputUsdPerMillion = 0.30,
            outputUsdPerMillion = 2.50,
        ),
    )

    private val defaultPricing = ModelPricing(
        inputUsdPerMillion = 1.50,
        outputUsdPerMillion = 7.50,
    )

    fun pricingFor(modelId: String): ModelPricing =
        pricingByModelId[modelId] ?: defaultPricing

    fun estimateCostUsd(
        modelId: String,
        inputTokens: Int,
        outputTokens: Int,
        thinkingTokens: Int,
    ): Double {
        val pricing = pricingFor(modelId)
        val billableInput = inputTokens.coerceAtLeast(0).toDouble()
        val billableOutput = (outputTokens.coerceAtLeast(0) + thinkingTokens.coerceAtLeast(0)).toDouble()
        return (billableInput * pricing.inputUsdPerMillion +
            billableOutput * pricing.outputUsdPerMillion) / 1_000_000.0
    }
}
