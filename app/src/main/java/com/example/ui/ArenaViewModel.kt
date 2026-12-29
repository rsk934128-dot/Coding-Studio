package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ARENA_TOPICS
import com.example.data.AppLanguage
import com.example.data.ArenaAiService
import com.example.data.ArenaMode
import com.example.data.ChallengeEvaluation
import com.example.data.CodingChallenge
import com.example.data.QuizDifficulty
import com.example.data.QuizQuestion
import com.example.data.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "ArenaViewModel"

class ArenaViewModel(
    private val aiService: ArenaAiService = ArenaAiService()
) : ViewModel() {

    private val _arenaMode = MutableStateFlow(ArenaMode.QUIZ)
    val arenaMode: StateFlow<ArenaMode> = _arenaMode.asStateFlow()

    private val _selectedTopic = MutableStateFlow(ARENA_TOPICS.first())
    val selectedTopic: StateFlow<String> = _selectedTopic.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow(QuizDifficulty.BEGINNER)
    val selectedDifficulty: StateFlow<QuizDifficulty> = _selectedDifficulty.asStateFlow()

    // Quiz state
    private val _quizState = MutableStateFlow<UiState<List<QuizQuestion>>?>(null)
    val quizState: StateFlow<UiState<List<QuizQuestion>>?> = _quizState.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val selectedAnswers: StateFlow<Map<Int, Int>> = _selectedAnswers.asStateFlow()

    private val _quizFinished = MutableStateFlow(false)
    val quizFinished: StateFlow<Boolean> = _quizFinished.asStateFlow()

    // Coding challenge state
    private val _challengeState = MutableStateFlow<UiState<CodingChallenge>?>(null)
    val challengeState: StateFlow<UiState<CodingChallenge>?> = _challengeState.asStateFlow()

    private val _userSolutionCode = MutableStateFlow("")
    val userSolutionCode: StateFlow<String> = _userSolutionCode.asStateFlow()

    private val _evaluationState = MutableStateFlow<UiState<ChallengeEvaluation>?>(null)
    val evaluationState: StateFlow<UiState<ChallengeEvaluation>?> = _evaluationState.asStateFlow()

    fun setArenaMode(mode: ArenaMode) {
        _arenaMode.value = mode
    }

    fun setTopic(topic: String) {
        _selectedTopic.value = topic
    }

    fun setDifficulty(difficulty: QuizDifficulty) {
        _selectedDifficulty.value = difficulty
    }

    fun updateUserCode(code: String) {
        _userSolutionCode.value = code
    }

    fun generateQuiz(language: AppLanguage) {
        viewModelScope.launch {
            _quizState.value = UiState.Loading
            _currentQuestionIndex.value = 0
            _selectedAnswers.value = emptyMap()
            _quizFinished.value = false
            try {
                val questions = aiService.generateQuiz(
                    topic = _selectedTopic.value,
                    difficulty = _selectedDifficulty.value,
                    language = language
                )
                if (questions.isEmpty()) {
                    _quizState.value = UiState.Error(
                        if (language == AppLanguage.BN) "কুইজ তৈরি করা যায়নি। আবার চেষ্টা করুন।"
                        else "Could not generate quiz questions. Please try again."
                    )
                } else {
                    _quizState.value = UiState.Success(questions)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz generation timed out", e)
                _quizState.value = UiState.Error(
                    if (language == AppLanguage.BN) "সময়সীমা অতিক্রম করেছে। আবার চেষ্টা করুন।"
                    else "Quiz generation timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                _quizState.value = UiState.Error(
                    e.localizedMessage ?: "Failed to generate quiz."
                )
            }
        }
    }

    fun selectAnswer(questionIndex: Int, optionIndex: Int) {
        if (_selectedAnswers.value.containsKey(questionIndex)) return
        _selectedAnswers.value = _selectedAnswers.value + (questionIndex to optionIndex)
    }

    fun nextQuestion() {
        val questions = (_quizState.value as? UiState.Success)?.data.orEmpty()
        if (_currentQuestionIndex.value < questions.lastIndex) {
            _currentQuestionIndex.value++
        } else {
            _quizFinished.value = true
        }
    }

    fun restartCurrentQuiz() {
        _currentQuestionIndex.value = 0
        _selectedAnswers.value = emptyMap()
        _quizFinished.value = false
    }

    fun generateChallenge(language: AppLanguage) {
        viewModelScope.launch {
            _challengeState.value = UiState.Loading
            _evaluationState.value = null
            try {
                val challenge = aiService.generateCodingChallenge(
                    topic = _selectedTopic.value,
                    difficulty = _selectedDifficulty.value,
                    language = language
                )
                _challengeState.value = UiState.Success(challenge)
                _userSolutionCode.value = challenge.starterCode
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Challenge generation timed out", e)
                _challengeState.value = UiState.Error(
                    if (language == AppLanguage.BN) "চ্যালেঞ্জ লোড করতে সময় বেশি লেগেছে। আবার চেষ্টা করুন।"
                    else "Challenge generation timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Challenge generation failed", e)
                _challengeState.value = UiState.Error(
                    e.localizedMessage ?: "Failed to generate challenge."
                )
            }
        }
    }

    fun evaluateSolution(language: AppLanguage) {
        val challenge = (_challengeState.value as? UiState.Success)?.data ?: return
        val code = _userSolutionCode.value.trim()
        if (code.isEmpty()) return

        viewModelScope.launch {
            _evaluationState.value = UiState.Loading
            try {
                val evaluation = aiService.evaluateChallengeSolution(
                    challenge = challenge,
                    userCode = code,
                    language = language
                )
                _evaluationState.value = UiState.Success(evaluation)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Challenge evaluation timed out", e)
                _evaluationState.value = UiState.Error(
                    if (language == AppLanguage.BN) "রিভিউ করতে সময় বেশি লেগেছে। আবার চেষ্টা করুন।"
                    else "Evaluation timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Challenge evaluation failed", e)
                _evaluationState.value = UiState.Error(
                    e.localizedMessage ?: "Failed to evaluate solution."
                )
            }
        }
    }
}
