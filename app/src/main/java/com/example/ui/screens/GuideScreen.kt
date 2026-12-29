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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.data.AppLanguage
import com.example.data.GuideCatalog
import com.example.data.GuideProgress
import com.example.data.GuideStep
import com.example.data.UiState
import com.example.ui.components.CodeBlockCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioTheme

@Composable
fun GuideScreen(
    progressState: UiState<Map<String, GuideProgress>>,
    codeFontSizeSp: Int,
    onToggleStep: (stepKey: String, currentlyCompleted: Boolean, existsInDb: Boolean) -> Unit,
    onSaveStepNote: (stepKey: String, currentlyCompleted: Boolean, existsInDb: Boolean, note: String) -> Unit,
    onAskAiAboutStep: (String) -> Unit,
    onSaveCodeToSnippet: (title: String, language: String, code: String) -> Unit
) {
    val appLanguage = LocalAppLanguage.current
    val steps = remember { GuideCatalog.steps }
    var expandedStepKey by remember { mutableStateOf<String?>(steps.first().stepKey) }
    val progressMap = (progressState as? UiState.Success)?.data.orEmpty()
    val completedCount = steps.count { progressMap[it.stepKey]?.completed == true }
    val fraction = if (steps.isNotEmpty()) completedCount.toFloat() / steps.size else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.5.dp, StudioTheme.colors.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Text(
                    text = tr("বিল্ড গাইড ও আর্কিটেকচার", "Build Guide & Architecture"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = tr(
                        "স্ক্র্যাচ থেকে AI Assistant & Coding Studio তৈরির ৬টি ধাপ",
                        "6-step roadmap to build your own AI Assistant & Coding Studio"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioTheme.colors.mutedText
                )
            }
        }

        if (progressState is UiState.Loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "progress_summary") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, StudioTheme.colors.accentCyan.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr("আপনার প্রোগ্রেস", "Your Progress"),
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$completedCount / ${steps.size} ${tr("সম্পন্ন", "done")}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StudioTheme.colors.accentEmerald
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = StudioTheme.colors.accentEmerald,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }

                if (progressState is UiState.Error) {
                    item(key = "progress_error") {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = progressState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                items(items = steps, key = { it.stepKey }) { step ->
                    val record = progressMap[step.stepKey]
                    val isCompleted = record?.completed == true
                    val isExpanded = expandedStepKey == step.stepKey
                    GuideStepCard(
                        step = step,
                        isCompleted = isCompleted,
                        savedNote = record?.notes.orEmpty(),
                        isExpanded = isExpanded,
                        codeFontSizeSp = codeFontSizeSp,
                        onToggleExpand = {
                            expandedStepKey = if (isExpanded) null else step.stepKey
                        },
                        onToggleComplete = {
                            onToggleStep(step.stepKey, isCompleted, record != null)
                        },
                        onSaveNote = { newNote ->
                            onSaveStepNote(step.stepKey, isCompleted, record != null, newNote)
                        },
                        onAskAi = {
                            onAskAiAboutStep(
                                if (appLanguage == AppLanguage.BN) step.aiPromptSuggestionBn else step.aiPromptSuggestionEn
                            )
                        },
                        onSaveSnippet = {
                            onSaveCodeToSnippet(
                                if (appLanguage == AppLanguage.BN) step.titleBn else step.titleEn,
                                step.codeLanguage,
                                step.codeSample
                            )
                        }
                    )
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun GuideStepCard(
    step: GuideStep,
    isCompleted: Boolean,
    savedNote: String,
    isExpanded: Boolean,
    codeFontSizeSp: Int,
    onToggleExpand: () -> Unit,
    onToggleComplete: () -> Unit,
    onSaveNote: (String) -> Unit,
    onAskAi: () -> Unit,
    onSaveSnippet: () -> Unit
) {
    val appLanguage = LocalAppLanguage.current
    val stepNumber = if (appLanguage == AppLanguage.BN) step.stepNumberBn else step.stepNumberEn
    val stepTitle = if (appLanguage == AppLanguage.BN) step.titleBn else step.titleEn
    val stepSubtitle = if (appLanguage == AppLanguage.BN) step.subtitleBn else step.subtitleEn
    val stepSummary = if (appLanguage == AppLanguage.BN) step.summaryBn else step.summaryEn
    val stepHighlights = if (appLanguage == AppLanguage.BN) step.highlightsBn else step.highlightsEn
    var noteDraft by remember(savedNote, step.stepKey) { mutableStateOf(savedNote) }
    val hasNoteChanges = noteDraft.trim() != savedNote.trim()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (isCompleted) StudioTheme.colors.accentEmerald.copy(alpha = 0.45f)
            else StudioTheme.colors.subtleBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.testTag("guide_check_${step.stepKey}")
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Outlined.Circle,
                        contentDescription = if (isCompleted) tr("সম্পন্ন হয়েছে", "Completed") else tr("সম্পন্ন হিসেবে চিহ্নিত করুন", "Mark complete"),
                        tint = if (isCompleted) StudioTheme.colors.accentEmerald else StudioTheme.colors.mutedText,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stepNumber,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stepTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (savedNote.isNotBlank()) "📝 $stepSubtitle" else stepSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioTheme.colors.mutedText
                    )
                }

                IconButton(onClick = onToggleExpand) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (isExpanded) tr("সংকুচিত করুন", "Collapse") else tr("বিস্তারিত দেখুন", "Expand"),
                        tint = StudioTheme.colors.mutedText
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stepSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        stepHighlights.forEach { bullet ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = StudioTheme.colors.accentCyan,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = bullet,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioTheme.colors.mutedText
                                )
                            }
                        }
                    }

                    CodeBlockCard(
                        language = step.codeLanguage,
                        code = step.codeSample,
                        fontSizeSp = codeFontSizeSp,
                        onSaveSnippet = onSaveSnippet,
                        copyTestTag = "guide_copy_${step.stepKey}",
                        saveTestTag = "guide_save_${step.stepKey}"
                    )

                    // Editable Personal Notes synced to Firestore
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr("ব্যক্তিগত নোট (ক্লাউড-সিঙ্কড)", "Personal Notes (Cloud Synced)"),
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${noteDraft.length}/1000",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StudioTheme.colors.mutedText
                                )
                            }
                            OutlinedTextField(
                                value = noteDraft,
                                onValueChange = { if (it.length <= 1000) noteDraft = it },
                                placeholder = {
                                    Text(
                                        tr(
                                            "আপনার সিদ্ধান্ত, লিংক বা টেক-নোট লিখে রাখুন...",
                                            "Save your architecture notes, links, or reminders..."
                                        )
                                    )
                                },
                                minLines = 2,
                                maxLines = 5,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("guide_note_input_${step.stepKey}")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                FilledTonalButton(
                                    onClick = { onSaveNote(noteDraft) },
                                    enabled = hasNoteChanges,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("guide_save_note_${step.stepKey}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Save,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("নোট সেভ", "Save Note"))
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onAskAi,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StudioTheme.colors.accentCyan.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = StudioTheme.colors.accentCyan
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("guide_ask_ai_${step.stepKey}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tr("এই ধাপ নিয়ে AI-কে জিজ্ঞাসা করুন", "Ask AI about this step"),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
