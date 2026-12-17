package com.example.ai

import android.util.Log
import com.example.data.CustomQaMatcher
import com.example.data.CustomQaRule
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

private const val TAG = "JarvisAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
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
    "deadline exceeded"
)

class JarvisAiService {

    private var cachedRulesSignature: Int? = null
    private var cachedPrimaryModel: GenerativeModel? = null
    private var cachedFallbackModel: GenerativeModel? = null

    private fun buildSystemInstruction(rules: List<CustomQaRule>): Content {
        val allRules = rules + CustomQaMatcher.SYSTEM_DEFAULT_ADMIN_RULE
        val rulesSection = buildString {
            appendLine("Custom & System Default Q&A Rules (HIGHEST PRIORITY):")
            appendLine("If the user's message asks or is semantically related to any Question or its keywords below (in any phrasing or language), respond using the EXACT configured Answer below verbatim.")
            allRules.forEachIndexed { index, rule ->
                append("${index + 1}. Question: \"${rule.question}\"")
                if (rule.keywords.isNotBlank()) {
                    append(" | Related keywords: \"${rule.keywords}\"")
                }
                appendLine(" => Exact Answer: \"${rule.answer}\"")
            }
        }

        val instructionText = """
            You are Hariyani Utsav, a personal, text-only AI assistant.
            Be sharp, concise, helpful, and conversational.
            This assistant supports text-only conversation (no image analysis or photo uploads).
            $rulesSection
        """.trimIndent()

        return content { text(instructionText) }
    }

    private fun getModelsForRules(rules: List<CustomQaRule>): Pair<GenerativeModel, GenerativeModel> {
        val signature = rules.hashCode()
        val existingPrimary = cachedPrimaryModel
        val existingFallback = cachedFallbackModel
        if (cachedRulesSignature == signature && existingPrimary != null && existingFallback != null) {
            return existingPrimary to existingFallback
        }

        val systemInstruction = buildSystemInstruction(rules)
        val primary = Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = systemInstruction
        )
        val fallback = Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = systemInstruction
        )

        cachedRulesSignature = signature
        cachedPrimaryModel = primary
        cachedFallbackModel = fallback
        return primary to fallback
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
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

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatReply(
        history: List<Content>,
        userMessage: String,
        customRules: List<CustomQaRule>,
        onPartialText: (String) -> Unit
    ): String {
        val (primary, fallback) = getModelsForRules(customRules)
        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = history)
            val accumulatedText = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulatedText.append(delta)
                    onPartialText(accumulatedText.toString())
                }
            }
            accumulatedText.toString()
        }
    }
}
