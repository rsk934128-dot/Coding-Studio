package com.example.ui.screens

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.LocalAppLanguage
import com.example.core.buildSpeechRecognitionIntent
import com.example.core.rememberTtsController
import com.example.core.tr
import com.example.data.AiMode
import com.example.data.AppLanguage
import com.example.data.ChatMessage
import com.example.data.ChatSession
import com.example.data.DEFAULT_QUICK_PROMPTS
import com.example.data.UiState
import com.example.ui.components.MarkdownMessageContent
import com.example.ui.theme.StudioTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    sessionsState: UiState<List<ChatSession>>,
    activeSessionId: String?,
    messagesState: UiState<List<ChatMessage>>,
    aiMode: AiMode,
    isGenerating: Boolean,
    streamingText: String,
    streamingModel: String?,
    aiError: String?,
    pendingDraft: String?,
    codeFontSizeSp: Int,
    onSelectAiMode: (AiMode) -> Unit,
    onConsumeDraft: () -> String?,
    onSendMessage: (String, Bitmap?) -> Unit,
    onStopGeneration: () -> Unit,
    onRegenerateLast: () -> Unit,
    onSelectSession: (String) -> Unit,
    onNewChat: () -> Unit,
    onRenameSession: (String, String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onDismissError: () -> Unit,
    onSaveCodeToSnippet: (language: String, code: String) -> Unit,
    onPreviewCode: (language: String, code: String) -> Unit,
    unsavedMessages: List<ChatMessage> = emptyList(),
    onRetryLast: () -> Unit = onRegenerateLast,
    onShowMessage: (String) -> Unit = {},
    onOpenStudio: (() -> Unit)? = null,
    onOpenProgramsHub: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val appLanguage = LocalAppLanguage.current

    var inputText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var historyQuery by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<ChatSession?>(null) }
    var renameText by remember { mutableStateOf("") }

    LaunchedEffect(pendingDraft) {
        if (!pendingDraft.isNullOrBlank()) {
            val draft = onConsumeDraft()
            if (!draft.isNullOrBlank()) {
                inputText = draft
            }
        }
    }

    val ttsController = rememberTtsController(onShowMessage)

    LaunchedEffect(activeSessionId) {
        ttsController.stop()
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull().orEmpty().trim()
            if (spoken.isNotBlank()) {
                inputText = if (inputText.isBlank()) spoken else "${inputText.trimEnd()} $spoken"
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) { decodeScaledBitmap(context.contentResolver, uri, 1024) }
                attachedBitmap = bmp
            }
        }
    }

    val sessions = (sessionsState as? UiState.Success)?.data.orEmpty()
    val filteredSessions = remember(sessions, historyQuery) {
        if (historyQuery.isBlank()) sessions
        else sessions.filter {
            it.title.contains(historyQuery, ignoreCase = true) ||
                it.lastMessagePreview.contains(historyQuery, ignoreCase = true)
        }
    }
    val activeSession = remember(sessions, activeSessionId) {
        sessions.firstOrNull { it.id == activeSessionId }
    }
    val persistedMessages = (messagesState as? UiState.Success)?.data.orEmpty()
    val messages = remember(persistedMessages, unsavedMessages) {
        if (unsavedMessages.isEmpty()) persistedMessages else persistedMessages + unsavedMessages
    }
    val lastModelIndex = remember(messages) { messages.indexOfLast { it.role == "model" } }

    LaunchedEffect(messages.size, streamingText.length, isGenerating) {
        val totalItems = messages.size + (if (isGenerating) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        // Top Header + AI Mode Switcher
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            border = BorderStroke(0.5.dp, StudioTheme.colors.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        StudioTheme.colors.accentCyan.copy(alpha = 0.25f),
                                        StudioTheme.colors.accentEmerald.copy(alpha = 0.25f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = StudioTheme.colors.accentCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeSession?.title ?: tr("AI কোডিং অ্যাসিস্ট্যান্ট", "AI Coding Assistant"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isGenerating) {
                                tr("উত্তর লেখা হচ্ছে...", "Generating reply...")
                            } else {
                                "Gemini • ${if (appLanguage == AppLanguage.BN) aiMode.labelBn else aiMode.labelEn}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isGenerating) StudioTheme.colors.accentEmerald else StudioTheme.colors.mutedText
                        )
                    }
                    IconButton(
                        onClick = { showHistorySheet = true },
                        modifier = Modifier.testTag("chat_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = tr("চ্যাট হিস্ট্রি", "Chat History"),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onNewChat,
                        modifier = Modifier.testTag("new_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddComment,
                            contentDescription = tr("নতুন চ্যাট", "New Chat"),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (onOpenStudio != null) {
                        IconButton(
                            onClick = onOpenStudio,
                            modifier = Modifier.testTag("chat_open_studio_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = tr("স্টুডিও ও সেটিংস", "Studio & Settings"),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // AI Mode Chips + Programs Hub quick chip
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onOpenProgramsHub != null) {
                        item(key = "programs_hub_chip") {
                            AssistChip(
                                onClick = onOpenProgramsHub,
                                label = {
                                    Text(
                                        text = tr("প্রোগ্রাম", "Apps"),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Apps,
                                        contentDescription = null,
                                        tint = StudioTheme.colors.accentEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = StudioTheme.colors.accentEmerald.copy(alpha = 0.14f)
                                ),
                                border = BorderStroke(1.dp, StudioTheme.colors.accentEmerald.copy(alpha = 0.4f)),
                                modifier = Modifier.testTag("chat_open_programs_button")
                            )
                        }
                    }
                    items(AiMode.entries) { mode ->
                        val selected = mode == aiMode
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectAiMode(mode) },
                            label = {
                                Text(
                                    text = if (appLanguage == AppLanguage.BN) mode.labelBn else mode.labelEn,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("ai_mode_${mode.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Message List / Welcome State
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                messagesState is UiState.Loading && activeSessionId != null && !isGenerating && messages.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                messagesState is UiState.Error && messages.isEmpty() && !isGenerating -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = messagesState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                messages.isEmpty() && !isGenerating -> {
                    ChatWelcomeState(
                        onQuickPrompt = { prompt -> onSendMessage(prompt, null) }
                    )
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(key = "top_spacer") {
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        itemsIndexed(
                            items = messages,
                            key = { index, it -> it.id.ifBlank { "msg_${index}_${it.role}_${it.text.hashCode()}" } }
                        ) { index, msg ->
                            val msgSpeakKey = msg.id.ifBlank { "msg_${index}_${msg.role}" }
                            MessageBubble(
                                message = msg,
                                isLatestModel = index == lastModelIndex && !isGenerating,
                                isSpeaking = ttsController.speakingMessageId == msgSpeakKey,
                                codeFontSizeSp = codeFontSizeSp,
                                onToggleSpeak = {
                                    ttsController.toggleSpeak(msgSpeakKey, msg.text, appLanguage)
                                },
                                onSaveCodeToSnippet = onSaveCodeToSnippet,
                                onPreviewCode = onPreviewCode,
                                onRegenerate = onRegenerateLast,
                                onShareText = { text ->
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, text)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(
                                            shareIntent,
                                            if (appLanguage == AppLanguage.BN) "উত্তর শেয়ার করুন" else "Share reply"
                                        )
                                    )
                                }
                            )
                        }
                        if (isGenerating) {
                            item(key = "streaming_bubble") {
                                StreamingAiBubble(
                                    text = streamingText,
                                    modelName = streamingModel,
                                    codeFontSizeSp = codeFontSizeSp,
                                    onPreviewCode = onPreviewCode
                                )
                            }
                        }
                    }
                }
            }
        }

        // AI Error Banner
        AnimatedVisibility(visible = aiError != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = aiError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onRetryLast,
                        enabled = !isGenerating,
                        modifier = Modifier.testTag("retry_ai_error_button")
                    ) {
                        Text(
                            text = tr("আবার চেষ্টা", "Retry"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    IconButton(onClick = onDismissError) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = tr("বন্ধ করুন", "Dismiss"),
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Active Speech Playback Bar
        AnimatedVisibility(visible = ttsController.speakingMessageId != null) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = StudioTheme.colors.accentCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr("লেখা পড়ে শোনানো হচ্ছে...", "Reading message aloud..."),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { ttsController.stop() },
                        modifier = Modifier.testTag("tts_stop_banner_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("থামান", "Stop"))
                    }
                }
            }
        }

        // Attached Image Preview
        AnimatedVisibility(visible = attachedBitmap != null) {
            val bmp = attachedBitmap
            if (bmp != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StudioTheme.colors.accentCyan.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = tr("সংযুক্ত ছবি", "Attached image"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = tr("ছবি সংযুক্ত হয়েছে", "Image attached"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = { attachedBitmap = null },
                                modifier = Modifier.testTag("remove_image_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = tr("ছবি সরান", "Remove image"),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Composer Bar with Stop / Send toggle
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            border = BorderStroke(0.5.dp, StudioTheme.colors.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                IconButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isGenerating,
                    modifier = Modifier.testTag("attach_image_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = tr("স্ক্রিনশট বা ছবি যুক্ত করুন", "Attach image"),
                        tint = StudioTheme.colors.mutedText
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = tr("কোডিং প্রশ্ন লিখুন...", "Ask a coding question..."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = StudioTheme.colors.mutedText
                        )
                    },
                    maxLines = 4,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                ttsController.stop()
                                try {
                                    speechLauncher.launch(buildSpeechRecognitionIntent(appLanguage))
                                } catch (_: ActivityNotFoundException) {
                                    onShowMessage(
                                        if (appLanguage == AppLanguage.BN) {
                                            "এই ডিভাইসে ভয়েস ইনপুট সার্ভিস পাওয়া যায়নি।"
                                        } else {
                                            "Voice input service is not available on this device."
                                        }
                                    )
                                }
                            },
                            enabled = !isGenerating,
                            modifier = Modifier.testTag("voice_mic_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = tr("মাইকে কথা বলে লিখুন", "Speak with microphone"),
                                tint = if (!isGenerating) StudioTheme.colors.accentCyan else StudioTheme.colors.mutedText
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            val toSend = inputText.trim()
                            if (toSend.isNotEmpty() && !isGenerating) {
                                val img = attachedBitmap
                                inputText = ""
                                attachedBitmap = null
                                onSendMessage(toSend, img)
                            }
                        }
                    ),
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = StudioTheme.colors.subtleBorder,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_prompt_input")
                )

                Spacer(modifier = Modifier.width(6.dp))

                if (isGenerating) {
                    Surface(
                        onClick = onStopGeneration,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("stop_generation_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = tr("উত্তর থামান", "Stop generating"),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                } else {
                    Surface(
                        onClick = {
                            val toSend = inputText.trim()
                            if (toSend.isNotEmpty()) {
                                val img = attachedBitmap
                                inputText = ""
                                attachedBitmap = null
                                onSendMessage(toSend, img)
                            }
                        },
                        enabled = inputText.isNotBlank(),
                        shape = CircleShape,
                        color = if (inputText.isNotBlank()) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("send_message_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = tr("পাঠান", "Send"),
                                tint = if (inputText.isNotBlank()) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    StudioTheme.colors.mutedText
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Searchable Chat Sessions Bottom Sheet
    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showHistorySheet = false
                historyQuery = ""
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr("সংরক্ষিত চ্যাট হিস্ট্রি", "Chat History"),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            onNewChat()
                            showHistorySheet = false
                            historyQuery = ""
                        }
                    ) {
                        Text(tr("+ নতুন চ্যাট", "+ New Chat"))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = historyQuery,
                    onValueChange = { historyQuery = it },
                    placeholder = { Text(tr("চ্যাট খুঁজুন...", "Search conversations...")) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (historyQuery.isNotEmpty()) {
                            IconButton(onClick = { historyQuery = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = tr("মুছুন", "Clear"))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_history_search_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = StudioTheme.colors.subtleBorder)
                Spacer(modifier = Modifier.height(10.dp))

                if (filteredSessions.isEmpty()) {
                    Text(
                        text = if (sessions.isEmpty()) {
                            tr("এখনো কোনো চ্যাট সেশন সেভ করা নেই।", "No saved conversations yet.")
                        } else {
                            tr("খোঁজার সাথে কোনো চ্যাট মেলেনি।", "No matching conversations.")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudioTheme.colors.mutedText,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(340.dp)
                    ) {
                        items(items = filteredSessions, key = { it.id }) { session ->
                            val isSelected = session.id == activeSessionId
                            Surface(
                                onClick = {
                                    onSelectSession(session.id)
                                    showHistorySheet = false
                                    historyQuery = ""
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else StudioTheme.colors.subtleBorder
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = session.title.ifBlank { tr("কোডিং চ্যাট", "Coding Chat") },
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = session.lastMessagePreview.ifBlank {
                                                "${session.messageCount} ${tr("টি মেসেজ", "messages")}"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StudioTheme.colors.mutedText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            renameTarget = session
                                            renameText = session.title
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = tr("নাম পরিবর্তন", "Rename"),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(onClick = { onDeleteSession(session.id) }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = tr("মুছে ফেলুন", "Delete"),
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text(tr("চ্যাটের নাম পরিবর্তন", "Rename Chat")) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text(tr("নতুন শিরোনাম", "New title")) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (renameText.isNotBlank()) {
                            onRenameSession(target.id, renameText)
                        }
                        renameTarget = null
                    }
                ) { Text(tr("সংরক্ষণ", "Save")) }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text(tr("বাতিল", "Cancel")) }
            }
        )
    }
}

@Composable
private fun ChatWelcomeState(
    onQuickPrompt: (String) -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_hero_1798541388362)
    } else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                AsyncImage(
                    model = R.drawable.img_studio_hero_1798541388362,
                    contentDescription = "Coding Studio Workspace",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
            }
        }
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 480.dp)
            ) {
                Text(
                    text = "AI Assistant & Coding Studio",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = tr(
                        "কোড লেখা, ডিবাগিং, API আর্কিটেকচার অথবা স্ক্রিনশট বিশ্লেষণের জন্য নিচের যেকোনো বিষয় বেছে নিন বা নিজের প্রশ্ন লিখুন।",
                        "Pick a starter prompt below or ask anything about coding, debugging, API architecture, or UI screenshots."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = StudioTheme.colors.mutedText
                )
            }
        }
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(DEFAULT_QUICK_PROMPTS) { item ->
                    val chipLabel = tr(item.labelBn, item.labelEn)
                    val chipPrompt = tr(item.promptBn, item.promptEn)
                    AssistChip(
                        onClick = { onQuickPrompt(chipPrompt) },
                        label = {
                            Text(
                                text = chipLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = StudioTheme.colors.accentCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
                        modifier = Modifier.testTag("quick_prompt_${item.labelEn.take(8).replace(' ', '_')}")
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    isLatestModel: Boolean,
    isSpeaking: Boolean,
    codeFontSizeSp: Int,
    onToggleSpeak: () -> Unit,
    onSaveCodeToSnippet: (language: String, code: String) -> Unit,
    onPreviewCode: (language: String, code: String) -> Unit,
    onRegenerate: () -> Unit,
    onShareText: (String) -> Unit
) {
    val isUser = message.role == "user"
    val clipboard = LocalClipboardManager.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
            border = BorderStroke(
                1.dp,
                if (isSpeaking) StudioTheme.colors.accentCyan
                else if (isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                else StudioTheme.colors.subtleBorder
            ),
            modifier = Modifier.widthIn(max = 560.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (isUser) {
                    if (message.hasImage) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Image,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = tr("ছবি সংযুক্ত ছিল", "Image attached"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onToggleSpeak,
                            modifier = Modifier.testTag("listen_user_message_button")
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isSpeaking) {
                                    tr("পড়া থামান", "Stop reading")
                                } else {
                                    tr("লেখা শুনুন", "Listen to message")
                                },
                                tint = if (isSpeaking) StudioTheme.colors.accentCyan else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    MarkdownMessageContent(
                        content = message.text,
                        codeFontSizeSp = codeFontSizeSp,
                        onSaveCodeSnippet = onSaveCodeToSnippet,
                        onPreviewCode = onPreviewCode
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = message.modelName.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioTheme.colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onToggleSpeak,
                            modifier = Modifier.testTag("listen_reply_button")
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isSpeaking) {
                                    tr("পড়া থামান", "Stop reading")
                                } else {
                                    tr("উত্তর শুনুন", "Listen to reply")
                                },
                                tint = if (isSpeaking) StudioTheme.colors.accentCyan else StudioTheme.colors.mutedText,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = { clipboard.setText(AnnotatedString(message.text)) },
                            modifier = Modifier.testTag("copy_reply_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = tr("উত্তর কপি করুন", "Copy reply"),
                                tint = StudioTheme.colors.mutedText,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        IconButton(
                            onClick = { onShareText(message.text) },
                            modifier = Modifier.testTag("share_reply_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = tr("শেয়ার করুন", "Share reply"),
                                tint = StudioTheme.colors.mutedText,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        if (isLatestModel) {
                            IconButton(
                                onClick = onRegenerate,
                                modifier = Modifier.testTag("regenerate_reply_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = tr("পুনরায় উত্তর তৈরি করুন", "Regenerate reply"),
                                    tint = StudioTheme.colors.accentCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamingAiBubble(
    text: String,
    modelName: String?,
    codeFontSizeSp: Int,
    onPreviewCode: (language: String, code: String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, StudioTheme.colors.accentCyan.copy(alpha = 0.35f)),
        modifier = Modifier.widthIn(max = 560.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            if (text.isBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = StudioTheme.colors.accentCyan
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = tr("AI চিন্তা করছে...", "AI is thinking..."),
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioTheme.colors.mutedText
                    )
                }
            } else {
                MarkdownMessageContent(
                    content = text,
                    codeFontSizeSp = codeFontSizeSp,
                    onPreviewCode = onPreviewCode
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${modelName ?: "Gemini"} • ${tr("স্ট্রিমিং...", "Streaming...")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioTheme.colors.accentEmerald
                )
            }
        }
    }
}

private fun decodeScaledBitmap(
    resolver: android.content.ContentResolver,
    uri: Uri,
    maxDimension: Int
): Bitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sampleSize = 1
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxSide / sampleSize > maxDimension) {
            sampleSize *= 2
        }
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOptions) }
    } catch (_: Exception) {
        null
    }
}
