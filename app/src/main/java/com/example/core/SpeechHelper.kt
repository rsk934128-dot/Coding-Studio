package com.example.core

import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.data.AppLanguage
import java.util.Locale

private const val TAG = "SpeechHelper"

private val BENGALI_CHAR_REGEX = Regex("[\\u0980-\\u09FF]")
private val FENCED_CODE_BLOCK_REGEX = Regex("```[a-zA-Z0-9_+\\-]*\\s*[\\s\\S]*?```")
private val INLINE_CODE_REGEX = Regex("`([^`]+)`")
private val MARKDOWN_LINK_REGEX = Regex("\\[([^\\]]+)]\\([^)]+\\)")
private val MARKDOWN_HEADER_REGEX = Regex("(?m)^#{1,6}\\s*")
private val MARKDOWN_BULLET_REGEX = Regex("(?m)^\\s*[-*•]\\s+")
private val MARKDOWN_STYLE_REGEX = Regex("[*_~>]+")
private val MULTI_SPACE_REGEX = Regex("\\s+")

fun hasBengaliScript(text: String): Boolean = BENGALI_CHAR_REGEX.containsMatchIn(text)

fun cleanTextForSpeech(raw: String, language: AppLanguage): String {
    val codePlaceholder = if (language == AppLanguage.BN) {
        " কোড ব্লক স্ক্রিনে দেখানো হয়েছে। "
    } else {
        " Code block is shown on screen. "
    }
    return raw
        .replace(FENCED_CODE_BLOCK_REGEX, codePlaceholder)
        .replace(MARKDOWN_LINK_REGEX, "$1")
        .replace(INLINE_CODE_REGEX, "$1")
        .replace(MARKDOWN_HEADER_REGEX, "")
        .replace(MARKDOWN_BULLET_REGEX, "")
        .replace(MARKDOWN_STYLE_REGEX, " ")
        .replace(MULTI_SPACE_REGEX, " ")
        .trim()
}

private fun splitSpeechChunks(text: String, maxChunkSize: Int = 3500): List<String> {
    if (text.length <= maxChunkSize) return listOf(text)
    val chunks = mutableListOf<String>()
    var start = 0
    while (start < text.length) {
        var end = (start + maxChunkSize).coerceAtMost(text.length)
        if (end < text.length) {
            val splitAt = text.lastIndexOfAny(charArrayOf('।', '.', '!', '?', '\n', ' '), startIndex = end)
            if (splitAt > start + 200) {
                end = splitAt + 1
            }
        }
        val part = text.substring(start, end).trim()
        if (part.isNotEmpty()) {
            chunks.add(part)
        }
        start = end
    }
    return chunks
}

fun buildSpeechRecognitionIntent(language: AppLanguage): Intent {
    val localeTag = if (language == AppLanguage.BN) "bn-BD" else "en-US"
    val prompt = if (language == AppLanguage.BN) {
        "আপনার প্রশ্ন বলুন..."
    } else {
        "Speak your coding question..."
    }
    return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
        putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
    }
}

