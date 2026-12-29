package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CodeOff
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.data.AppLanguage
import com.example.data.CodeSnippet
import com.example.data.SNIPPET_LANGUAGES
import com.example.data.UiState
import com.example.ui.components.CodeBlockCard
import com.example.ui.components.isPreviewableWebLanguage
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioTheme

private enum class SnippetSort(val labelBn: String, val labelEn: String) {
    NEWEST("নতুন", "Newest"),
    FAVORITES("প্রিয় আগে", "Favorites"),
    TITLE_AZ("A-Z", "A-Z")
}

private val CONVERT_TARGET_LANGUAGES = listOf(
    "Kotlin", "Python", "JavaScript", "TypeScript", "Java", "C++", "Go", "Rust"
)

@Composable
fun SnippetsScreen(
    snippetsState: UiState<List<CodeSnippet>>,
    codeFontSizeSp: Int,
    onSaveSnippet: (id: String?, title: String, language: String, code: String, description: String, favorite: Boolean) -> Unit,
    onToggleFavorite: (CodeSnippet) -> Unit,
    onDeleteSnippet: (String) -> Unit,
    onAiAction: (prompt: String) -> Unit,
    onPreviewCode: (language: String, code: String) -> Unit
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf("all") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var sortMode by remember { mutableStateOf(SnippetSort.NEWEST) }

    var showEditor by remember { mutableStateOf(false) }
    var editingSnippet by remember { mutableStateOf<CodeSnippet?>(null) }
    var duplicateSource by remember { mutableStateOf<CodeSnippet?>(null) }
    var convertTarget by remember { mutableStateOf<CodeSnippet?>(null) }

    val allSnippets = (snippetsState as? UiState.Success)?.data.orEmpty()
    val filteredSnippets = remember(allSnippets, searchQuery, selectedLang, favoritesOnly, sortMode) {
        val base = allSnippets.filter { snip ->
            val matchesLang = selectedLang == "all" || snip.language.equals(selectedLang, ignoreCase = true)
            val matchesFav = !favoritesOnly || snip.favorite
            val matchesQuery = searchQuery.isBlank() ||
                snip.title.contains(searchQuery, ignoreCase = true) ||
                snip.code.contains(searchQuery, ignoreCase = true) ||
                snip.description.contains(searchQuery, ignoreCase = true)
            matchesLang && matchesFav && matchesQuery
        }
        when (sortMode) {
            SnippetSort.NEWEST -> base
            SnippetSort.FAVORITES -> base.sortedWith(
                compareByDescending<CodeSnippet> { it.favorite }.thenByDescending { it.updatedAt?.seconds ?: 0L }
            )
            SnippetSort.TITLE_AZ -> base.sortedBy { it.title.lowercase() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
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
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = tr("কোড স্নিপেট লাইব্রেরি", "Code Snippet Library"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(tr("স্নিপেট খুঁজুন...", "Search snippets...")) },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("snippet_search_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SnippetSort.entries) { mode ->
                            FilterChip(
                                selected = sortMode == mode,
                                onClick = { sortMode = mode },
                                label = { Text(if (appLanguage == AppLanguage.BN) mode.labelBn else mode.labelEn) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.testTag("snippet_sort_${mode.name.lowercase()}")
                            )
                        }
                        item {
                            FilterChip(
                                selected = favoritesOnly,
                                onClick = { favoritesOnly = !favoritesOnly },
                                label = { Text(tr("প্রিয়", "Favorites")) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (favoritesOnly) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            )
                        }
                        items(SNIPPET_LANGUAGES) { (key, label) ->
                            FilterChip(
                                selected = selectedLang == key,
                                onClick = { selectedLang = key },
                                label = { Text(if (key == "all") tr("সব", "All") else label) }
                            )
                        }
                    }
                }
            }

            when {
                snippetsState is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                snippetsState is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = snippetsState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                filteredSnippets.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CodeOff,
                            contentDescription = null,
                            tint = StudioTheme.colors.mutedText,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (allSnippets.isEmpty()) {
                                tr("কোনো কোড স্নিপেট সেভ করা নেই", "No saved code snippets yet")
                            } else {
                                tr("ফিল্টারে কোনো স্নিপেট পাওয়া যায়নি", "No snippets match your filters")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = tr(
                                "নিচের + বাটনে ট্যাপ করুন অথবা AI চ্যাটের যেকোনো কোড ব্লক থেকে এক ট্যাপে সংরক্ষণ করুন।",
                                "Tap + below or save any code block directly from AI Chat."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioTheme.colors.mutedText,
                            textAlign = TextAlign.Center
                        )
                        if (allSnippets.isEmpty()) {
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = {
                                    editingSnippet = null
                                    duplicateSource = null
                                    showEditor = true
                                },
                                modifier = Modifier.testTag("empty_add_snippet_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("প্রথম স্নিপেট যোগ করুন", "Add first snippet"))
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = filteredSnippets, key = { it.id }) { snippet ->
                            SnippetCard(
                                snippet = snippet,
                                codeFontSizeSp = codeFontSizeSp,
                                onToggleFavorite = { onToggleFavorite(snippet) },
                                onEdit = {
                                    editingSnippet = snippet
                                    duplicateSource = null
                                    showEditor = true
                                },
                                onDuplicate = {
                                    editingSnippet = null
                                    duplicateSource = snippet
                                    showEditor = true
                                },
                                onShare = {
                                    val notesLine = if (snippet.description.isNotBlank()) "${snippet.description}\n\n" else ""
                                    val formatted = "# ${snippet.title}\n${notesLine}```${snippet.language}\n${snippet.code}\n```"
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, snippet.title)
                                        putExtra(Intent.EXTRA_TEXT, formatted)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Snippet"))
                                },
                                onDelete = { onDeleteSnippet(snippet.id) },
                                onExplain = {
                                    onAiAction(
                                        if (appLanguage == AppLanguage.BN) {
                                            "নিচের ${snippet.language} কোডটি বাংলায় সহজভাবে ব্যাখ্যা করো:\n\n```${snippet.language}\n${snippet.code}\n```"
                                        } else {
                                            "Explain this ${snippet.language} code clearly step by step:\n\n```${snippet.language}\n${snippet.code}\n```"
                                        }
                                    )
                                },
                                onOptimize = {
                                    onAiAction(
                                        if (appLanguage == AppLanguage.BN) {
                                            "নিচের ${snippet.language} কোডটি আরও ক্লিন, দ্রুত ও বাগ-মুক্ত করার জন্য রিফ্যাক্টর ও অপ্টিমাইজ করো:\n\n```${snippet.language}\n${snippet.code}\n```"
                                        } else {
                                            "Refactor and optimize this ${snippet.language} code for clarity, performance, and edge-case safety:\n\n```${snippet.language}\n${snippet.code}\n```"
                                        }
                                    )
                                },
                                onConvert = { convertTarget = snippet },
                                onPreviewCode = if (isPreviewableWebLanguage(snippet.language)) {
                                    { onPreviewCode(snippet.language, snippet.code) }
                                } else null
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingSnippet = null
                duplicateSource = null
                showEditor = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_snippet_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = tr("নতুন স্নিপেট যোগ করুন", "Add snippet"))
        }
    }

    if (showEditor) {
        SnippetEditorDialog(
            initial = editingSnippet,
            prefillTitle = duplicateSource?.let { "${it.title} (Copy)" }.orEmpty(),
            prefillLanguage = duplicateSource?.language ?: "kotlin",
            prefillCode = duplicateSource?.code.orEmpty(),
            prefillDescription = duplicateSource?.description.orEmpty(),
            onDismiss = {
                showEditor = false
                duplicateSource = null
            },
            onSave = { title, language, code, description, favorite ->
                onSaveSnippet(editingSnippet?.id, title, language, code, description, favorite)
                showEditor = false
                duplicateSource = null
            }
        )
    }

    convertTarget?.let { snippet ->
        ConvertLanguageDialog(
            sourceLanguage = snippet.language,
            onDismiss = { convertTarget = null },
            onSelectTarget = { targetLang ->
                convertTarget = null
                onAiAction(
                    if (appLanguage == AppLanguage.BN) {
                        "নিচের ${snippet.language} কোডটি $targetLang ভাষায় সঠিকভাবে কনভার্ট করো এবং গুরুত্বপূর্ণ পার্থক্যগুলো সংক্ষেপে বলো:\n\n```${snippet.language}\n${snippet.code}\n```"
                    } else {
                        "Convert this ${snippet.language} code into idiomatic $targetLang and briefly note key differences:\n\n```${snippet.language}\n${snippet.code}\n```"
                    }
                )
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SnippetCard(
    snippet: CodeSnippet,
    codeFontSizeSp: Int,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onExplain: () -> Unit,
    onOptimize: () -> Unit,
    onConvert: () -> Unit,
    onPreviewCode: (() -> Unit)?
) {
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = snippet.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (snippet.description.isNotBlank()) {
                        Text(
                            text = snippet.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioTheme.colors.mutedText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (snippet.favorite) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                        contentDescription = tr("প্রিয়", "Favorite"),
                        tint = if (snippet.favorite) StudioTheme.colors.accentAmber else StudioTheme.colors.mutedText
                    )
                }
            }

            CodeBlockCard(
                language = snippet.language,
                code = snippet.code,
                fontSizeSp = codeFontSizeSp,
                onPreviewCode = onPreviewCode,
                copyTestTag = "snippet_copy_${snippet.id}"
            )

            // One-tap AI Explain / Optimize / Convert actions
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AssistChip(
                    onClick = onExplain,
                    label = { Text(tr("ব্যাখ্যা", "Explain"), style = MaterialTheme.typography.labelMedium) },
                    leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = StudioTheme.colors.accentCyan) },
                    modifier = Modifier.testTag("snippet_explain_${snippet.id}")
                )
                AssistChip(
                    onClick = onOptimize,
                    label = { Text(tr("অপ্টিমাইজ", "Optimize"), style = MaterialTheme.typography.labelMedium) },
                    leadingIcon = { Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp), tint = StudioTheme.colors.accentEmerald) },
                    modifier = Modifier.testTag("snippet_optimize_${snippet.id}")
                )
                AssistChip(
                    onClick = onConvert,
                    label = { Text(tr("কনভার্ট", "Convert"), style = MaterialTheme.typography.labelMedium) },
                    leadingIcon = { Icon(Icons.Outlined.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp), tint = StudioTheme.colors.accentAmber) },
                    modifier = Modifier.testTag("snippet_convert_${snippet.id}")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDuplicate, modifier = Modifier.testTag("snippet_duplicate_${snippet.id}")) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = tr("ডুপ্লিকেট", "Duplicate snippet"),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onShare, modifier = Modifier.testTag("snippet_share_${snippet.id}")) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = tr("শেয়ার", "Share snippet"),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = tr("এডিট", "Edit"),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = tr("ডিলিট", "Delete"),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConvertLanguageDialog(
    sourceLanguage: String,
    onDismiss: () -> Unit,
    onSelectTarget: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("কোন ভাষায় কনভার্ট করবেন?", "Convert ${sourceLanguage.uppercase()} to...")) },
        text = {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CONVERT_TARGET_LANGUAGES
                    .filterNot { it.equals(sourceLanguage, ignoreCase = true) }
                    .forEach { lang ->
                        AssistChip(
                            onClick = { onSelectTarget(lang) },
                            label = { Text(lang) }
                        )
                    }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("বন্ধ করুন", "Cancel"))
            }
        }
    )
}

