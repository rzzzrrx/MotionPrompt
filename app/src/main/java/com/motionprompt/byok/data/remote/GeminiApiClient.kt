package com.motionprompt.byok.data.remote

import com.motionprompt.byok.domain.director.ContentMode
import com.motionprompt.byok.domain.director.PromptDirectorEngine
import com.motionprompt.byok.domain.model.CreateProjectRequest
import com.motionprompt.byok.domain.model.DesignBible
import com.motionprompt.byok.domain.model.DomainError
import com.motionprompt.byok.domain.model.EnhanceMode
import com.motionprompt.byok.domain.model.FinalAssemblyMode
import com.motionprompt.byok.domain.model.FinalAssemblyPrompt
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.LanguageOption
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.PromptPack
import com.motionprompt.byok.domain.model.RateLimitReason
import com.motionprompt.byok.domain.model.ScenePrompt
import com.motionprompt.byok.domain.model.ThinkingDepth
import com.motionprompt.byok.domain.model.TokenUsage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.io.InterruptedIOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.Duration
import java.time.Instant
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import kotlin.math.ceil
import kotlin.random.Random

@Serializable
private data class EnhanceIdeaPayload(
    @SerialName("enhanced_topic")
    val enhancedTopic: String = "",
)

data class GeminiCallResult<T>(
    val data: T,
    val usage: TokenUsage?,
)

private data class RawGenerateResult(
    val text: String,
    val usage: TokenUsage?,
)

