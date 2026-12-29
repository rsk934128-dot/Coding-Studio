package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.tr
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioTheme
import kotlinx.coroutines.delay

sealed interface MarkdownBlock {
    data class TextBlock(val text: String) : MarkdownBlock
    data class CodeBlock(val language: String, val code: String) : MarkdownBlock
}

fun isPreviewableWebLanguage(language: String): Boolean {
    return language.lowercase().trim() in setOf("html", "htm", "css", "js", "javascript")
}

fun parseMarkdownBlocks(raw: String): List<MarkdownBlock> {
    val result = mutableListOf<MarkdownBlock>()
    val lines = raw.lines()
    val textBuffer = StringBuilder()
    val codeBuffer = StringBuilder()
    var inCode = false
    var currentLang = "code"

    for (line in lines) {
        val trimmed = line.trimStart()
        if (trimmed.startsWith("```")) {
            if (!inCode) {
                val pending = textBuffer.toString().trim()
                if (pending.isNotEmpty()) {
                    result.add(MarkdownBlock.TextBlock(pending))
                }
                textBuffer.clear()
                currentLang = trimmed.removePrefix("```").trim().lowercase().ifBlank { "code" }
                codeBuffer.clear()
                inCode = true
            } else {
                result.add(MarkdownBlock.CodeBlock(currentLang, codeBuffer.toString().trimEnd()))
                codeBuffer.clear()
                inCode = false
                currentLang = "code"
            }
        } else if (inCode) {
            codeBuffer.appendLine(line)
        } else {
            textBuffer.appendLine(line)
        }
    }

    if (inCode) {
        result.add(MarkdownBlock.CodeBlock(currentLang, codeBuffer.toString().trimEnd()))
    } else {
        val pending = textBuffer.toString().trim()
        if (pending.isNotEmpty()) {
            result.add(MarkdownBlock.TextBlock(pending))
        }
    }
    return result
}

@Composable
fun MarkdownMessageContent(
    content: String,
    codeFontSizeSp: Int,
    onSaveCodeSnippet: ((language: String, code: String) -> Unit)? = null,
    onPreviewCode: ((language: String, code: String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val blocks = remember(content) { parseMarkdownBlocks(content) }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        blocks.forEachIndexed { index, block ->
            when (block) {
                is MarkdownBlock.TextBlock -> {
                    RichTextParagraph(text = block.text)
                }
                is MarkdownBlock.CodeBlock -> {
                    val canPreview = onPreviewCode != null && isPreviewableWebLanguage(block.language)
                    CodeBlockCard(
                        language = block.language,
                        code = block.code,
                        fontSizeSp = codeFontSizeSp,
                        onSaveSnippet = onSaveCodeSnippet?.let { saver ->
                            { saver(block.language, block.code) }
                        },
                        onPreviewCode = if (canPreview) {
                            { onPreviewCode.invoke(block.language, block.code) }
                        } else null,
                        copyTestTag = "copy_code_button_$index",
                        saveTestTag = "save_snippet_button_$index"
                    )
                }
            }
        }
    }
}

@Composable
private fun RichTextParagraph(text: String) {
    val codeBg = MaterialTheme.colorScheme.surfaceContainerHighest
    val accent = StudioTheme.colors.accentCyan
    val onSurface = MaterialTheme.colorScheme.onSurface
    val lines = remember(text) { text.lines() }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        lines.forEach { rawLine ->
            val line = rawLine.trimEnd()
            when {
                line.isBlank() -> Spacer(modifier = Modifier.height(2.dp))
                line.startsWith("### ") -> Text(
                    text = formatInlineMarkdown(line.removePrefix("### "), accent, codeBg),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
                line.startsWith("## ") -> Text(
                    text = formatInlineMarkdown(line.removePrefix("## "), accent, codeBg),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier.padding(top = 6.dp)
                )
                line.startsWith("# ") -> Text(
                    text = formatInlineMarkdown(line.removePrefix("# "), accent, codeBg),
                    style = MaterialTheme.typography.titleLarge,
                    color = onSurface,
                    modifier = Modifier.padding(top = 6.dp)
                )
                line.startsWith("- ") || line.startsWith("* ") -> Row(
                    modifier = Modifier.padding(start = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        color = StudioTheme.colors.accentEmerald,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = formatInlineMarkdown(line.drop(2), accent, codeBg),
                        style = MaterialTheme.typography.bodyMedium,
                        color = onSurface
                    )
                }
                else -> Text(
                    text = formatInlineMarkdown(line, accent, codeBg),
                    style = MaterialTheme.typography.bodyMedium,
                    color = onSurface
                )
            }
        }
    }
}

private fun formatInlineMarkdown(
    input: String,
    accent: Color,
    inlineCodeBg: Color
): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < input.length) {
        when {
            input.startsWith("**", i) -> {
                val end = input.indexOf("**", i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(input.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append("**")
                    i += 2
                }
            }
            input[i] == '`' -> {
                val end = input.indexOf('`', i + 1)
                if (end != -1) {
                    withStyle(
                        SpanStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.5.sp,
                            color = accent,
                            background = inlineCodeBg
                        )
                    ) {
                        append(" ${input.substring(i + 1, end)} ")
                    }
                    i = end + 1
                } else {
                    append('`')
                    i++
                }
            }
            else -> {
                append(input[i])
                i++
            }
        }
    }
}

@Composable
fun CodeBlockCard(
    language: String,
    code: String,
    fontSizeSp: Int = 13,
    showLineNumbers: Boolean = true,
    onSaveSnippet: (() -> Unit)? = null,
    onPreviewCode: (() -> Unit)? = null,
    copyTestTag: String = "copy_code_button",
    saveTestTag: String = "save_snippet_button",
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val highlighted = remember(code, language) { highlightCodeSyntax(code, language) }
    val lineCount = remember(code) { code.lines().size.coerceAtLeast(1) }
    val lineNumbersText = remember(lineCount) { (1..lineCount).joinToString("\n") }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = StudioTheme.colors.codeSurface,
        border = BorderStroke(1.dp, StudioTheme.colors.codeBorder)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioTheme.colors.codeHeader)
                    .padding(start = 12.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = null,
                    tint = StudioTheme.colors.accentCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${language.uppercase()} • $lineCount L",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioTheme.colors.accentCyan,
                    modifier = Modifier.weight(1f)
                )
                if (onPreviewCode != null) {
                    IconButton(onClick = onPreviewCode) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = tr("প্লেগ্রাউন্ডে রান করুন", "Run in Playground"),
                            tint = StudioTheme.colors.accentEmerald,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                if (onSaveSnippet != null) {
                    IconButton(
                        onClick = onSaveSnippet,
                        modifier = Modifier.testTag(saveTestTag)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkAdd,
                            contentDescription = tr("স্নিপেট হিসেবে সেভ করুন", "Save as snippet"),
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                    },
                    modifier = Modifier.testTag(copyTestTag)
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = tr("কোড কপি করুন", "Copy code"),
                        tint = if (copied) StudioTheme.colors.accentEmerald else Color(0xFF94A3B8),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(vertical = 12.dp)
            ) {
                if (showLineNumbers) {
                    Text(
                        text = lineNumbersText,
                        color = Color(0xFF475569),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp + 7).sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .padding(start = 10.dp, end = 8.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(Color(0xFF1E2D4A))
                    )
                }
                SelectionContainer(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                        .padding(start = if (showLineNumbers) 10.dp else 14.dp, end = 14.dp)
                ) {
                    Text(
                        text = highlighted,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp + 7).sp
                    )
                }
            }
        }
    }
}
