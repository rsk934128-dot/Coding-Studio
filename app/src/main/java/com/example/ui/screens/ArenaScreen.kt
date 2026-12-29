package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.data.ARENA_TOPICS
import com.example.data.AppLanguage
import com.example.data.ArenaMode
import com.example.data.ChallengeEvaluation
import com.example.data.CodingChallenge
import com.example.data.QuizDifficulty
import com.example.data.QuizQuestion
import com.example.data.UiState
import com.example.ui.components.CodeBlockCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioTheme

@Composable
fun ArenaScreen(
    arenaMode: ArenaMode,
    selectedTopic: String,
    selectedDifficulty: QuizDifficulty,
    quizState: UiState<List<QuizQuestion>>?,
    currentQuestionIndex: Int,
    selectedAnswers: Map<Int, Int>,
    quizFinished: Boolean,
    challengeState: UiState<CodingChallenge>?,
    userSolutionCode: String,
    evaluationState: UiState<ChallengeEvaluation>?,
    codeFontSizeSp: Int,
    onSelectMode: (ArenaMode) -> Unit,
    onSelectTopic: (String) -> Unit,
    onSelectDifficulty: (QuizDifficulty) -> Unit,
    onGenerateQuiz: () -> Unit,
    onSelectAnswer: (Int, Int) -> Unit,
    onNextQuestion: () -> Unit,
    onRestartQuiz: () -> Unit,
    onGenerateChallenge: () -> Unit,
    onUpdateSolutionCode: (String) -> Unit,
    onEvaluateSolution: () -> Unit,
    onSaveSnippet: (title: String, language: String, code: String) -> Unit,
    onAskAi: (String) -> Unit,
    onOpenStudio: (() -> Unit)? = null
) {
    val appLanguage = LocalAppLanguage.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.5.dp, StudioTheme.colors.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("AI কুইজ ও চ্যালেঞ্জ", "AI Arena"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = tr(
                                "ইন্টারেক্টিভ কুইজ ও কোডিং প্র্যাকটিস",
                                "Interactive coding quizzes & AI-graded challenges"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioTheme.colors.mutedText
                        )
                    }
                    if (onOpenStudio != null) {
                        IconButton(
                            onClick = onOpenStudio,
                            modifier = Modifier.testTag("arena_open_studio_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = tr("স্টুডিও ও সেটিংস", "Studio & Settings"),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ArenaMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = arenaMode == mode,
                            onClick = { onSelectMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index, ArenaMode.entries.size),
                            icon = {
                                Icon(
                                    imageVector = if (mode == ArenaMode.QUIZ) Icons.Rounded.Psychology else Icons.Rounded.Terminal,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("arena_mode_${mode.name.lowercase()}")
                        ) {
                            Text(if (appLanguage == AppLanguage.BN) mode.labelBn else mode.labelEn)
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Controls Card (Topic + Difficulty + Generate)
            item(key = "arena_controls") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr("টপিক নির্বাচন করুন", "Choose Topic"),
                            style = MaterialTheme.typography.labelLarge
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ARENA_TOPICS) { topic ->
                                FilterChip(
                                    selected = selectedTopic == topic,
                                    onClick = { onSelectTopic(topic) },
                                    label = { Text(topic, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.testTag("arena_topic_${topic.lowercase().replace(' ', '_')}")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuizDifficulty.entries.forEach { diff ->
                                FilterChip(
                                    selected = selectedDifficulty == diff,
                                    onClick = { onSelectDifficulty(diff) },
                                    label = {
                                        Text(
                                            text = if (appLanguage == AppLanguage.BN) diff.labelBn else diff.labelEn,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    modifier = Modifier.testTag("arena_diff_${diff.name.lowercase()}")
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (arenaMode == ArenaMode.QUIZ) onGenerateQuiz() else onGenerateChallenge()
                            },
                            enabled = (arenaMode == ArenaMode.QUIZ && quizState !is UiState.Loading) ||
                                (arenaMode == ArenaMode.CHALLENGE && challengeState !is UiState.Loading),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("arena_generate_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (arenaMode == ArenaMode.QUIZ) {
                                    tr("নতুন AI কুইজ তৈরি করুন", "Generate 5-Question Quiz")
                                } else {
                                    tr("নতুন কোডিং চ্যালেঞ্জ তৈরি করুন", "Generate Coding Challenge")
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            if (arenaMode == ArenaMode.QUIZ) {
                item(key = "quiz_body") {
                    QuizSection(
                        quizState = quizState,
                        currentIndex = currentQuestionIndex,
                        selectedAnswers = selectedAnswers,
                        quizFinished = quizFinished,
                        codeFontSizeSp = codeFontSizeSp,
                        onSelectAnswer = onSelectAnswer,
                        onNextQuestion = onNextQuestion,
                        onRestart = onRestartQuiz,
                        onRetry = onGenerateQuiz,
                        onAskAi = onAskAi
                    )
                }
            } else {
                item(key = "challenge_body") {
                    ChallengeSection(
                        challengeState = challengeState,
                        userCode = userSolutionCode,
                        evaluationState = evaluationState,
                        codeFontSizeSp = codeFontSizeSp,
                        onCodeChange = onUpdateSolutionCode,
                        onSubmit = onEvaluateSolution,
                        onRetry = onGenerateChallenge,
                        onSaveSnippet = onSaveSnippet,
                        onAskAi = onAskAi
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun QuizSection(
    quizState: UiState<List<QuizQuestion>>?,
    currentIndex: Int,
    selectedAnswers: Map<Int, Int>,
    quizFinished: Boolean,
    codeFontSizeSp: Int,
    onSelectAnswer: (Int, Int) -> Unit,
    onNextQuestion: () -> Unit,
    onRestart: () -> Unit,
    onRetry: () -> Unit,
    onAskAi: (String) -> Unit
) {
    when (quizState) {
        null -> ArenaPlaceholderCard(
            title = tr("জ্ঞান যাচাই করতে প্রস্তুত?", "Ready to test your skills?"),
            subtitle = tr(
                "একটি টপিক ও লেভেল বেছে নিয়ে উপরের বাটনে ট্যাপ করুন—Gemini সঙ্গে সঙ্গে ৫টি প্রশ্নের কুইজ তৈরি করবে।",
                "Pick a topic and difficulty above, then tap Generate to create a tailored 5-question coding quiz."
            )
        )
        is UiState.Loading -> ArenaLoadingCard(
            label = tr("AI কুইজ তৈরি হচ্ছে...", "Generating your coding quiz...")
        )
        is UiState.Error -> ArenaErrorCard(message = quizState.message, onRetry = onRetry)
        is UiState.Success -> {
            val questions = quizState.data
            if (quizFinished) {
                val score = questions.indices.count { selectedAnswers[it] == questions[it].correctIndex }
                val percent = if (questions.isNotEmpty()) (score * 100) / questions.size else 0
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, StudioTheme.colors.accentEmerald.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(StudioTheme.colors.accentEmerald.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = StudioTheme.colors.accentEmerald,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Text(
                            text = tr("কুইজ সম্পন্ন!", "Quiz Complete!"),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "$score / ${questions.size} ($percent%)",
                            style = MaterialTheme.typography.headlineMedium,
                            color = StudioTheme.colors.accentCyan
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRestart,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("আবার দিন", "Retake"))
                            }
                            Button(
                                onClick = onRetry,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("নতুন কুইজ", "New Quiz"))
                            }
                        }
                    }
                }
            } else {
                val safeIdx = currentIndex.coerceIn(0, questions.lastIndex)
                val question = questions[safeIdx]
                val chosenOption = selectedAnswers[safeIdx]
                val answered = chosenOption != null
                val progress = (safeIdx + 1).toFloat() / questions.size

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr("প্রশ্ন ${safeIdx + 1}/${questions.size}", "Question ${safeIdx + 1} of ${questions.size}"),
                                style = MaterialTheme.typography.labelLarge,
                                color = StudioTheme.colors.accentCyan,
                                modifier = Modifier.weight(1f)
                            )
                            val correctSoFar = questions.indices.count {
                                selectedAnswers.containsKey(it) && selectedAnswers[it] == questions[it].correctIndex
                            }
                            Text(
                                text = tr("স্কোর: $correctSoFar", "Score: $correctSoFar"),
                                style = MaterialTheme.typography.labelMedium,
                                color = StudioTheme.colors.accentEmerald
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            color = StudioTheme.colors.accentCyan,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            strokeCap = StrokeCap.Round
                        )

                        Text(
                            text = question.question,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (question.codeSnippet.isNotBlank()) {
                            CodeBlockCard(
                                language = question.codeLanguage.ifBlank { "code" },
                                code = question.codeSnippet,
                                fontSizeSp = codeFontSizeSp,
                                showLineNumbers = false
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            question.options.forEachIndexed { optIdx, optionText ->
                                val isCorrectOpt = optIdx == question.correctIndex
                                val isSelected = chosenOption == optIdx
                                val borderColor = when {
                                    answered && isCorrectOpt -> StudioTheme.colors.accentEmerald
                                    answered && isSelected && !isCorrectOpt -> MaterialTheme.colorScheme.error
                                    else -> StudioTheme.colors.subtleBorder
                                }
                                val bgColor = when {
                                    answered && isCorrectOpt -> StudioTheme.colors.accentEmerald.copy(alpha = 0.14f)
                                    answered && isSelected && !isCorrectOpt -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = bgColor,
                                    border = BorderStroke(1.2.dp, borderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !answered) { onSelectAnswer(safeIdx, optIdx) }
                                        .testTag("quiz_option_${safeIdx}_$optIdx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${('A' + optIdx)}.",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = StudioTheme.colors.accentCyan,
                                            modifier = Modifier.padding(end = 10.dp)
                                        )
                                        Text(
                                            text = optionText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (answered && isCorrectOpt) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = StudioTheme.colors.accentEmerald,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else if (answered && isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Cancel,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = answered) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (chosenOption == question.correctIndex) {
                                            tr("সঠিক উত্তর!", "Correct!")
                                        } else {
                                            tr("ভুল উত্তর — ব্যাখ্যা দেখুন:", "Not quite — Explanation:")
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (chosenOption == question.correctIndex) StudioTheme.colors.accentEmerald else StudioTheme.colors.accentAmber
                                    )
                                    Text(
                                        text = question.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                onAskAi("Explain this quiz question in deeper detail:\n${question.question}\n${question.codeSnippet}")
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text(tr("গভীরে জানুন", "Ask AI"))
                                        }
                                        Button(
                                            onClick = onNextQuestion,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("quiz_next_button")
                                        ) {
                                            Text(
                                                if (safeIdx < questions.lastIndex) tr("পরবর্তী প্রশ্ন", "Next Question")
                                                else tr("ফলাফল দেখুন", "View Score")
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
    }
}

@Composable
private fun ChallengeSection(
    challengeState: UiState<CodingChallenge>?,
    userCode: String,
    evaluationState: UiState<ChallengeEvaluation>?,
    codeFontSizeSp: Int,
    onCodeChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onRetry: () -> Unit,
    onSaveSnippet: (String, String, String) -> Unit,
    onAskAi: (String) -> Unit
) {
    var showHints by remember { mutableStateOf(false) }

    when (challengeState) {
        null -> ArenaPlaceholderCard(
            title = tr("হাতে-কলমে কোডিং চ্যালেঞ্জ", "Hands-On Coding Challenge"),
            subtitle = tr(
                "একটি বাস্তব কোডিং সমস্যা পান, সমাধান লিখুন এবং AI দিয়ে সাথে সাথে স্কোর ও রিভিউ নিন।",
                "Generate a real coding problem, write your solution, and get instant AI scoring and code review."
            )
        )
        is UiState.Loading -> ArenaLoadingCard(
            label = tr("কোডিং চ্যালেঞ্জ তৈরি হচ্ছে...", "Crafting a coding challenge...")
        )
        is UiState.Error -> ArenaErrorCard(message = challengeState.message, onRetry = onRetry)
        is UiState.Success -> {
            val challenge = challengeState.data
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, StudioTheme.colors.accentCyan.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = challenge.title,
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${challenge.language.uppercase()} • ${challenge.difficulty}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = challenge.description,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        if (challenge.examples.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = StudioTheme.colors.codeSurface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = tr("উদাহরণ", "Examples"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StudioTheme.colors.accentCyan
                                    )
                                    challenge.examples.forEach { ex ->
                                        Text(
                                            text = ex,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 12.sp,
                                            color = StudioTheme.colors.codeText
                                        )
                                    }
                                }
                            }
                        }

                        if (challenge.hints.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { showHints = !showHints },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Outlined.Lightbulb, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (showHints) tr("হিন্ট লুকান", "Hide Hints") else tr("হিন্ট দেখুন", "Show Hints"))
                            }
                            AnimatedVisibility(visible = showHints) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    challenge.hints.forEachIndexed { idx, hint ->
                                        Text(
                                            text = "${idx + 1}. $hint",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StudioTheme.colors.accentAmber
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Solution Editor Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = StudioTheme.colors.codeSurface,
                    border = BorderStroke(1.dp, StudioTheme.colors.codeBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = tr("আপনার সমাধান লিখুন", "Your Solution"),
                            style = MaterialTheme.typography.labelLarge,
                            color = StudioTheme.colors.accentCyan
                        )
                        OutlinedTextField(
                            value = userCode,
                            onValueChange = onCodeChange,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = codeFontSizeSp.sp,
                                lineHeight = (codeFontSizeSp + 7).sp,
                                color = StudioTheme.colors.codeText
                            ),
                            minLines = 8,
                            maxLines = 18,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = StudioTheme.colors.accentCyan,
                                unfocusedBorderColor = StudioTheme.colors.codeBorder,
                                focusedContainerColor = StudioTheme.colors.codeSurface,
                                unfocusedContainerColor = StudioTheme.colors.codeSurface
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("challenge_code_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onAskAi("Help me debug or approach this challenge:\n${challenge.title}\n${challenge.description}\n\n```${challenge.language}\n$userCode\n```")
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(tr("সাহায্য", "Ask AI"))
                            }
                            Button(
                                onClick = onSubmit,
                                enabled = userCode.isNotBlank() && evaluationState !is UiState.Loading,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StudioTheme.colors.accentEmerald,
                                    contentColor = Color(0xFF022C22)
                                ),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("challenge_submit_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("AI দিয়ে যাচাই করুন", "Check with AI"))
                            }
                        }
                    }
                }

                when (evaluationState) {
                    is UiState.Loading -> ArenaLoadingCard(label = tr("আপনার কোড মূল্যায়ন হচ্ছে...", "Evaluating your solution..."))
                    is UiState.Error -> ArenaErrorCard(message = evaluationState.message, onRetry = onSubmit)
                    is UiState.Success -> {
                        val eval = evaluationState.data
                        val accent = if (eval.passed) StudioTheme.colors.accentEmerald else StudioTheme.colors.accentAmber
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (eval.passed) Icons.Rounded.CheckCircle else Icons.Outlined.Lightbulb,
                                        contentDescription = null,
                                        tint = accent
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (eval.passed) tr("সমাধান সঠিক!", "Challenge Passed!") else tr("আরও একটু উন্নতি দরকার", "Keep Iterating"),
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${eval.score}/100",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = accent
                                    )
                                }
                                Text(text = eval.feedback, style = MaterialTheme.typography.bodyMedium)
                                if (eval.improvedCode.isNotBlank()) {
                                    CodeBlockCard(
                                        language = challenge.language,
                                        code = eval.improvedCode,
                                        fontSizeSp = codeFontSizeSp,
                                        onSaveSnippet = {
                                            onSaveSnippet(challenge.title, challenge.language, eval.improvedCode)
                                        }
                                    )
                                }
                            }
                        }
                    }
                    null -> Unit
                }
            }
        }
    }
}

@Composable
private fun ArenaPlaceholderCard(title: String, subtitle: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = StudioTheme.colors.accentCyan,
                modifier = Modifier.size(36.dp)
            )
            Text(text = title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = StudioTheme.colors.mutedText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ArenaLoadingCard(label: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ArenaErrorCard(message: String, onRetry: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            OutlinedButton(onClick = onRetry, modifier = Modifier.height(48.dp)) {
                Text(tr("আবার চেষ্টা করুন", "Retry"))
            }
        }
    }
}