@Composable
fun SnippetEditorDialog(
    initial: CodeSnippet? = null,
    prefillLanguage: String = "kotlin",
    prefillCode: String = "",
    prefillTitle: String = "",
    prefillDescription: String = "",
    onDismiss: () -> Unit,
    onSave: (title: String, language: String, code: String, description: String, favorite: Boolean) -> Unit
) {
    var title by remember(initial, prefillTitle) { mutableStateOf(initial?.title ?: prefillTitle) }
    var language by remember(initial, prefillLanguage) { mutableStateOf(initial?.language ?: prefillLanguage) }
    var code by remember(initial, prefillCode) { mutableStateOf(initial?.code ?: prefillCode) }
    var description by remember(initial, prefillDescription) { mutableStateOf(initial?.description ?: prefillDescription) }
    var favorite by remember(initial) { mutableStateOf(initial?.favorite ?: false) }

    val canSave = title.isNotBlank() && code.isNotBlank() && language.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) tr("নতুন কোড স্নিপেট", "New Code Snippet") else tr("স্নিপেট সম্পাদনা", "Edit Snippet"),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr("শিরোনাম", "Title")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("snippet_title_input")
                )
                OutlinedTextField(
                    value = language,
                    onValueChange = { language = it },
                    label = { Text(tr("ভাষা (python, kotlin, html...)", "Language (python, kotlin, html...)")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("snippet_language_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(tr("সংক্ষিপ্ত নোট (ঐচ্ছিক)", "Notes (optional)")) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text(tr("কোড", "Code")) },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    minLines = 5,
                    maxLines = 10,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("snippet_code_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, language, code, description, favorite) },
                enabled = canSave,
                modifier = Modifier.testTag("save_snippet_confirm_button")
            ) {
                Text(tr("সংরক্ষণ", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("বাতিল", "Cancel"))
            }
        }
    )
}