private data class HttpAttemptResult(
    val code: Int,
    val isSuccessful: Boolean,
    val rawBody: String,
    val retryAfterHeader: String?,
)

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

        val attempt = executeHttpCall(request)
        if (!attempt.isSuccessful) {
            throw mapHttpError(
                code = attempt.code,
                rawBody = attempt.rawBody,
                model = null,
                retryAfterHeader = attempt.retryAfterHeader,
            )
        }
        "Connected to Gemini API"
    }

    suspend fun generatePromptPack(
        apiKey: String,
        model: GeminiModel,
        thinkingDepth: ThinkingDepth = ThinkingDepth.DEFAULT,
        request: CreateProjectRequest,
        onStatusUpdate: ((String) -> Unit)? = null,
    ): GeminiCallResult<PromptPack> = withContext(Dispatchers.IO) {
        val rawResult = executeStructuredCall(
            apiKey = apiKey,
            model = model,
            thinkingDepth = thinkingDepth,
            systemPrompt = PromptSchemaBuilder.buildSystemInstruction(),
            userPrompt = PromptSchemaBuilder.buildGenerationUserPrompt(request),
            schema = PromptSchemaBuilder.buildPromptPackSchema(),
            temperature = 0.7,
            maxOutputTokens = DEFAULT_MAX_OUTPUT_TOKENS,
            onStatusUpdate = onStatusUpdate,
        )
        GeminiCallResult(
            data = decodeStrict(rawResult.text),
            usage = rawResult.usage,
        )
    }

    suspend fun enhanceIdea(
        apiKey: String,
        roughTopic: String,
        contentMode: ContentMode,
        language: LanguageOption,
        onStatusUpdate: ((String) -> Unit)? = null,
    ): GeminiCallResult<String> = withContext(Dispatchers.IO) {
        val rawResult = executeStructuredCall(
            apiKey = apiKey,
            model = GeminiModel.GEMINI_4_HYDROGEN,
            thinkingDepth = ThinkingDepth.LOW,
            systemPrompt = PromptDirectorEngine.buildSystemInstruction(),
            userPrompt = PromptDirectorEngine.buildEnhanceIdeaPrompt(
                roughTopic = roughTopic,
                contentMode = contentMode,
                language = language,
            ),
            schema = PromptSchemaBuilder.buildEnhanceIdeaSchema(),
            temperature = 0.7,
            maxOutputTokens = 2048,
            onStatusUpdate = onStatusUpdate,
        )
        val parsed = decodeStrict<EnhanceIdeaPayload>(rawResult.text)
        val enhanced = parsed.enhancedTopic.trim()
        if (enhanced.isEmpty()) {
            throw DomainError.ParseError("Gemini returned an empty enhanced idea.")
        }
        GeminiCallResult(
            data = enhanced,
            usage = rawResult.usage,
        )
    }

    suspend fun polishScene(
        apiKey: String,
        project: Project,
        targetScene: ScenePrompt,
        previousSceneSummary: String?,
        nextSceneSummary: String?,
        mode: EnhanceMode,
        tweak: String,
        onStatusUpdate: ((String) -> Unit)? = null,
    ): GeminiCallResult<ScenePrompt> = withContext(Dispatchers.IO) {
        val rawResult = executeStructuredCall(
            apiKey = apiKey,
            model = GeminiModel.GEMINI_4_HYDROGEN,
            thinkingDepth = ThinkingDepth.MEDIUM,
            systemPrompt = PromptDirectorEngine.buildSystemInstruction(),
            userPrompt = PromptDirectorEngine.buildScenePolishPrompt(
                project = project,
                targetScene = targetScene,
                previousSceneSummary = previousSceneSummary,
                nextSceneSummary = nextSceneSummary,
                mode = mode,
                tweak = tweak,
            ),
            schema = PromptSchemaBuilder.buildScenePromptSchema(),
            temperature = 0.6,
            maxOutputTokens = 8192,
            onStatusUpdate = onStatusUpdate,
        )
        GeminiCallResult(
            data = decodeStrict(rawResult.text),
            usage = rawResult.usage,
        )
    }

    suspend fun polishFullChain(
        apiKey: String,
        project: Project,
        thinkingDepth: ThinkingDepth,
        mode: EnhanceMode,
        tweak: String,
        onStatusUpdate: ((String) -> Unit)? = null,
    ): GeminiCallResult<PromptPack> = withContext(Dispatchers.IO) {
        val currentPackJson = json.encodeToString(project.promptPack)
        val rawResult = executeStructuredCall(
            apiKey = apiKey,
            model = GeminiModel.GEMINI_4_HYDROGEN,
            thinkingDepth = thinkingDepth,
            systemPrompt = PromptDirectorEngine.buildSystemInstruction(),
            userPrompt = PromptDirectorEngine.buildFullChainPolishPrompt(
                project = project,
                currentPackJson = currentPackJson,
                mode = mode,
                tweak = tweak,
            ),
            schema = PromptSchemaBuilder.buildPromptPackSchema(),
            temperature = 0.6,
            maxOutputTokens = DEFAULT_MAX_OUTPUT_TOKENS,
            onStatusUpdate = onStatusUpdate,
        )
        GeminiCallResult(
            data = decodeStrict(rawResult.text),
            usage = rawResult.usage,
        )
    }

    suspend fun refineDesignBible(
        apiKey: String,
        project: Project,
        instruction: String,
        onStatusUpdate: ((String) -> Unit)? = null,
    ): GeminiCallResult<DesignBible> = withContext(Dispatchers.IO) {
        val rawResult = executeStructuredCall(
            apiKey = apiKey,
            model = GeminiModel.REFINEMENT,
            thinkingDepth = null,
            systemPrompt = PromptSchemaBuilder.buildSystemInstruction(),
            userPrompt = PromptSchemaBuilder.buildRefineDesignBiblePrompt(project, instruction),
            schema = PromptSchemaBuilder.buildDesignBibleSchema(),
            temperature = 0.5,
            maxOutputTokens = 8192,
            onStatusUpdate = onStatusUpdate,
        )
        GeminiCallResult(
            data = decodeStrict(rawResult.text),
            usage = rawResult.usage,
        )
    }

    suspend fun refineScenePrompt(
        apiKey: String,
        project: Project,
        scene: ScenePrompt,
        instruction: String,
        onStatusUpdate: ((String) -> Unit)? = null,
    ): GeminiCallResult<ScenePrompt> = withContext(Dispatchers.IO) {
        val rawResult = executeStructuredCall(
            apiKey = apiKey,
            model = GeminiModel.REFINEMENT,
            thinkingDepth = null,
            systemPrompt = PromptSchemaBuilder.buildSystemInstruction(),
            userPrompt = PromptSchemaBuilder.buildRefineScenePrompt(project, scene, instruction),
            schema = PromptSchemaBuilder.buildScenePromptSchema(),
            temperature = 0.5,
            maxOutputTokens = 8192,
            onStatusUpdate = onStatusUpdate,
        )
        GeminiCallResult(
            data = decodeStrict(rawResult.text),
            usage = rawResult.usage,
        )
    }

    suspend fun refineFinalAssembly(
        apiKey: String,
        project: Project,
        mode: FinalAssemblyMode,
        instruction: String,
        onStatusUpdate: ((String) -> Unit)? = null,
    ): GeminiCallResult<FinalAssemblyPrompt> = withContext(Dispatchers.IO) {
        val rawResult = executeStructuredCall(
            apiKey = apiKey,
            model = GeminiModel.REFINEMENT,
            thinkingDepth = null,
            systemPrompt = PromptSchemaBuilder.buildSystemInstruction(),
            userPrompt = PromptSchemaBuilder.buildRefineFinalAssemblyPrompt(project, mode, instruction),
            schema = PromptSchemaBuilder.buildRefineFinalAssemblySchema(mode),
            temperature = 0.5,
            maxOutputTokens = 8192,
            onStatusUpdate = onStatusUpdate,
        )
        GeminiCallResult(
            data = decodeStrict(rawResult.text),
            usage = rawResult.usage,
        )
    }

    private suspend fun executeStructuredCall(
        apiKey: String,
        model: GeminiModel,
        thinkingDepth: ThinkingDepth?,
        systemPrompt: String,
        userPrompt: String,
        schema: JsonObject,
        temperature: Double,
        maxOutputTokens: Int? = DEFAULT_MAX_OUTPUT_TOKENS,
        onStatusUpdate: ((String) -> Unit)? = null,
    ): RawGenerateResult {
        val resolvedTemperature = if (model.omitSamplingOverrides) null else temperature
        val resolvedThinkingConfig = if (model.supportsThinkingLevel) {
            GeminiThinkingConfig(
                thinkingLevel = (thinkingDepth ?: ThinkingDepth.DEFAULT).apiValue,
            )
        } else {
            null
        }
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
                maxOutputTokens = maxOutputTokens,
                responseMimeType = "application/json",
                responseSchema = schema,
                thinkingConfig = resolvedThinkingConfig,
            ),
        )
        return executeGenerateContent(
            apiKey = apiKey,
            model = model,
            payload = payload,
            onStatusUpdate = onStatusUpdate,
        )
    }

    private suspend fun executeGenerateContent(
        apiKey: String,
        model: GeminiModel,
        payload: GeminiGenerateRequest,
        onStatusUpdate: ((String) -> Unit)? = null,
    ): RawGenerateResult {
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

        var retryAttempt = 0
        while (true) {
            val attempt = executeHttpCall(request)
            if (attempt.isSuccessful) {
                return parseGenerateResponse(attempt.rawBody)
            }

            if (shouldRetryHttpCode(attempt.code) && retryAttempt < MAX_RETRY_ATTEMPTS) {
                retryAttempt += 1
                val statusMessage = if (attempt.code == 503) {
                    "Gemini busy, retrying ($retryAttempt/$MAX_RETRY_ATTEMPTS)..."
                } else {
                    "Server error (${attempt.code}), retrying ($retryAttempt/$MAX_RETRY_ATTEMPTS)..."
                }
                onStatusUpdate?.invoke(statusMessage)
                delay(computeBackoffDelayMs(retryAttempt))
                continue
            }

            throw mapHttpError(
                code = attempt.code,
                rawBody = attempt.rawBody,
                model = model,
                retryAfterHeader = attempt.retryAfterHeader,
                retryAttempts = retryAttempt,
            )
        }
    }

    private fun executeHttpCall(request: Request): HttpAttemptResult {
        return try {
            httpClient.newCall(request).execute().use { httpResponse ->
                HttpAttemptResult(
                    code = httpResponse.code,
                    isSuccessful = httpResponse.isSuccessful,
                    rawBody = httpResponse.body?.string().orEmpty(),
                    retryAfterHeader = httpResponse.header("Retry-After"),
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: DomainError) {
            throw e
        } catch (e: Exception) {
            throw mapExecutionException(e)
        }
    }

    private fun parseGenerateResponse(rawBody: String): RawGenerateResult {
        val parsed = try {
            json.decodeFromString<GeminiGenerateResponse>(rawBody)
        } catch (_: SerializationException) {
            throw DomainError.ParseError()
        }

        val tokenUsage = parsed.usageMetadata?.toTokenUsage()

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
        return RawGenerateResult(
            text = stripCodeFence(text),
            usage = tokenUsage,
        )
    }

    private fun shouldRetryHttpCode(code: Int): Boolean =
        code == 503 || code == 500

    private fun computeBackoffDelayMs(retryAttempt: Int): Long {
        val shift = (retryAttempt - 1).coerceAtLeast(0)
        val baseDelayMs = BASE_RETRY_DELAY_MS shl shift
        val jitterMultiplier = Random.nextDouble(0.85, 1.25)
        return (baseDelayMs * jitterMultiplier).toLong().coerceAtLeast(500L)
    }

    private fun mapExecutionException(e: Exception): DomainError {
        return when (e) {
            is SocketTimeoutException -> DomainError.TimeoutError()
            is InterruptedIOException -> {
                if (e.message?.contains("timeout", ignoreCase = true) == true) {
                    DomainError.TimeoutError()
                } else {
                    DomainError.NetworkError(formatExceptionMessage(e))
                }
            }
            is UnknownHostException -> {
                val detail = shortExceptionDetail(e)
                val suffix = if (detail != null) {
                    " (${e.javaClass.simpleName}: $detail)"
                } else {
                    " (${e.javaClass.simpleName})"
                }
                DomainError.NetworkError(
                    "No internet connection or DNS lookup failed$suffix. Check your connection and try again."
                )
            }
            is IOException -> DomainError.NetworkError(formatExceptionMessage(e))
            else -> DomainError.ApiError(message = formatExceptionMessage(e))
        }
    }

    private fun formatExceptionMessage(e: Exception): String {
        val typeName = e.javaClass.simpleName.ifBlank { "Exception" }
        val detail = shortExceptionDetail(e)
        return if (detail != null) {
            "Request failed ($typeName: $detail)."
        } else {
            "Request failed ($typeName)."
        }
    }

    private fun shortExceptionDetail(e: Exception): String? =
        e.message
            ?.replace(Regex("\\s+"), " ")
            ?.trim()
            ?.take(140)
            ?.takeIf { it.isNotBlank() }

    private fun GeminiUsageMetadata.toTokenUsage(): TokenUsage {
        val input = (promptTokenCount ?: 0).coerceAtLeast(0)
        val output = (candidatesTokenCount ?: 0).coerceAtLeast(0)
        val thinking = (thoughtsTokenCount ?: 0).coerceAtLeast(0)
        val reportedTotal = (totalTokenCount ?: 0).coerceAtLeast(0)
        val resolvedTotal = if (reportedTotal > 0) reportedTotal else (input + output + thinking)
        return TokenUsage(
            inputTokens = input,
            outputTokens = output,
            thinkingTokens = thinking,
            totalTokens = resolvedTotal,
        )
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

    private fun mapHttpError(
        code: Int,
        rawBody: String,
        model: GeminiModel?,
        retryAfterHeader: String? = null,
        retryAttempts: Int = 0,
    ): DomainError {
        val errorBody = try {
            json.decodeFromString<GeminiErrorEnvelope>(rawBody).error
        } catch (_: SerializationException) {
            null
        }
        val serverMessage = errorBody?.message?.takeIf { it.isNotBlank() }
            ?: errorBody?.status?.takeIf { it.isNotBlank() }

        val shortDetail = (serverMessage ?: rawBody)
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(180)
            .takeIf { it.isNotBlank() }
        val httpSummary = if (shortDetail != null) "HTTP $code: $shortDetail" else "HTTP $code"
        val structuredDetails = extractStructuredErrorDetails(errorBody)
        val lower = "${serverMessage.orEmpty()} ${structuredDetails.quotaSignalsText} $rawBody".lowercase()

        val looksLikeFreeTierGate = lower.contains("free_tier") ||
            lower.contains("free tier") ||
            lower.contains("limit: 0") ||
            lower.contains("enable billing") ||
            lower.contains("billing account") ||
            lower.contains("paid tier") ||
            lower.contains("permission_denied") ||
            lower.contains("failed_precondition")

        return when {
            code == 401 ||
                lower.contains("api key not valid") ||
                lower.contains("api_key_invalid") -> {
                DomainError.InvalidApiKey(
                    "API key rejected ($httpSummary). Verify the key in Google AI Studio and try again."
                )
            }
            model != null && model.requiresPaidTier && (
                code == 403 ||
                    code == 404 ||
                    looksLikeFreeTierGate
                ) -> {
                DomainError.PaidTierRequired(
                    "${model.apiId} requires a Paid Tier API key ($httpSummary). " +
                        "Switch to ${GeminiModel.DEFAULT.apiId} or ${GeminiModel.REFINEMENT.apiId} in API Key Settings if you're on the free tier."
                )
            }
            code == 429 || lower.contains("resource_exhausted") || lower.contains("quota") -> {
                val reason = detectRateLimitReason(
                    structuredQuotaSignals = structuredDetails.quotaSignalsText.lowercase(),
                    lowerBody = lower,
                )
                val retrySeconds = parseRetryAfterSeconds(
                    retryAfterHeader = retryAfterHeader,
                    structuredRetryDelaySeconds = structuredDetails.retryDelaySeconds,
                    rawBody = rawBody,
                )
                val modelLabel = model?.apiId ?: "Gemini API"
                val friendlyMessage = buildRateLimitMessage(
                    reason = reason,
                    modelLabel = modelLabel,
                    retryAfterSeconds = retrySeconds,
                )
                DomainError.RateLimited(
                    message = friendlyMessage,
                    reason = reason,
                    retryAfterSeconds = retrySeconds,
                    modelId = model?.apiId,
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
            code == 503 -> {
                val modelLabel = model?.apiId ?: "Gemini"
                val retrySuffix = if (retryAttempts > 0) " after $retryAttempts retries" else ""
                DomainError.ServerBusy(
                    message = "$modelLabel is currently overloaded$retrySuffix ($httpSummary).",
                    httpCode = code,
                    modelId = model?.apiId,
                )
            }
            code in 500..599 -> {
                val retrySuffix = if (retryAttempts > 0) " after $retryAttempts retries" else ""
                DomainError.ApiError(
                    message = "Gemini server error$retrySuffix ($httpSummary). Please retry in a moment.",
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

    private data class StructuredErrorDetails(
        val retryDelaySeconds: Int? = null,
        val quotaSignalsText: String = "",
    )

    private fun extractStructuredErrorDetails(errorBody: GeminiErrorBody?): StructuredErrorDetails {
        val details = errorBody?.details.orEmpty()
        if (details.isEmpty()) return StructuredErrorDetails()

        var retryDelaySeconds: Int? = null
        val quotaSignals = mutableListOf<String>()

        for (detail in details) {
            val type = detail["@type"]?.jsonPrimitive?.contentOrNull.orEmpty()
            if (type.endsWith("RetryInfo") || detail.containsKey("retryDelay")) {
                val delayStr = detail["retryDelay"]?.jsonPrimitive?.contentOrNull
                val parsed = parseProtobufDurationSeconds(delayStr)
                if (parsed != null && parsed > 0) {
                    retryDelaySeconds = parsed
                }
            }
            if (type.endsWith("QuotaFailure") || detail.containsKey("violations")) {
                val violations = runCatching { detail["violations"]?.jsonArray }.getOrNull().orEmpty()
                for (violationElement in violations) {
                    val violation = runCatching { violationElement.jsonObject }.getOrNull() ?: continue
                    violation["quotaMetric"]?.jsonPrimitive?.contentOrNull?.let(quotaSignals::add)
                    violation["quotaId"]?.jsonPrimitive?.contentOrNull?.let(quotaSignals::add)
                    violation["description"]?.jsonPrimitive?.contentOrNull?.let(quotaSignals::add)
                    violation["subject"]?.jsonPrimitive?.contentOrNull?.let(quotaSignals::add)
                }
            }
        }

        return StructuredErrorDetails(
            retryDelaySeconds = retryDelaySeconds,
            quotaSignalsText = quotaSignals.joinToString(separator = " "),
        )
    }

    private fun parseProtobufDurationSeconds(raw: String?): Int? {
        val trimmed = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val secondsOnly = trimmed.removeSuffix("s").removeSuffix("S").toDoubleOrNull()
        if (secondsOnly != null && secondsOnly > 0.0) {
            return ceil(secondsOnly).toInt()
        }
        val minSecMatch = PROTOBUF_MIN_SEC_REGEX.find(trimmed)
        if (minSecMatch != null) {
            val mins = minSecMatch.groupValues[1].toIntOrNull() ?: 0
            val secs = minSecMatch.groupValues[2].toDoubleOrNull() ?: 0.0
            val total = mins * 60 + ceil(secs).toInt()
            return total.takeIf { it > 0 }
        }
        return null
    }

    private fun detectRateLimitReason(
        structuredQuotaSignals: String,
        lowerBody: String,
    ): RateLimitReason {
        val primary = structuredQuotaSignals.ifBlank { lowerBody }
        val combined = "$structuredQuotaSignals $lowerBody"
        return when {
            combined.contains("spend") ||
                combined.contains("budget") ||
                combined.contains("cost limit") ||
                combined.contains("billing limit") ||
                combined.contains("credit") -> RateLimitReason.SPEND_LIMIT

            primary.contains("per day") ||
                primary.contains("per_day") ||
                primary.contains("perday") ||
                primary.contains("daily") ||
                primary.contains("rpd") ||
                combined.contains("perday") ||
                combined.contains("per_day") ||
                combined.contains("per day") ||
                combined.contains("daily") ||
                combined.contains("rpd") -> RateLimitReason.PER_DAY

            primary.contains("per minute") ||
                primary.contains("per_minute") ||
                primary.contains("perminute") ||
                primary.contains("rpm") ||
                primary.contains("tpm") ||
                combined.contains("per minute") ||
                combined.contains("per_minute") ||
                combined.contains("perminute") ||
                combined.contains("rpm") ||
                combined.contains("tpm") ||
                combined.contains("rate limit") ||
                combined.contains("too many requests") -> RateLimitReason.PER_MINUTE

            else -> RateLimitReason.UNKNOWN
        }
    }

    private fun parseRetryAfterSeconds(
        retryAfterHeader: String?,
        structuredRetryDelaySeconds: Int?,
        rawBody: String,
    ): Int? {
        val header = retryAfterHeader?.trim()?.takeIf { it.isNotEmpty() }
        if (header != null) {
            header.toLongOrNull()?.let { seconds ->
                if (seconds > 0L) return seconds.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            }
            try {
                val retryAt = ZonedDateTime.parse(header, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant()
                val diffSec = Duration.between(Instant.now(), retryAt).seconds
                if (diffSec > 0L) return diffSec.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            } catch (_: DateTimeParseException) {
                // Fall through to structured RetryInfo / body inspection
            }
        }

        if (structuredRetryDelaySeconds != null && structuredRetryDelaySeconds > 0) {
            return structuredRetryDelaySeconds
        }

        val retryDelayMatch = RETRY_DELAY_JSON_REGEX.find(rawBody)
            ?: RETRY_IN_TEXT_REGEX.find(rawBody)
        val parsedSeconds = retryDelayMatch?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        return parsedSeconds
            ?.let { ceil(it).toInt() }
            ?.takeIf { it > 0 }
    }

    private fun buildRateLimitMessage(
        reason: RateLimitReason,
        modelLabel: String,
        retryAfterSeconds: Int?,
    ): String = when (reason) {
        RateLimitReason.PER_MINUTE -> {
            if (retryAfterSeconds != null) {
                "Per-minute rate limit reached for $modelLabel. Wait for the retry timer or switch to ${GeminiModel.REFINEMENT.apiId}."
            } else {
                "Per-minute rate limit reached for $modelLabel. Wait a moment before retrying or switch to ${GeminiModel.REFINEMENT.apiId}."
            }
        }
        RateLimitReason.PER_DAY -> {
            "Daily request or token quota reached for $modelLabel. Daily quota resets at 00:00 America/Los_Angeles (PT)."
        }
        RateLimitReason.SPEND_LIMIT -> {
            "Spend or budget limit reached for $modelLabel. Review your spend cap in Google AI Studio."
        }
        RateLimitReason.UNKNOWN -> {
            "Gemini API quota or rate limit reached for $modelLabel. Wait a moment or switch to ${GeminiModel.REFINEMENT.apiId}."
        }
    }

    private companion object {
        const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
        const val MAX_RETRY_ATTEMPTS = 3
        const val BASE_RETRY_DELAY_MS = 2_000L
        const val DEFAULT_MAX_OUTPUT_TOKENS = 16384
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
        val RETRY_DELAY_JSON_REGEX = Regex(""""retryDelay"\s*:\s*"(\d+(?:\.\d+)?)s"""", RegexOption.IGNORE_CASE)
        val RETRY_IN_TEXT_REGEX = Regex("""retry\s+(?:in|after)\s+(\d+(?:\.\d+)?)\s*s""", RegexOption.IGNORE_CASE)
        val PROTOBUF_MIN_SEC_REGEX = Regex("""^(\d+)m(?:(\d+(?:\.\d+)?)s)?$""", RegexOption.IGNORE_CASE)
    }
}
