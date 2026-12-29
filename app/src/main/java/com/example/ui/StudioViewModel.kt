package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiAssistantRepository
import com.example.data.AiMode
import com.example.data.AppLanguage
import com.example.data.ChatMessage
import com.example.data.ChatSession
import com.example.data.CodeSnippet
import com.example.data.GuideProgress
import com.example.data.PlaygroundDraft
import com.example.data.StudioRepository
import com.example.data.UiState
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.firestore.FirebaseFirestoreException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "StudioViewModel"
private const val STOP_TIMEOUT_MS = 5000L

@OptIn(ExperimentalCoroutinesApi::class)
class StudioViewModel(
    private val repository: StudioRepository,
    private val aiRepository: AiAssistantRepository,
    private val currentUserId: String
) : ViewModel() {

    private var activeGenerationJob: Job? = null

    private val _activeSessionId = MutableStateFlow<String?>(null)
    val activeSessionId: StateFlow<String?> = _activeSessionId.asStateFlow()

    private val _aiMode = MutableStateFlow(AiMode.TUTOR)
    val aiMode: StateFlow<AiMode> = _aiMode.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _streamingText = MutableStateFlow("")
    val streamingText: StateFlow<String> = _streamingText.asStateFlow()

    private val _streamingModel = MutableStateFlow<String?>(null)
    val streamingModel: StateFlow<String?> = _streamingModel.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _pendingChatDraft = MutableStateFlow<String?>(null)
    val pendingChatDraft: StateFlow<String?> = _pendingChatDraft.asStateFlow()

    private val _pendingPlaygroundDraft = MutableStateFlow<PlaygroundDraft?>(null)
    val pendingPlaygroundDraft: StateFlow<PlaygroundDraft?> = _pendingPlaygroundDraft.asStateFlow()

    private val _unsavedMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val unsavedMessages: StateFlow<List<ChatMessage>> = _unsavedMessages.asStateFlow()

    private data class FailedPromptAttempt(
        val sessionId: String?,
        val prompt: String,
        val attachedImage: Bitmap?,
        val history: List<ChatMessage>,
        val userAlreadySaved: Boolean
    )

    private var lastFailedAttempt: FailedPromptAttempt? = null

    private fun formatAiError(error: Throwable, language: AppLanguage): String {
        val raw = error.localizedMessage ?: error.message.orEmpty()
        val lower = raw.lowercase()
        val isBn = language == AppLanguage.BN
        val detail = if (raw.isNotBlank()) "\n(${raw.take(220)})" else ""

        return when {
            "app check" in lower || "403" in lower || "401" in lower || "attestation" in lower || "unauthenticated" in lower ->
                if (isBn) "App Check বা অনুমতি যাচাই ব্যর্থ হয়েছে (403/401)। ফোনে ডিবাগ বিল্ড চালালে Firebase App Check-এ ডিবাগ টোকেন যুক্ত করুন।$detail"
                else "App Check or authorization failed (403/401). Register this device's debug token in Firebase App Check if running a debug build.$detail"

            error is QuotaExceededException || "429" in lower || "quota" in lower || "resource_exhausted" in lower ->
                if (isBn) "AI ব্যবহারের সীমা সাময়িকভাবে পূর্ণ হয়েছে (429)। কিছুক্ষণ পরে আবার চেষ্টা করুন।$detail"
                else "AI quota limit reached (429). Please wait a moment and try again.$detail"

            error is TimeoutCancellationException || error is RequestTimeoutException || error is SocketTimeoutException ->
                if (isBn) "AI উত্তর দিতে সময়সীমা অতিক্রম করেছে। ইন্টারনেট সংযোগ দেখে আবার চেষ্টা করুন।"
                else "AI request timed out. Check your connection and try again."

            error is UnknownHostException || error is ConnectException || "unable to resolve host" in lower || "network" in lower ->
                if (isBn) "ইন্টারনেট সংযোগ পাওয়া যায়নি। নেটওয়ার্ক চালু করে আবার চেষ্টা করুন।$detail"
                else "No network connection available. Check your internet and try again.$detail"

            "400" in lower || "invalid_argument" in lower || "invalid argument" in lower ->
                if (isBn) "AI অনুরোধে ত্রুটি হয়েছে (400)। নতুন চ্যাট খুলে বা মেসেজ পরিবর্তন করে আবার চেষ্টা করুন।$detail"
                else "AI rejected the request (400). Try starting a new chat or editing your prompt.$detail"

            else ->
                if (isBn) "AI উত্তর তৈরি করতে পারেনি।$detail"
                else "Could not generate an AI reply.$detail"
        }
    }

    private fun unwrapFirestoreError(error: Throwable, fallback: String): String {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, fallback, root)
        return root.message ?: fallback
    }

    val sessionsState: StateFlow<UiState<List<ChatSession>>> =
        repository.observeSessions(currentUserId)
            .map<List<ChatSession>, UiState<List<ChatSession>>> { sessions ->
                if (_activeSessionId.value == null && sessions.isNotEmpty()) {
                    _activeSessionId.value = sessions.first().id
                }
                UiState.Success(sessions)
            }
            .catch { error ->
                emit(UiState.Error(unwrapFirestoreError(error, "চ্যাট হিস্ট্রি লোড করা যায়নি।")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val messagesState: StateFlow<UiState<List<ChatMessage>>> =
        _activeSessionId
            .flatMapLatest { sessionId ->
                if (sessionId.isNullOrBlank()) {
                    flowOf(UiState.Success(emptyList()))
                } else {
                    repository.observeMessages(currentUserId, sessionId)
                        .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
                        .catch { error ->
                            emit(UiState.Error(unwrapFirestoreError(error, "মেসেজ লোড করা যায়নি।")))
                        }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val snippetsState: StateFlow<UiState<List<CodeSnippet>>> =
        repository.observeSnippets(currentUserId)
            .map<List<CodeSnippet>, UiState<List<CodeSnippet>>> { UiState.Success(it) }
            .catch { error ->
                emit(UiState.Error(unwrapFirestoreError(error, "স্নিপেট লোড করা যায়নি।")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val guideProgressState: StateFlow<UiState<Map<String, GuideProgress>>> =
        repository.observeGuideProgress(currentUserId)
            .map<Map<String, GuideProgress>, UiState<Map<String, GuideProgress>>> { UiState.Success(it) }
            .catch { error ->
                emit(UiState.Error(unwrapFirestoreError(error, "গাইড প্রোগ্রেস লোড করা যায়নি।")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    fun setAiMode(mode: AiMode) {
        _aiMode.value = mode
    }

    fun selectSession(sessionId: String) {
        _activeSessionId.value = sessionId
        _aiError.value = null
        _unsavedMessages.value = emptyList()
        lastFailedAttempt = null
    }

    fun startNewChat() {
        stopGeneration()
        _activeSessionId.value = null
        _aiError.value = null
        _streamingText.value = ""
        _unsavedMessages.value = emptyList()
        lastFailedAttempt = null
    }

    fun consumeFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun clearAiError() {
        _aiError.value = null
    }

    fun queuePromptForChat(prompt: String) {
        _pendingChatDraft.value = prompt
    }

    fun consumePendingChatDraft(): String? {
        val draft = _pendingChatDraft.value
        _pendingChatDraft.value = null
        return draft
    }

    fun openCodeInPlayground(language: String, code: String) {
        val lang = language.lowercase().trim()
        val draft = when (lang) {
            "css" -> PlaygroundDraft(
                html = "<div class=\"demo\"><h2>CSS Preview</h2><p>Edit styles and run!</p><button>Action</button></div>",
                css = code,
                js = "console.log('CSS preview loaded');"
            )
            "js", "javascript" -> PlaygroundDraft(
                html = "<div id=\"app\" style=\"padding:24px;font-family:system-ui;color:#f1f5f9;\"><h2>JS Console Preview</h2><p>Check the Console tab for logs.</p></div>",
                css = "body{background:#0b1220;margin:0;}",
                js = code
            )
            else -> PlaygroundDraft(html = code, css = "", js = "")
        }
        _pendingPlaygroundDraft.value = draft
    }

    fun consumePlaygroundDraft(): PlaygroundDraft? {
        val draft = _pendingPlaygroundDraft.value
        _pendingPlaygroundDraft.value = null
        return draft
    }

    fun stopGeneration() {
        val job = activeGenerationJob ?: return
        if (job.isActive) {
            val partial = _streamingText.value
            job.cancel()
            activeGenerationJob = null
            _isGenerating.value = false
            _streamingText.value = ""
            _streamingModel.value = null
            if (partial.isNotBlank()) {
                _feedbackMessage.value = "উত্তর তৈরি থামানো হয়েছে।"
            }
        }
    }

    fun retryLastFailedPrompt(preferredLanguage: AppLanguage = AppLanguage.BN) {
        if (_isGenerating.value) return
        val attempt = lastFailedAttempt
        if (attempt != null) {
            if (attempt.sessionId == null || !attempt.userAlreadySaved) {
                sendMessage(attempt.prompt, attempt.attachedImage, preferredLanguage)
                return
            }
            activeGenerationJob = viewModelScope.launch {
                _isGenerating.value = true
                _aiError.value = null
                _streamingText.value = ""
                _streamingModel.value = null
                streamAndSaveReply(
                    sessionId = attempt.sessionId,
                    history = attempt.history,
                    userPrompt = attempt.prompt,
                    attachedImage = attempt.attachedImage,
                    preferredLanguage = preferredLanguage,
                    userAlreadySaved = true
                )
            }
        } else {
            regenerateLastReply(preferredLanguage)
        }
    }

    fun sendMessage(
        prompt: String,
        attachedImage: Bitmap? = null,
        preferredLanguage: AppLanguage = AppLanguage.BN
    ) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty() || _isGenerating.value) return

        activeGenerationJob = viewModelScope.launch {
            _isGenerating.value = true
            _aiError.value = null
            _streamingText.value = ""
            _streamingModel.value = null

            val existingMessages = (messagesState.value as? UiState.Success)?.data.orEmpty() +
                _unsavedMessages.value
            var targetSessionId = _activeSessionId.value
            val isNewSession = targetSessionId.isNullOrBlank()

            if (isNewSession) {
                val initialTitle = cleanPrompt.replace("\n", " ").take(48).ifBlank { "New Coding Chat" }
                val createResult = repository.createSession(currentUserId, initialTitle)
                if (createResult.isFailure) {
                    val err = createResult.exceptionOrNull()
                    Log.w(TAG, "createSession failed; falling back to local unsaved chat", err)
                    _feedbackMessage.value = if (preferredLanguage == AppLanguage.BN) {
                        "চ্যাট ক্লাউডে তৈরি হয়নি; অস্থায়ীভাবে এখানে উত্তর দেখানো হচ্ছে।"
                    } else {
                        "Could not create cloud session; replying in temporary view."
                    }
                    _unsavedMessages.value = _unsavedMessages.value + ChatMessage(
                        id = "local_user_${System.nanoTime()}",
                        sessionId = "",
                        role = "user",
                        text = cleanPrompt,
                        hasImage = attachedImage != null
                    )
                    streamAndSaveReply(
                        sessionId = null,
                        history = existingMessages,
                        userPrompt = cleanPrompt,
                        attachedImage = attachedImage,
                        preferredLanguage = preferredLanguage,
                        userAlreadySaved = false
                    )
                    return@launch
                }
                targetSessionId = createResult.getOrThrow()
                _activeSessionId.value = targetSessionId
            }

            val sessionId = targetSessionId
            val userWrite = repository.appendMessage(
                userId = currentUserId,
                sessionId = sessionId,
                role = "user",
                text = cleanPrompt,
                hasImage = attachedImage != null,
                updateSessionTitle = if (existingMessages.isEmpty() && !isNewSession) {
                    cleanPrompt.replace("\n", " ").take(48)
                } else null
            )

            val userSaved = userWrite.isSuccess
            if (!userSaved) {
                _unsavedMessages.value = _unsavedMessages.value + ChatMessage(
                    id = "local_user_${System.nanoTime()}",
                    sessionId = sessionId,
                    role = "user",
                    text = cleanPrompt,
                    hasImage = attachedImage != null
                )
                _feedbackMessage.value = if (preferredLanguage == AppLanguage.BN) {
                    "মেসেজ ক্লাউডে সেভ হয়নি; তবুও AI উত্তর তৈরি করা হচ্ছে।"
                } else {
                    "Message was not saved to cloud; still generating AI reply."
                }
            }

            streamAndSaveReply(
                sessionId = sessionId,
                history = existingMessages,
                userPrompt = cleanPrompt,
                attachedImage = attachedImage,
                preferredLanguage = preferredLanguage,
                userAlreadySaved = userSaved
            )
        }
    }

    fun regenerateLastReply(preferredLanguage: AppLanguage = AppLanguage.BN) {
        if (_isGenerating.value) return
        val sessionId = _activeSessionId.value
        val persistedMessages = (messagesState.value as? UiState.Success)?.data.orEmpty()
        val messages = persistedMessages + _unsavedMessages.value
        val lastModelIndex = messages.indexOfLast { it.role == "model" }
        val precedingUserIndex = messages.take(if (lastModelIndex >= 0) lastModelIndex else messages.size)
            .indexOfLast { it.role == "user" }
        if (precedingUserIndex < 0) return
        val precedingUser = messages[precedingUserIndex]

        activeGenerationJob = viewModelScope.launch {
            _isGenerating.value = true
            _aiError.value = null
            _streamingText.value = ""
            _streamingModel.value = null

            if (lastModelIndex >= 0) {
                val lastModel = messages[lastModelIndex]
                if (lastModel.id.startsWith("local_")) {
                    _unsavedMessages.value = _unsavedMessages.value.filterNot { it.id == lastModel.id }
                } else if (!sessionId.isNullOrBlank() && lastModel.id.isNotBlank()) {
                    repository.deleteMessage(currentUserId, sessionId, lastModel.id)
                }
            }

            val historyBeforeUser = messages.take(precedingUserIndex)
            streamAndSaveReply(
                sessionId = sessionId,
                history = historyBeforeUser,
                userPrompt = precedingUser.text,
                attachedImage = null,
                preferredLanguage = preferredLanguage,
                userAlreadySaved = !precedingUser.id.startsWith("local_")
            )
        }
    }

    private suspend fun streamAndSaveReply(
        sessionId: String?,
        history: List<ChatMessage>,
        userPrompt: String,
        attachedImage: Bitmap?,
        preferredLanguage: AppLanguage,
        userAlreadySaved: Boolean
    ) {
        try {
            val reply = aiRepository.streamReply(
                historyMessages = history,
                userPrompt = userPrompt,
                mode = _aiMode.value,
                preferredLanguage = preferredLanguage,
                attachedImage = attachedImage,
                onPartialText = { partial, modelName ->
                    _streamingText.value = partial
                    _streamingModel.value = modelName
                }
            )

            if (reply.text.isNotBlank()) {
                lastFailedAttempt = null
                val modelLabel = "${reply.modelName} • ${_aiMode.value.labelEn}"
                if (sessionId.isNullOrBlank()) {
                    _unsavedMessages.value = _unsavedMessages.value + ChatMessage(
                        id = "local_model_${System.nanoTime()}",
                        sessionId = "",
                        role = "model",
                        text = reply.text,
                        hasImage = false,
                        modelName = "$modelLabel (local)"
                    )
                } else {
                    val modelWrite = repository.appendMessage(
                        userId = currentUserId,
                        sessionId = sessionId,
                        role = "model",
                        text = reply.text,
                        hasImage = false,
                        modelName = modelLabel
                    )
                    if (modelWrite.isFailure) {
                        _unsavedMessages.value = _unsavedMessages.value + ChatMessage(
                            id = "local_model_${System.nanoTime()}",
                            sessionId = sessionId,
                            role = "model",
                            text = reply.text,
                            hasImage = false,
                            modelName = "$modelLabel (local)"
                        )
                        _feedbackMessage.value = if (preferredLanguage == AppLanguage.BN) {
                            "উত্তর ক্লাউডে সেভ হয়নি, তবে স্ক্রিনে রাখা হয়েছে।"
                        } else {
                            "Reply wasn't saved to cloud, kept on screen."
                        }
                    }
                }
            } else {
                lastFailedAttempt = FailedPromptAttempt(
                    sessionId = sessionId,
                    prompt = userPrompt,
                    attachedImage = attachedImage,
                    history = history,
                    userAlreadySaved = userAlreadySaved
                )
                val reasonSuffix = reply.blockedReason?.let { " ($it)" }.orEmpty()
                _aiError.value = if (preferredLanguage == AppLanguage.BN) {
                    "AI থেকে কোনো উত্তর পাওয়া যায়নি$reasonSuffix। আবার চেষ্টা করুন।"
                } else {
                    "AI returned an empty response$reasonSuffix. Please try again."
                }
            }
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                lastFailedAttempt = FailedPromptAttempt(
                    sessionId = sessionId,
                    prompt = userPrompt,
                    attachedImage = attachedImage,
                    history = history,
                    userAlreadySaved = userAlreadySaved
                )
                Log.e(TAG, "AI generation timed out after fallback", e)
                _aiError.value = formatAiError(e, preferredLanguage)
            } else {
                throw e
            }
        } catch (e: Exception) {
            lastFailedAttempt = FailedPromptAttempt(
                sessionId = sessionId,
                prompt = userPrompt,
                attachedImage = attachedImage,
                history = history,
                userAlreadySaved = userAlreadySaved
            )
            Log.e(TAG, "Firebase AI generation failed", e)
            _aiError.value = formatAiError(e, preferredLanguage)
        } finally {
            _streamingText.value = ""
            _streamingModel.value = null
            _isGenerating.value = false
            activeGenerationJob = null
        }
    }

    fun renameSession(sessionId: String, newTitle: String) {
        viewModelScope.launch {
            val result = repository.renameSession(currentUserId, sessionId, newTitle)
            _feedbackMessage.value = if (result.isSuccess) {
                "চ্যাটের নাম আপডেট হয়েছে।"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "নাম পরিবর্তন করা যায়নি।"
            }
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            val result = repository.deleteSession(currentUserId, sessionId)
            if (result.isSuccess) {
                if (_activeSessionId.value == sessionId) {
                    _activeSessionId.value = null
                }
                _feedbackMessage.value = "চ্যাট সেশন মুছে ফেলা হয়েছে।"
            } else {
                _feedbackMessage.value = result.exceptionOrNull()?.localizedMessage ?: "মুছে ফেলা যায়নি।"
            }
        }
    }

    fun saveSnippet(
        snippetId: String? = null,
        title: String,
        language: String,
        code: String,
        description: String,
        favorite: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.saveSnippet(
                userId = currentUserId,
                snippetId = snippetId,
                title = title,
                language = language,
                code = code,
                description = description,
                favorite = favorite
            )
            _feedbackMessage.value = if (result.isSuccess) {
                if (snippetId == null) "স্নিপেট সংরক্ষিত হয়েছে!" else "স্নিপেট আপডেট হয়েছে!"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "স্নিপেট সেভ করা যায়নি।"
            }
        }
    }

    fun toggleSnippetFavorite(snippet: CodeSnippet) {
        viewModelScope.launch {
            val result = repository.toggleSnippetFavorite(
                currentUserId,
                snippet.id,
                !snippet.favorite
            )
            if (result.isFailure) {
                _feedbackMessage.value = "ফেভারিট আপডেট করা যায়নি।"
            }
        }
    }

    fun deleteSnippet(snippetId: String) {
        viewModelScope.launch {
            val result = repository.deleteSnippet(currentUserId, snippetId)
            _feedbackMessage.value = if (result.isSuccess) {
                "স্নিপেট মুছে ফেলা হয়েছে।"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "মুছে ফেলা যায়নি।"
            }
        }
    }

    fun toggleGuideStep(stepKey: String, currentlyCompleted: Boolean, existsInDb: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleGuideStep(
                userId = currentUserId,
                stepKey = stepKey,
                completed = !currentlyCompleted,
                existingProgress = existsInDb
            )
            if (result.isFailure) {
                _feedbackMessage.value = "প্রোগ্রেস আপডেট করা যায়নি।"
            }
        }
    }

    fun saveGuideStepNote(stepKey: String, currentlyCompleted: Boolean, existsInDb: Boolean, note: String) {
        viewModelScope.launch {
            val result = repository.toggleGuideStep(
                userId = currentUserId,
                stepKey = stepKey,
                completed = currentlyCompleted,
                existingProgress = existsInDb,
                notes = note
            )
            _feedbackMessage.value = if (result.isSuccess) {
                "নোট ক্লাউডে সংরক্ষিত হয়েছে!"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "নোট সেভ করা যায়নি।"
            }
        }
    }
}
