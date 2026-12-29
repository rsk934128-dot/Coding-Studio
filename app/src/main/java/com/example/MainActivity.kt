package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.LocalAppLanguage
import com.example.core.PreferencesManager
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.pickText
import com.example.core.signOut
import com.example.data.AiAssistantRepository
import com.example.data.AppLanguage
import com.example.data.GuideCatalog
import com.example.data.StudioRepository
import com.example.data.ThemeMode
import com.example.data.UiState
import com.example.ui.ArenaViewModel
import com.example.ui.StudioViewModel
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.PlaygroundScreen
import com.example.ui.screens.SnippetEditorDialog
import com.example.ui.screens.SnippetsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.programs.ProgramsHubHost
import com.example.ui.theme.CodingStudioTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class StudioTab(
    val labelBn: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    CHAT("চ্যাট", "Chat", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_chat"),
    PLAYGROUND("প্লে", "Play", Icons.Rounded.PlayCircle, Icons.Outlined.PlayCircle, "nav_playground"),
    ARENA("কুইজ", "Arena", Icons.Rounded.Psychology, Icons.Outlined.Psychology, "nav_arena"),
    GUIDE("গাইড", "Guide", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_guide"),
    SNIPPETS("কোড", "Code", Icons.Rounded.Code, Icons.Outlined.Code, "nav_snippets"),
    STUDIO("স্টুডিও", "Studio", Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_studio")
}

private data class QuickSaveSnippetDraft(
    val title: String,
    val language: String,
    val code: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure App Check with launch intent before any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val prefsManager = PreferencesManager(applicationContext)

        setContent {
            val themeMode by prefsManager.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.DARK)
            val codeFontSize by prefsManager.codeFontSize.collectAsStateWithLifecycle(initialValue = 13)
            val appLanguage by prefsManager.appLanguage.collectAsStateWithLifecycle(initialValue = AppLanguage.BN)
            val scope = rememberCoroutineScope()

            CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
                CodingStudioTheme(themeMode = themeMode) {
                    AppContent(
                        appLanguage = appLanguage,
                        themeMode = themeMode,
                        codeFontSizeSp = codeFontSize,
                        onLanguageChange = { lang ->
                            scope.launch { prefsManager.setAppLanguage(lang) }
                        },
                        onThemeModeChange = { mode ->
                            scope.launch { prefsManager.setThemeMode(mode) }
                        },
                        onCodeFontSizeChange = { size ->
                            scope.launch { prefsManager.setCodeFontSize(size) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppContent(
    appLanguage: AppLanguage,
    themeMode: ThemeMode,
    codeFontSizeSp: Int,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onCodeFontSizeChange: (Int) -> Unit
) {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedStudioShell(
                currentUserId = uid,
                userDisplayName = user.displayName,
                userEmail = user.email,
                appLanguage = appLanguage,
                themeMode = themeMode,
                codeFontSizeSp = codeFontSizeSp,
                onLanguageChange = onLanguageChange,
                onThemeModeChange = onThemeModeChange,
                onCodeFontSizeChange = onCodeFontSizeChange
            )
        }
    }
}

@Composable
private fun AuthenticatedStudioShell(
    currentUserId: String,
    userDisplayName: String?,
    userEmail: String?,
    appLanguage: AppLanguage,
    themeMode: ThemeMode,
    codeFontSizeSp: Int,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onCodeFontSizeChange: (Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: StudioViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StudioViewModel(
                    repository = StudioRepository(db),
                    aiRepository = AiAssistantRepository(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val arenaViewModel: ArenaViewModel = viewModel(
        key = "arena_$currentUserId",
        factory = viewModelFactory {
            initializer { ArenaViewModel() }
        }
    )

    val sessionsState by viewModel.sessionsState.collectAsStateWithLifecycle()
    val activeSessionId by viewModel.activeSessionId.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val snippetsState by viewModel.snippetsState.collectAsStateWithLifecycle()
    val guideProgressState by viewModel.guideProgressState.collectAsStateWithLifecycle()
    val aiMode by viewModel.aiMode.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val streamingText by viewModel.streamingText.collectAsStateWithLifecycle()
    val streamingModel by viewModel.streamingModel.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val pendingDraft by viewModel.pendingChatDraft.collectAsStateWithLifecycle()
    val pendingPlaygroundDraft by viewModel.pendingPlaygroundDraft.collectAsStateWithLifecycle()
    val unsavedMessages by viewModel.unsavedMessages.collectAsStateWithLifecycle()

    val arenaMode by arenaViewModel.arenaMode.collectAsStateWithLifecycle()
    val arenaTopic by arenaViewModel.selectedTopic.collectAsStateWithLifecycle()
    val arenaDifficulty by arenaViewModel.selectedDifficulty.collectAsStateWithLifecycle()
    val quizState by arenaViewModel.quizState.collectAsStateWithLifecycle()
    val quizIndex by arenaViewModel.currentQuestionIndex.collectAsStateWithLifecycle()
    val quizAnswers by arenaViewModel.selectedAnswers.collectAsStateWithLifecycle()
    val quizFinished by arenaViewModel.quizFinished.collectAsStateWithLifecycle()
    val challengeState by arenaViewModel.challengeState.collectAsStateWithLifecycle()
    val challengeCode by arenaViewModel.userSolutionCode.collectAsStateWithLifecycle()
    val evaluationState by arenaViewModel.evaluationState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(StudioTab.CHAT) }
    var previousTabBeforeStudio by remember { mutableStateOf(StudioTab.CHAT) }
    var showProgramsHub by remember { mutableStateOf(false) }
    var quickSaveDraft by remember { mutableStateOf<QuickSaveSnippetDraft?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val activeMessagesList = (messagesState as? UiState.Success)?.data.orEmpty() + unsavedMessages
    val allSnippetsList = (snippetsState as? UiState.Success)?.data.orEmpty()

    val exportChatLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri: Uri? ->
        if (uri != null) {
            val md = buildString {
                appendLine("# Coding Studio Chat Export")
                appendLine()
                activeMessagesList.forEach { msg ->
                    val roleTitle = if (msg.role == "model") "AI Assistant" else "User"
                    appendLine("## $roleTitle")
                    appendLine(msg.text)
                    appendLine()
                }
            }
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(md.toByteArray(Charsets.UTF_8))
                        } ?: error("Output stream unavailable")
                    }.isSuccess
                }
                viewModel.showFeedback(
                    if (ok) {
                        if (appLanguage == AppLanguage.BN) "চ্যাট Markdown ফাইল হিসেবে সেভ হয়েছে!" else "Chat exported as Markdown!"
                    } else {
                        if (appLanguage == AppLanguage.BN) "চ্যাট এক্সপোর্ট করা যায়নি।" else "Could not export chat."
                    }
                )
            }
        }
    }

    BackHandler(enabled = !showProgramsHub && currentTab != StudioTab.CHAT) {
        currentTab = if (currentTab == StudioTab.STUDIO) previousTabBeforeStudio else StudioTab.CHAT
    }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeFeedback()
        }
    }

    val sessionsCount = (sessionsState as? UiState.Success)?.data?.size ?: 0
    val snippetsCount = (snippetsState as? UiState.Success)?.data?.size ?: 0
    val guideProgressMap = (guideProgressState as? UiState.Success)?.data.orEmpty()
    val completedStepsCount = GuideCatalog.steps.count { guideProgressMap[it.stepKey]?.completed == true }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        val openStudioFromCompact: (() -> Unit)? = if (!useNavigationRail) {
            {
                previousTabBeforeStudio = currentTab
                currentTab = StudioTab.STUDIO
            }
        } else null

        val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
            Box(modifier = contentModifier.fillMaxSize()) {
                when (currentTab) {
                    StudioTab.CHAT -> ChatScreen(
                        sessionsState = sessionsState,
                        activeSessionId = activeSessionId,
                        messagesState = messagesState,
                        aiMode = aiMode,
                        isGenerating = isGenerating,
                        streamingText = streamingText,
                        streamingModel = streamingModel,
                        aiError = aiError,
                        pendingDraft = pendingDraft,
                        codeFontSizeSp = codeFontSizeSp,
                        onSelectAiMode = { viewModel.setAiMode(it) },
                        onConsumeDraft = { viewModel.consumePendingChatDraft() },
                        onSendMessage = { prompt, bmp -> viewModel.sendMessage(prompt, bmp, appLanguage) },
                        onStopGeneration = { viewModel.stopGeneration() },
                        onRegenerateLast = { viewModel.regenerateLastReply(appLanguage) },
                        onSelectSession = { viewModel.selectSession(it) },
                        onNewChat = { viewModel.startNewChat() },
                        onRenameSession = { id, title -> viewModel.renameSession(id, title) },
                        onDeleteSession = { viewModel.deleteSession(it) },
                        onDismissError = { viewModel.clearAiError() },
                        onSaveCodeToSnippet = { lang, code ->
                            quickSaveDraft = QuickSaveSnippetDraft(
                                title = "AI ${lang.uppercase()} Code",
                                language = lang,
                                code = code
                            )
                        },
                        onPreviewCode = { lang, code ->
                            viewModel.openCodeInPlayground(lang, code)
                            currentTab = StudioTab.PLAYGROUND
                        },
                        unsavedMessages = unsavedMessages,
                        onRetryLast = { viewModel.retryLastFailedPrompt(appLanguage) },
                        onShowMessage = { msg -> viewModel.showFeedback(msg) },
                        onOpenStudio = openStudioFromCompact,
                        onOpenProgramsHub = { showProgramsHub = true }
                    )

                    StudioTab.PLAYGROUND -> PlaygroundScreen(
                        incomingDraft = pendingPlaygroundDraft,
                        codeFontSizeSp = codeFontSizeSp,
                        onConsumeDraft = { viewModel.consumePlaygroundDraft() },
                        onSaveSnippet = { title, lang, code ->
                            quickSaveDraft = QuickSaveSnippetDraft(title, lang, code)
                        },
                        onAskAiToImprove = { prompt ->
                            viewModel.queuePromptForChat(prompt)
                            currentTab = StudioTab.CHAT
                        },
                        onShowMessage = { msg -> viewModel.showFeedback(msg) }
                    )

                    StudioTab.ARENA -> ArenaScreen(
                        arenaMode = arenaMode,
                        selectedTopic = arenaTopic,
                        selectedDifficulty = arenaDifficulty,
                        quizState = quizState,
                        currentQuestionIndex = quizIndex,
                        selectedAnswers = quizAnswers,
                        quizFinished = quizFinished,
                        challengeState = challengeState,
                        userSolutionCode = challengeCode,
                        evaluationState = evaluationState,
                        codeFontSizeSp = codeFontSizeSp,
                        onSelectMode = { arenaViewModel.setArenaMode(it) },
                        onSelectTopic = { arenaViewModel.setTopic(it) },
                        onSelectDifficulty = { arenaViewModel.setDifficulty(it) },
                        onGenerateQuiz = { arenaViewModel.generateQuiz(appLanguage) },
                        onSelectAnswer = { qIdx, oIdx -> arenaViewModel.selectAnswer(qIdx, oIdx) },
                        onNextQuestion = { arenaViewModel.nextQuestion() },
                        onRestartQuiz = { arenaViewModel.restartCurrentQuiz() },
                        onGenerateChallenge = { arenaViewModel.generateChallenge(appLanguage) },
                        onUpdateSolutionCode = { arenaViewModel.updateUserCode(it) },
                        onEvaluateSolution = { arenaViewModel.evaluateSolution(appLanguage) },
                        onSaveSnippet = { title, lang, code ->
                            quickSaveDraft = QuickSaveSnippetDraft(title, lang, code)
                        },
                        onAskAi = { prompt ->
                            viewModel.queuePromptForChat(prompt)
                            currentTab = StudioTab.CHAT
                        },
                        onOpenStudio = openStudioFromCompact
                    )

                    StudioTab.GUIDE -> GuideScreen(
                        progressState = guideProgressState,
                        codeFontSizeSp = codeFontSizeSp,
                        onToggleStep = { key, completed, exists ->
                            viewModel.toggleGuideStep(key, completed, exists)
                        },
                        onSaveStepNote = { key, completed, exists, note ->
                            viewModel.saveGuideStepNote(key, completed, exists, note)
                        },
                        onAskAiAboutStep = { prompt ->
                            viewModel.queuePromptForChat(prompt)
                            currentTab = StudioTab.CHAT
                        },
                        onSaveCodeToSnippet = { title, lang, code ->
                            quickSaveDraft = QuickSaveSnippetDraft(
                                title = title,
                                language = lang,
                                code = code
                            )
                        }
                    )

                    StudioTab.SNIPPETS -> SnippetsScreen(
                        snippetsState = snippetsState,
                        codeFontSizeSp = codeFontSizeSp,
                        onSaveSnippet = { id, title, lang, code, desc, fav ->
                            viewModel.saveSnippet(id, title, lang, code, desc, fav)
                        },
                        onToggleFavorite = { viewModel.toggleSnippetFavorite(it) },
                        onDeleteSnippet = { viewModel.deleteSnippet(it) },
                        onAiAction = { prompt ->
                            viewModel.queuePromptForChat(prompt)
                            currentTab = StudioTab.CHAT
                        },
                        onPreviewCode = { lang, code ->
                            viewModel.openCodeInPlayground(lang, code)
                            currentTab = StudioTab.PLAYGROUND
                        }
                    )

                    StudioTab.STUDIO -> StudioScreen(
                        userDisplayName = userDisplayName,
                        userEmail = userEmail,
                        sessionCount = sessionsCount,
                        snippetCount = snippetsCount,
                        completedStepsCount = completedStepsCount,
                        totalStepsCount = GuideCatalog.steps.size,
                        appLanguage = appLanguage,
                        themeMode = themeMode,
                        codeFontSizeSp = codeFontSizeSp,
                        onLanguageChange = onLanguageChange,
                        onThemeModeChange = onThemeModeChange,
                        onCodeFontSizeChange = onCodeFontSizeChange,
                        onSignOut = {
                            signOut(credentialManager = credentialManager, scope = scope)
                        },
                        onBack = if (!useNavigationRail) {
                            { currentTab = previousTabBeforeStudio }
                        } else null,
                        onOpenProgramsHub = { showProgramsHub = true }
                    )
                }

                if (showProgramsHub) {
                    ProgramsHubHost(
                        sessionsCount = sessionsCount,
                        snippets = allSnippetsList,
                        completedStepsCount = completedStepsCount,
                        totalStepsCount = GuideCatalog.steps.size,
                        activeMessages = activeMessagesList,
                        onAskAi = { prompt ->
                            viewModel.queuePromptForChat(prompt)
                            showProgramsHub = false
                            currentTab = StudioTab.CHAT
                        },
                        onShowMessage = { msg -> viewModel.showFeedback(msg) },
                        onExportActiveChat = {
                            if (activeMessagesList.isEmpty()) {
                                viewModel.showFeedback(
                                    if (appLanguage == AppLanguage.BN) "এক্সপোর্ট করার মতো কোনো মেসেজ নেই।" else "No messages to export yet."
                                )
                            } else {
                                exportChatLauncher.launch("coding-studio-chat.md")
                            }
                        },
                        onExitHub = { showProgramsHub = false }
                    )
                }
            }
        }

        if (useNavigationRail) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        StudioTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val label = pickText(appLanguage, tab.labelBn, tab.labelEn)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                    mainContent(Modifier.weight(1f))
                }
            }
        } else {
            val phoneTabs = remember {
                listOf(
                    StudioTab.CHAT,
                    StudioTab.PLAYGROUND,
                    StudioTab.ARENA,
                    StudioTab.GUIDE,
                    StudioTab.SNIPPETS
                )
            }
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (currentTab != StudioTab.STUDIO) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            phoneTabs.forEach { tab ->
                                val selected = currentTab == tab
                                val label = pickText(appLanguage, tab.labelBn, tab.labelEn)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                mainContent(
                    Modifier
                        .statusBarsPadding()
                        .padding(innerPadding)
                )
            }
        }
    }

    quickSaveDraft?.let { draft ->
        SnippetEditorDialog(
            prefillTitle = draft.title,
            prefillLanguage = draft.language,
            prefillCode = draft.code,
            onDismiss = { quickSaveDraft = null },
            onSave = { title, lang, code, desc, fav ->
                viewModel.saveSnippet(
                    snippetId = null,
                    title = title,
                    language = lang,
                    code = code,
                    description = desc,
                    favorite = fav
                )
                quickSaveDraft = null
            }
        )
    }
}
