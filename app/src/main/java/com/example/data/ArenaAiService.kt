package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ArenaAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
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

class ArenaAiService {

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "Clear multiple choice coding question"),
                        "codeSnippet" to Schema.string(description = "Optional short code snippet for the question, or empty string if not needed"),
                        "codeLanguage" to Schema.string(description = "Language tag like kotlin, python, javascript, html, sql, or empty string"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 short answer choices"
                        ),
                        "correctIndex" to Schema.integer(description = "Zero-based index (0 to 3) of the single correct option"),
                        "explanation" to Schema.string(description = "Concise explanation of why the correct option is right")
                    ),
                    optionalProperties = listOf("codeSnippet", "codeLanguage")
                ),
                description = "Exactly 5 distinct coding quiz questions"
            )
        )
    )

    private val challengeSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short catchy challenge title"),
            "language" to Schema.string(description = "Primary programming language"),
            "difficulty" to Schema.string(description = "Beginner, Intermediate, or Advanced"),
            "description" to Schema.string(description = "Clear problem statement with input/output requirements"),
            "examples" to Schema.array(
                items = Schema.string(),
                description = "2 concise input/output examples"
            ),
            "hints" to Schema.array(
                items = Schema.string(),
                description = "2 helpful progressive hints without spoiling the full solution"
            ),
            "starterCode" to Schema.string(description = "Clean starter code skeleton with TODO comment")
        )
    )

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "passed" to Schema.boolean(description = "True if the user code correctly solves the challenge"),
            "score" to Schema.integer(description = "Score from 0 to 100 based on correctness, edge cases, and clarity"),
            "feedback" to Schema.string(description = "Actionable review explaining strengths, bugs, or edge cases"),
            "improvedCode" to Schema.string(description = "Clean reference or improved solution code")
        )
    )

    private fun structuredConfig(schema: Schema, maxTokens: Int, level: ThinkingLevel) =
        generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }

    private val primaryQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = structuredConfig(quizSchema, 8192, ThinkingLevel.LOW)
        )
    }

    private val fallbackQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = structuredConfig(quizSchema, 8192, ThinkingLevel.MINIMAL)
        )
    }

    private val primaryChallengeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = structuredConfig(challengeSchema, 4096, ThinkingLevel.LOW)
        )
    }

    private val fallbackChallengeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = structuredConfig(challengeSchema, 4096, ThinkingLevel.MINIMAL)
        )
    }

    private val primaryEvalModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = structuredConfig(evaluationSchema, 4096, ThinkingLevel.LOW)
        )
    }

    private val fallbackEvalModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = structuredConfig(evaluationSchema, 4096, ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun streamJsonWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String
    ): String {
        suspend fun runAttempt(model: GenerativeModel, timeoutMs: Long): String =
            withTimeout(timeoutMs) {
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

        try {
            return runAttempt(primary, PRIMARY_TIMEOUT_MS)
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary structured model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary structured model transient failure; falling back", e)
        }
        return runAttempt(fallback, FALLBACK_TIMEOUT_MS)
    }

    suspend fun generateQuiz(
        topic: String,
        difficulty: QuizDifficulty,
        language: AppLanguage
    ): List<QuizQuestion> {
        val langInstruction = if (language == AppLanguage.BN) {
            "Write the questions, options, and explanations in clear, natural Bengali (keep programming keywords and code snippets in English)."
        } else {
            "Write the questions, options, and explanations in clear English."
        }
        val prompt = """
            Generate exactly 5 practical, unambiguous multiple-choice coding quiz questions.
            Topic: $topic
            Difficulty: ${difficulty.promptValue}
            $langInstruction
            Include a short codeSnippet when helpful. Each question must have exactly 4 distinct options and a valid correctIndex from 0 to 3.
        """.trimIndent()

        val rawJson = streamJsonWithFallback(primaryQuizModel, fallbackQuizModel, prompt)
        if (rawJson.isBlank()) error("Model returned an empty quiz response.")

        val root = JSONObject(rawJson)
        val array = root.getJSONArray("questions")
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val optsJson = obj.getJSONArray("options")
                val options = (0 until optsJson.length()).map { optsJson.getString(it) }
                if (options.size >= 2) {
                    val safeIndex = obj.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)
                    add(
                        QuizQuestion(
                            question = obj.getString("question"),
                            codeSnippet = obj.optString("codeSnippet", ""),
                            codeLanguage = obj.optString("codeLanguage", topic.lowercase()),
                            options = options,
                            correctIndex = safeIndex,
                            explanation = obj.optString("explanation", "")
                        )
                    )
                }
            }
        }
    }

    suspend fun generateCodingChallenge(
        topic: String,
        difficulty: QuizDifficulty,
        language: AppLanguage
    ): CodingChallenge {
        val langInstruction = if (language == AppLanguage.BN) {
            "Write title, description, examples, and hints in clear Bengali (keep code and technical names in English)."
        } else {
            "Write title, description, examples, and hints in clear English."
        }
        val prompt = """
            Create 1 hands-on, realistic coding challenge suitable for solving on a mobile code editor (concise 10-30 line solution).
            Topic: $topic
            Difficulty: ${difficulty.promptValue}
            $langInstruction
            Provide clean starterCode with a short TODO comment.
        """.trimIndent()

        val rawJson = streamJsonWithFallback(primaryChallengeModel, fallbackChallengeModel, prompt)
        if (rawJson.isBlank()) error("Model returned an empty challenge response.")

        val root = JSONObject(rawJson)
        val exArr = root.getJSONArray("examples")
        val hintArr = root.getJSONArray("hints")
        return CodingChallenge(
            title = root.getString("title"),
            language = root.optString("language", topic.lowercase()),
            difficulty = root.optString("difficulty", difficulty.promptValue),
            description = root.getString("description"),
            examples = (0 until exArr.length()).map { exArr.getString(it) },
            hints = (0 until hintArr.length()).map { hintArr.getString(it) },
            starterCode = root.getString("starterCode")
        )
    }

    suspend fun evaluateChallengeSolution(
        challenge: CodingChallenge,
        userCode: String,
        language: AppLanguage
    ): ChallengeEvaluation {
        val langInstruction = if (language == AppLanguage.BN) {
            "Write feedback in encouraging, clear Bengali (keep code symbols in English)."
        } else {
            "Write feedback in encouraging, clear English."
        }
        val prompt = """
            Evaluate the user's solution for this coding challenge.
            Challenge Title: ${challenge.title}
            Language: ${challenge.language}
            Problem: ${challenge.description}
            Examples: ${challenge.examples.joinToString(" | ")}
            User Solution:
            ```${challenge.language}
            $userCode
            ```
            $langInstruction
            Grade strictly on logic correctness and edge cases (0-100). Provide clean improvedCode.
        """.trimIndent()

        val rawJson = streamJsonWithFallback(primaryEvalModel, fallbackEvalModel, prompt)
        if (rawJson.isBlank()) error("Model returned an empty evaluation response.")

        val root = JSONObject(rawJson)
        return ChallengeEvaluation(
            passed = root.optBoolean("passed", false),
            score = root.optInt("score", 0).coerceIn(0, 100),
            feedback = root.getString("feedback"),
            improvedCode = root.optString("improvedCode", userCode)
        )
    }
}
