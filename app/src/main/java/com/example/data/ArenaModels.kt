package com.example.data

enum class ArenaMode(val labelBn: String, val labelEn: String) {
    QUIZ("কুইজ", "Quiz"),
    CHALLENGE("চ্যালেঞ্জ", "Challenge")
}

enum class QuizDifficulty(val labelBn: String, val labelEn: String, val promptValue: String) {
    BEGINNER("সহজ", "Beginner", "Beginner"),
    INTERMEDIATE("মাঝারি", "Intermediate", "Intermediate"),
    ADVANCED("কঠিন", "Advanced", "Advanced")
}

val ARENA_TOPICS = listOf(
    "Kotlin",
    "Python",
    "JavaScript",
    "HTML & CSS",
    "SQL",
    "React",
    "Algorithms",
    "System Design"
)

data class QuizQuestion(
    val question: String,
    val codeSnippet: String = "",
    val codeLanguage: String = "",
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class CodingChallenge(
    val title: String,
    val language: String,
    val difficulty: String,
    val description: String,
    val examples: List<String>,
    val hints: List<String>,
    val starterCode: String
)

data class ChallengeEvaluation(
    val passed: Boolean,
    val score: Int,
    val feedback: String,
    val improvedCode: String
)

data class PlaygroundTemplate(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val html: String,
    val css: String,
    val js: String
)