@Stable
class TtsController(
    private val context: android.content.Context,
    private val getOnMessage: () -> (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var initFailed = false
    private var pendingSpeak: Triple<String, String, AppLanguage>? = null

    var speakingMessageId by mutableStateOf<String?>(null)
        private set

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                mainHandler.post {
                    if (status == TextToSpeech.SUCCESS) {
                        isInitialized = true
                        attachListener()
                        pendingSpeak?.let { (id, text, lang) ->
                            pendingSpeak = null
                            speakInternal(id, text, lang)
                        }
                    } else {
                        initFailed = true
                        pendingSpeak = null
                        Log.e(TAG, "TextToSpeech init failed with status=$status")
                    }
                }
            }
        } catch (e: Exception) {
            initFailed = true
            Log.e(TAG, "TextToSpeech unavailable", e)
        }
    }

    private fun attachListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                val msgId = utteranceId?.substringBefore("::part::")
                if (!msgId.isNullOrBlank()) {
                    mainHandler.post { speakingMessageId = msgId }
                }
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId != null && utteranceId.endsWith("::last")) {
                    mainHandler.post {
                        val msgId = utteranceId.substringBefore("::part::")
                        if (speakingMessageId == msgId) {
                            speakingMessageId = null
                        }
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post { speakingMessageId = null }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                Log.w(TAG, "TTS utterance error code=$errorCode id=$utteranceId")
                mainHandler.post { speakingMessageId = null }
            }
        })
    }

    private fun resolveBestLocale(engine: TextToSpeech, text: String, preferred: AppLanguage): Locale {
        val candidates = if (hasBengaliScript(text) || preferred == AppLanguage.BN) {
            listOf(Locale.forLanguageTag("bn-BD"), Locale.forLanguageTag("bn-IN"), Locale.US)
        } else {
            listOf(Locale.US, Locale.ENGLISH, Locale.forLanguageTag("bn-BD"))
        }
        for (locale in candidates) {
            val availability = engine.isLanguageAvailable(locale)
            if (availability >= TextToSpeech.LANG_AVAILABLE) {
                return locale
            }
        }
        return engine.defaultVoice?.locale ?: Locale.getDefault()
    }

    fun toggleSpeak(messageId: String, rawText: String, preferredLanguage: AppLanguage) {
        if (speakingMessageId == messageId) {
            stop()
            return
        }
        if (initFailed || tts == null) {
            getOnMessage().invoke(
                if (preferredLanguage == AppLanguage.BN) {
                    "এই ডিভাইসে টেক্সট-টু-স্পিচ ইঞ্জিন পাওয়া যায়নি।"
                } else {
                    "Text-to-speech engine is not available on this device."
                }
            )
            return
        }
        if (!isInitialized) {
            pendingSpeak = Triple(messageId, rawText, preferredLanguage)
            speakingMessageId = messageId
            return
        }
        speakInternal(messageId, rawText, preferredLanguage)
    }

    private fun speakInternal(messageId: String, rawText: String, preferredLanguage: AppLanguage) {
        val engine = tts ?: return
        val spokenLanguage = if (hasBengaliScript(rawText)) AppLanguage.BN else preferredLanguage
        val cleaned = cleanTextForSpeech(rawText, spokenLanguage)
        if (cleaned.isBlank()) {
            speakingMessageId = null
            getOnMessage().invoke(
                if (preferredLanguage == AppLanguage.BN) "পড়ার মতো কোনো লেখা নেই।" else "Nothing to read aloud."
            )
            return
        }

        val locale = resolveBestLocale(engine, cleaned, spokenLanguage)
        engine.language = locale
        if (hasBengaliScript(cleaned) && locale.language != "bn") {
            getOnMessage().invoke(
                "ফোনে বাংলা ভয়েস প্যাক না থাকায় ডিফল্ট ভয়েসে পড়া হচ্ছে। (Settings → Speech থেকে বাংলা ডাউনলোড করুন)"
            )
        }
        engine.stop()

        val maxLen = TextToSpeech.getMaxSpeechInputLength().coerceIn(500, 3500)
        val chunks = splitSpeechChunks(cleaned, maxLen)
        speakingMessageId = messageId

        chunks.forEachIndexed { idx, chunk ->
            val queueMode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val suffix = if (idx == chunks.lastIndex) "::last" else ""
            val utteranceId = "$messageId::part::$idx$suffix"
            val result = engine.speak(chunk, queueMode, null, utteranceId)
            if (result != TextToSpeech.SUCCESS) {
                Log.w(TAG, "TTS speak failed at chunk=$idx")
                speakingMessageId = null
                return
            }
        }
    }

    fun stop() {
        pendingSpeak = null
        speakingMessageId = null
        runCatching { tts?.stop() }
    }

    fun release() {
        pendingSpeak = null
        speakingMessageId = null
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}

@Composable
fun rememberTtsController(onMessage: (String) -> Unit): TtsController {
    val context = LocalContext.current
    val latestOnMessage by rememberUpdatedState(onMessage)
    val controller = remember(context) {
        TtsController(context = context, getOnMessage = { latestOnMessage })
    }
    DisposableEffect(controller) {
        onDispose { controller.release() }
    }
    return controller
}
