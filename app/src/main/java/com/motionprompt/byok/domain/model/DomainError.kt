package com.motionprompt.byok.domain.model

sealed class DomainError(override val message: String) : Exception(message) {
    data object MissingApiKey : DomainError(
        "No Gemini API key connected. Tap \"Add Key\" in the top bar to enter your key."
    )

    data class InvalidApiKey(
        override val message: String = "Invalid Gemini API key. Check your key in Google AI Studio and try again."
    ) : DomainError(message)

    data class RateLimited(
        override val message: String = "Gemini API rate limit hit (HTTP 429). Wait a moment or switch to gemini-3.5-flash-lite."
    ) : DomainError(message)

    data class PaidTierRequired(
        override val message: String = "gemini-4-neon requires a Paid Tier Gemini API key with billing enabled. Switch to gemini-4-hydrogen or gemini-3.5-flash-lite in API Key Settings if you're on the free tier."
    ) : DomainError(message)

    data class NetworkError(
        override val message: String = "Network error. Check your internet connection and try again."
    ) : DomainError(message)

    data class ParseError(
        override val message: String = "Could not parse the structured JSON response from Gemini. Please retry."
    ) : DomainError(message)

    data class ApiError(
        override val message: String,
        val httpCode: Int? = null,
    ) : DomainError(message)
}
