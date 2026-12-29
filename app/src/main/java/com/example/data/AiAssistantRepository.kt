package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "AiAssistantRepo"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiReplyResult(
    val text: String,
    val modelName: String,
    val blockedReason: String? = null
)

class AiAssistantRepository {
    private val modelCache = mutableMapOf<Triple<String, AiMode, AppLanguage>, GenerativeModel>()

    private fun buildSystemInstruction(mode: AiMode, preferredLanguage: AppLanguage): Content {
        val langRule = if (preferredLanguage == AppLanguage.BN) {
            "Respond naturally in clear Bengali by default (unless the user writes purely in English)."
        } else {
            "Respond naturally in clear English by default (unless the user writes in Bengali)."
        }
        return content {
            text(
                """
                You are the smart AI assistant inside "AI Assistant & Coding Studio".
                Platform founder & chief software architect: Sheikh Farid (শেখ ফরিদ), Sirajganj, Bangladesh — a self-taught Software Architect & Full-Stack Developer.
                $langRule
                ${mode.instructionSuffix}
                Always wrap code examples in fenced markdown code blocks with the language tag (for example ```kotlin, ```python, ```html, ```css, ```javascript, ```typescript, ```bash, ```json).
                Keep responses structured, practical, and concise.
                """.trimIndent()
            )
        }
    }

    private fun getOrCreateModel(
        modelName: String,
        level: ThinkingLevel,
        mode: AiMode,
        language: AppLanguage
    ): GenerativeModel {
        val key = Triple(modelName, mode, language)
        return modelCache.getOrPut(key) {
            Firebase.ai.generativeModel(
                modelName = modelName,
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = level
                    }
                },
                systemInstruction = buildSystemInstruction(mode, language)
            )
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private fun sanitizeHistory(historyMessages: List<ChatMessage>): List<Content> {
        val normalized = mutableListOf<Pair<String, StringBuilder>>()
        for (msg in historyMessages.filter { it.text.isNotBlank() }.takeLast(20)) {
            val role = if (msg.role == "model") "model" else "user"
            val text = msg.text.trim()
            if (text.isEmpty()) continue
            if (normalized.isEmpty()) {
                // Gemini chat history must start with a "user" turn.
                if (role == "model") continue
                normalized.add(role to StringBuilder(text))
            } else if (normalized.last().first == role) {
                // Merge consecutive same-role turns (e.g., after a failed or stopped generation).
                normalized.last().second.append("\n\n").append(text)
            } else {
                normalized.add(role to StringBuilder(text))
            }
        }
        // History must end with a "model" turn before sending a new "user" prompt.
        while (normalized.isNotEmpty() && normalized.last().first == "user") {
            normalized.removeAt(normalized.lastIndex)
        }
        return normalized.map { (role, textBuilder) ->
            content(role = role) {
                text(textBuilder.toString())
            }
        }
    }

    private suspend fun <T> runWithFallback(
        mode: AiMode,
        language: AppLanguage,
        block: suspend (GenerativeModel, String) -> T
    ): T {
        val primary = getOrCreateModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, mode, language)
        val fallback = getOrCreateModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, mode, language)
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) {
                block(primary, PRIMARY_MODEL_NAME)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                Log.e(TAG, "Primary model ($PRIMARY_MODEL_NAME) failed with non-transient error: ${e.javaClass.simpleName}: ${e.message}", e)
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL_NAME", e)
        }
        return try {
            withTimeout(FALLBACK_TIMEOUT_MS) {
                block(fallback, FALLBACK_MODEL_NAME)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Fallback model ($FALLBACK_MODEL_NAME) failed: ${e.javaClass.simpleName}: ${e.message}", e)
            throw e
        }
    }

    suspend fun streamReply(
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        mode: AiMode = AiMode.TUTOR,
        preferredLanguage: AppLanguage = AppLanguage.BN,
        attachedImage: Bitmap? = null,
        onPartialText: (String, String) -> Unit
    ): AiReplyResult {
        val history = sanitizeHistory(historyMessages)

        val promptContent = content("user") {
            if (attachedImage != null) {
                image(attachedImage)
            }
            text(userPrompt)
        }

        return runWithFallback(mode, preferredLanguage) { model, modelName ->
            val stream = if (history.isEmpty()) {
                model.generateContentStream(promptContent)
            } else {
                model.startChat(history = history).sendMessageStream(promptContent)
            }
            val buffer = StringBuilder()
            var lastReason: String? = null
            stream.collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString(), modelName)
                }
                val promptBlock = chunk.promptFeedback?.blockReason?.name
                if (!promptBlock.isNullOrBlank()) {
                    lastReason = "Prompt blocked ($promptBlock)"
                } else {
                    val finishReason = chunk.candidates.firstOrNull()?.finishReason?.name
                    if (!finishReason.isNullOrBlank() && finishReason != "STOP") {
                        lastReason = "Stopped ($finishReason)"
                    }
                }
            }
            AiReplyResult(
                text = buffer.toString(),
                modelName = modelName,
                blockedReason = if (buffer.isEmpty()) lastReason else null
            )
        }
    }
}
