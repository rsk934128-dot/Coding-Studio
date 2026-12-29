package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ThemeMode(val labelBn: String, val labelEn: String) {
    DARK("ডার্ক", "Dark"),
    LIGHT("লাইট", "Light"),
    SYSTEM("সিস্টেম", "System")
}

enum class AppLanguage(val label: String) {
    BN("বাংলা"),
    EN("English")
}

enum class AiMode(
    val labelBn: String,
    val labelEn: String,
    val instructionSuffix: String
) {
    TUTOR(
        labelBn = "টিউটর",
        labelEn = "Tutor",
        instructionSuffix = "Act as a patient, encouraging programming tutor. Break concepts into clear numbered steps, explain why the code works, and give concise practical examples."
    ),
    ARCHITECT(
        labelBn = "আর্কিটেক্ট",
        labelEn = "Architect",
        instructionSuffix = "Act as a senior full-stack software architect. Focus on clean modular architecture, security, scalability, trade-offs, and production-ready patterns."
    ),
    DEBUGGER(
        labelBn = "ডিবাগার",
        labelEn = "Debugger",
        instructionSuffix = "Act as an expert debugger. Identify root causes quickly, show the exact bug and fixed code cleanly, and list brief edge cases to verify."
    )
}

data class PlaygroundDraft(
    val html: String,
    val css: String,
    val js: String
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class ChatSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val lastMessagePreview: String = "",
    val messageCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sessionId: String = "",
    val role: String = "user",
    val text: String = "",
    val hasImage: Boolean = false,
    val modelName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CodeSnippet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val language: String = "kotlin",
    val code: String = "",
    val description: String = "",
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GuideProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val stepKey: String = "",
    val completed: Boolean = false,
    val notes: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class GuideStep(
    val stepKey: String,
    val stepNumberBn: String,
    val stepNumberEn: String,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val summaryBn: String,
    val summaryEn: String,
    val highlightsBn: List<String>,
    val highlightsEn: List<String>,
    val codeLanguage: String,
    val codeSample: String,
    val aiPromptSuggestionBn: String,
    val aiPromptSuggestionEn: String
)

data class QuickPrompt(
    val labelBn: String,
    val labelEn: String,
    val promptBn: String,
    val promptEn: String
)

val DEFAULT_QUICK_PROMPTS = listOf(
    QuickPrompt(
        labelBn = "FastAPI চ্যাট ব্যাকএন্ড",
        labelEn = "FastAPI Chat Backend",
        promptBn = "Python FastAPI ও Gemini দিয়ে একটি স্কেলেবল /chat API এন্ডপয়েন্টের পূর্ণাঙ্গ উদাহরণ ও CORS সেটআপ দেখাও।",
        promptEn = "Show a scalable Python FastAPI /chat API endpoint example with Gemini and CORS setup."
    ),
    QuickPrompt(
        labelBn = "React Markdown UI",
        labelEn = "React Markdown UI",
        promptBn = "React ও Tailwind CSS দিয়ে একটি আধুনিক AI চ্যাট ইন্টারফেস তৈরি করে দাও যেখানে কোড ব্লক ও Copy বাটন থাকবে।",
        promptEn = "Build a modern AI chat UI in React and Tailwind CSS with syntax-styled code blocks and a Copy button."
    ),
    QuickPrompt(
        labelBn = "Kotlin Compose কার্ড",
        labelEn = "Kotlin Compose Card",
        promptBn = "Jetpack Compose Material 3 ব্যবহার করে একটি ডার্ক কোড প্রিভিউ কার্ড কম্পোজেবল লিখে দাও।",
        promptEn = "Write a Jetpack Compose Material 3 dark code preview card composable."
    ),
    QuickPrompt(
        labelBn = "PWA অফলাইন সাপোর্ট",
        labelEn = "PWA Offline Support",
        promptBn = "একটি ওয়েব অ্যাপে PWA (manifest.json ও Service Worker) যুক্ত করে অফলাইন-ফার্স্ট অভিজ্ঞতা তৈরির ধাপগুলো দেখাও।",
        promptEn = "Explain step-by-step how to add PWA (manifest.json and Service Worker) offline-first support to a web app."
    ),
    QuickPrompt(
        labelBn = "Docker কোড স্যান্ডবক্স",
        labelEn = "Docker Code Sandbox",
        promptBn = "নিরাপদ কোড এক্সিকিউশনের জন্য Docker কন্টেইনার আইসোলেশন ও রিসোর্স লিমিট কীভাবে কনফিগার করব?",
        promptEn = "How do I configure Docker container isolation and resource limits for a safe code execution sandbox?"
    )
)

val SNIPPET_LANGUAGES = listOf(
    "all" to "সব",
    "kotlin" to "Kotlin",
    "python" to "Python",
    "javascript" to "JS",
    "typescript" to "TS",
    "html" to "HTML",
    "css" to "CSS",
    "sql" to "SQL",
    "bash" to "Bash",
    "json" to "JSON"
)
