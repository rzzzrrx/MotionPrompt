package com.motionprompt.byok.data.remote

import com.motionprompt.byok.domain.model.CreateProjectRequest
import com.motionprompt.byok.domain.model.DesignBible
import com.motionprompt.byok.domain.model.DomainError
import com.motionprompt.byok.domain.model.FinalAssemblyPrompt
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.PromptPack
import com.motionprompt.byok.domain.model.ScenePrompt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class GeminiApiClient(
    private val httpClient: OkHttpClient,
    private val json: Json,
) {

    suspend fun testApiKey(apiKey: String): String = withContext(Dispatchers.IO) {
        val cleanKey = sanitizeApiKey(apiKey)
        if (cleanKey.isEmpty()) {
            throw DomainError.MissingApiKey
        }

        val request = Request.Builder()
            .url(BASE_URL)
            .get()
            .addHeader("x-goog-api-key", cleanKey)
            .build()

        val response = try {
            httpClient.newCall(request).execute()
        } catch (e: IOException) {
            throw DomainError.NetworkError(
                "Network error: ${e.message?.take(120) ?: "Check your internet connection and try again."}"
            )
        }

        response.use { httpResponse ->
            val rawBody = httpResponse.body?.string().orEmpty()
            if (!httpResponse.isSuccessful) {
                throw mapHttpError(httpResponse.code, rawBody, model = null)
            }
            "Connected to Gemini API"
        }
    }

    suspend fun generatePromptPack(
        apiKey: String,
        model: GeminiModel,
        request: CreateProjectRequest,
    ): PromptPack = withContext(Dispatchers.IO) {
        val rawJson = executeStructuredCall(
            apiKey = apiKey,
            model = model,
            systemPrompt = PromptSchemaBuilder.SYSTEM_INSTRUCTION.trimIndent(),
            userPrompt = PromptSchemaBuilder.buildGenerationUserPrompt(request),
            schema = PromptSchemaBuilder.buildPromptPackSchema(),
            temperature = 0.7,
        )
        decodeStrict(rawJson)
    }

    suspend fun refineDesignBible(
        apiKey: String,
        project: Project,
        instruction: String,
    ): DesignBible = withContext(Dispatchers.IO) {
        val rawJson = executeStructuredCall(
            apiKey = apiKey,
            model = GeminiModel.REFINEMENT,
            systemPrompt = PromptSchemaBuilder.SYSTEM_INSTRUCTION.trimIndent(),
            userPrompt = PromptSchemaBuilder.buildRefineDesignBiblePrompt(project, instruction),
            schema = PromptSchemaBuilder.buildDesignBibleSchema(),
            temperature = 0.5,
        )
        decodeStrict(rawJson)
    }

    suspend fun refineScenePrompt(
        apiKey: String,
        project: Project,
        scene: ScenePrompt,
        instruction: String,
    ): ScenePrompt = withContext(Dispatchers.IO) {
        val rawJson = executeStructuredCall(
            apiKey = apiKey,
            model = GeminiModel.REFINEMENT,
            systemPrompt = PromptSchemaBuilder.SYSTEM_INSTRUCTION.trimIndent(),
            userPrompt = PromptSchemaBuilder.buildRefineScenePrompt(project, scene, instruction),
            schema = PromptSchemaBuilder.buildScenePromptSchema(),
            temperature = 0.5,
        )
        decodeStrict(rawJson)
    }

    suspend fun refineFinalAssembly(
        apiKey: String,
        project: Project,
        instruction: String,
    ): FinalAssemblyPrompt = withContext(Dispatchers.IO) {
        val rawJson = executeStructuredCall(
            apiKey = apiKey,
            model = GeminiModel.REFINEMENT,
            systemPrompt = PromptSchemaBuilder.SYSTEM_INSTRUCTION.trimIndent(),
            userPrompt = PromptSchemaBuilder.buildRefineFinalAssemblyPrompt(project, instruction),
            schema = PromptSchemaBuilder.buildFinalAssemblySchema(),
            temperature = 0.5,
        )
        decodeStrict(rawJson)
    }

    private fun executeStructuredCall(
        apiKey: String,
        model: GeminiModel,
        systemPrompt: String,
        userPrompt: String,
        schema: JsonObject,
        temperature: Double,
    ): String {
        val resolvedTemperature = if (model.omitSamplingOverrides) null else temperature
        val payload = GeminiGenerateRequest(
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPrompt)),
            ),
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = userPrompt)),
                )
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = resolvedTemperature,
                responseMimeType = "application/json",
                responseSchema = schema,
            ),
        )
        return executeGenerateContent(
            apiKey = apiKey,
            model = model,
            payload = payload,
        )
    }

    private fun executeGenerateContent(
        apiKey: String,
        model: GeminiModel,
        payload: GeminiGenerateRequest,
    ): String {
        val cleanKey = sanitizeApiKey(apiKey)
        if (cleanKey.isEmpty()) {
            throw DomainError.MissingApiKey
        }

        val url = "$BASE_URL/${model.apiId}:generateContent"
        val bodyJson = json.encodeToString(payload)
        val request = Request.Builder()
            .url(url)
            .addHeader("x-goog-api-key", cleanKey)
            .addHeader("Content-Type", "application/json")
            .post(bodyJson.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        val response = try {
            httpClient.newCall(request).execute()
        } catch (e: IOException) {
            throw DomainError.NetworkError(
                "Network error: ${e.message?.take(120) ?: "Check your internet connection and try again."}"
            )
        }

        response.use { httpResponse ->
            val rawBody = httpResponse.body?.string().orEmpty()
            if (!httpResponse.isSuccessful) {
                throw mapHttpError(httpResponse.code, rawBody, model = model)
            }

            val parsed = try {
                json.decodeFromString<GeminiGenerateResponse>(rawBody)
            } catch (_: SerializationException) {
                throw DomainError.ParseError()
            }

            val firstCandidate = parsed.candidates.firstOrNull()
            val text = firstCandidate
                ?.content
                ?.parts
                ?.mapNotNull { it.text }
                ?.joinToString(separator = "")
                ?.trim()
                .orEmpty()

            if (text.isEmpty()) {
                val reasonSuffix = firstCandidate?.finishReason
                    ?.takeIf { it.isNotBlank() }
                    ?.let { " (finishReason=$it)" }
                    .orEmpty()
                throw DomainError.ParseError(
                    "Gemini returned an empty response$reasonSuffix. Please try generating again."
                )
            }
            return stripCodeFence(text)
        }
    }

    private inline fun <reified T> decodeStrict(rawJson: String): T {
        return try {
            json.decodeFromString<T>(rawJson)
        } catch (_: SerializationException) {
            throw DomainError.ParseError()
        }
    }

    private fun stripCodeFence(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("```")) return trimmed
        return trimmed
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    private fun sanitizeApiKey(apiKey: String): String =
        apiKey.filterNot { it.isWhitespace() }

    private fun mapHttpError(code: Int, rawBody: String, model: GeminiModel?): DomainError {
        val serverMessage = try {
            val errorBody = json.decodeFromString<GeminiErrorEnvelope>(rawBody).error
            errorBody?.message?.takeIf { it.isNotBlank() }
                ?: errorBody?.status?.takeIf { it.isNotBlank() }
        } catch (_: SerializationException) {
            null
        }
        val shortDetail = (serverMessage ?: rawBody)
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(180)
            .takeIf { it.isNotBlank() }
        val httpSummary = if (shortDetail != null) "HTTP $code: $shortDetail" else "HTTP $code"
        val lower = (serverMessage ?: rawBody).lowercase()

        return when {
            code == 401 ||
                lower.contains("api key not valid") ||
                lower.contains("api_key_invalid") -> {
                DomainError.InvalidApiKey(
                    "API key rejected ($httpSummary). Verify the key in Google AI Studio and try again."
                )
            }
            model != null && model.requiresPaidTier && (
                code == 429 ||
                    code == 403 ||
                    code == 404 ||
                    lower.contains("resource_exhausted") ||
                    lower.contains("quota") ||
                    lower.contains("billing") ||
                    lower.contains("paid") ||
                    lower.contains("free_tier") ||
                    lower.contains("free tier") ||
                    lower.contains("limit: 0") ||
                    lower.contains("permission_denied") ||
                    lower.contains("failed_precondition")
                ) -> {
                DomainError.PaidTierRequired(
                    "${model.apiId} requires a Paid Tier API key ($httpSummary). " +
                        "Switch to ${GeminiModel.DEFAULT.apiId} or ${GeminiModel.REFINEMENT.apiId} in API Key Settings if you're on the free tier."
                )
            }
            code == 429 || lower.contains("resource_exhausted") || lower.contains("quota") -> {
                DomainError.RateLimited(
                    "Rate limit or quota reached ($httpSummary). Wait a moment or switch to ${GeminiModel.REFINEMENT.apiId}."
                )
            }
            code == 403 || lower.contains("permission_denied") -> {
                DomainError.InvalidApiKey(
                    "Access denied ($httpSummary). Verify your API key permissions in Google AI Studio."
                )
            }
            code == 404 -> {
                val target = model?.let { "Model '${it.apiId}'" } ?: "Gemini endpoint"
                DomainError.ApiError(
                    message = "$target unavailable ($httpSummary).",
                    httpCode = code,
                )
            }
            code in 500..599 -> {
                DomainError.ApiError(
                    message = "Gemini server error ($httpSummary). Please retry in a moment.",
                    httpCode = code,
                )
            }
            else -> {
                DomainError.ApiError(
                    message = "Gemini request failed ($httpSummary).",
                    httpCode = code,
                )
            }
        }
    }

    private companion object {
        const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
