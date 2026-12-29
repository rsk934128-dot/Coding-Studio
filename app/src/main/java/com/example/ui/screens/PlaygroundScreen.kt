package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.data.AppLanguage
import com.example.data.PlaygroundDraft
import com.example.data.PlaygroundTemplates
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class ConsoleLogEntry(
    val level: String,
    val message: String
)

private enum class EditorTab(val label: String) {
    HTML("HTML"), CSS("CSS"), JS("JS")
}

private enum class PhonePane {
    CODE, PREVIEW, CONSOLE
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlaygroundScreen(
    incomingDraft: PlaygroundDraft?,
    codeFontSizeSp: Int,
    onConsumeDraft: () -> PlaygroundDraft?,
    onSaveSnippet: (title: String, language: String, code: String) -> Unit,
    onAskAiToImprove: (String) -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appLanguage = LocalAppLanguage.current
    val templates = remember { PlaygroundTemplates.all }

    var selectedTemplateId by remember { mutableStateOf(templates.first().id) }
    var htmlCode by remember { mutableStateOf(templates.first().html) }
    var cssCode by remember { mutableStateOf(templates.first().css) }
    var jsCode by remember { mutableStateOf(templates.first().js) }
    var activeEditorTab by remember { mutableStateOf(EditorTab.HTML) }
    var activePhonePane by remember { mutableStateOf(PhonePane.PREVIEW) }
    var autoRun by remember { mutableStateOf(false) }
    var runTrigger by remember { mutableIntStateOf(1) }
    val consoleLogs = remember { mutableStateListOf<ConsoleLogEntry>() }

    val errorLogs = consoleLogs.filter { it.level == "ERROR" }

    val exportHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri: Uri? ->
        if (uri != null) {
            val document = buildCombinedDocument(htmlCode, cssCode, jsCode)
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(document.toByteArray(Charsets.UTF_8))
                        } ?: error("Output stream unavailable")
                    }.isSuccess
                }
                onShowMessage(
                    if (ok) {
                        if (appLanguage == AppLanguage.BN) "HTML ফাইল সফলভাবে সেভ হয়েছে!" else "HTML file exported successfully!"
                    } else {
                        if (appLanguage == AppLanguage.BN) "HTML ফাইল সেভ করা যায়নি।" else "Could not export HTML file."
                    }
                )
            }
        }
    }

    LaunchedEffect(incomingDraft) {
        if (incomingDraft != null) {
            val draft = onConsumeDraft()
            if (draft != null) {
                selectedTemplateId = ""
                htmlCode = draft.html.ifBlank { htmlCode }
                cssCode = draft.css
                jsCode = draft.js
                consoleLogs.clear()
                runTrigger++
                activePhonePane = PhonePane.PREVIEW
            }
        }
    }

    // Debounced auto-run while typing
    LaunchedEffect(autoRun, htmlCode, cssCode, jsCode) {
        if (autoRun) {
            delay(650)
            consoleLogs.clear()
            runTrigger++
        }
    }

    val combinedHtml = remember(runTrigger, htmlCode, cssCode, jsCode) {
        buildCombinedDocument(htmlCode, cssCode, jsCode)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header + Template Strip
        Surface(
            color = MaterialTheme.colorScheme.surface,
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("লাইভ প্লেগ্রাউন্ড", "Live Playground"),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "HTML • CSS • JS Sandbox",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioTheme.colors.accentEmerald
                        )
                    }

                    IconButton(
                        onClick = {
                            exportHtmlLauncher.launch("coding-studio-demo.html")
                        },
                        modifier = Modifier.testTag("playground_export_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = tr("HTML ফাইল এক্সপোর্ট", "Export HTML file"),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Coding Studio Web Demo.html")
                                putExtra(Intent.EXTRA_TEXT, buildCombinedDocument(htmlCode, cssCode, jsCode))
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share HTML"))
                        },
                        modifier = Modifier.testTag("playground_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = tr("HTML শেয়ার", "Share HTML"),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = {
                            onSaveSnippet(
                                "Playground Web Demo",
                                "html",
                                buildCombinedDocument(htmlCode, cssCode, jsCode)
                            )
                        },
                        modifier = Modifier.testTag("playground_save_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkAdd,
                            contentDescription = tr("স্নিপেট সেভ", "Save as snippet"),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Button(
                        onClick = {
                            consoleLogs.clear()
                            runTrigger++
                            activePhonePane = PhonePane.PREVIEW
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioTheme.colors.accentEmerald,
                            contentColor = Color(0xFF022C22)
                        ),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("playground_run_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = tr("রান", "Run"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                // Template gallery + Auto-run toggle + Reset + AI button
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = autoRun,
                            onClick = { autoRun = !autoRun },
                            label = { Text(tr("অটো-রান", "Auto-run"), style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StudioTheme.colors.accentEmerald.copy(alpha = 0.2f),
                                selectedLabelColor = StudioTheme.colors.accentEmerald
                            ),
                            modifier = Modifier.testTag("playground_autorun_chip")
                        )
                    }
                    items(templates) { tpl ->
                        val selected = selectedTemplateId == tpl.id
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedTemplateId = tpl.id
                                htmlCode = tpl.html
                                cssCode = tpl.css
                                jsCode = tpl.js
                                consoleLogs.clear()
                                runTrigger++
                            },
                            label = {
                                Text(
                                    text = if (appLanguage == AppLanguage.BN) tpl.titleBn else tpl.titleEn,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier.testTag("playground_template_${tpl.id}")
                        )
                    }
                    item {
                        IconButton(
                            onClick = {
                                val fallback = templates.firstOrNull { it.id == selectedTemplateId } ?: templates.first()
                                htmlCode = fallback.html
                                cssCode = fallback.css
                                jsCode = fallback.js
                                consoleLogs.clear()
                                runTrigger++
                            },
                            modifier = Modifier.testTag("playground_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RestartAlt,
                                contentDescription = tr("রিসেট", "Reset template"),
                                tint = StudioTheme.colors.mutedText
                            )
                        }
                    }
                    item {
                        IconButton(
                            onClick = {
                                onAskAiToImprove(
                                    "Improve or review this HTML/CSS/JS playground code:\n\n```html\n$htmlCode\n```\n\n```css\n$cssCode\n```\n\n```javascript\n$jsCode\n```"
                                )
                            },
                            modifier = Modifier.testTag("playground_ai_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = tr("AI দিয়ে উন্নত করুন", "Ask AI to improve"),
                                tint = StudioTheme.colors.accentCyan
                            )
                        }
                    }
                }
            }
        }

        val onFixErrorsWithAi: () -> Unit = {
            val errorText = errorLogs.joinToString("\n") { "[ERROR] ${it.message}" }
            onAskAiToImprove(
                "Fix these JavaScript/runtime errors in my HTML/CSS/JS playground:\n\n$errorText\n\n```html\n$htmlCode\n```\n\n```css\n$cssCode\n```\n\n```javascript\n$jsCode\n```"
            )
        }

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val isWide = maxWidth >= 600.dp

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PlaygroundEditorPane(
                        activeTab = activeEditorTab,
                        onSelectTab = { activeEditorTab = it },
                        htmlCode = htmlCode,
                        cssCode = cssCode,
                        jsCode = jsCode,
                        onHtmlChange = { htmlCode = it },
                        onCssChange = { cssCode = it },
                        onJsChange = { jsCode = it },
                        codeFontSizeSp = codeFontSizeSp,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PlaygroundPreviewWebView(
                            htmlDocument = combinedHtml,
                            runVersion = runTrigger,
                            onConsoleLog = { level, msg ->
                                consoleLogs.add(ConsoleLogEntry(level, msg))
                            },
                            modifier = Modifier
                                .weight(0.7f)
                                .fillMaxWidth()
                        )
                        PlaygroundConsolePane(
                            logs = consoleLogs,
                            hasErrors = errorLogs.isNotEmpty(),
                            onFixErrorsWithAi = onFixErrorsWithAi,
                            onClear = { consoleLogs.clear() },
                            modifier = Modifier
                                .weight(0.3f)
                                .fillMaxWidth()
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        SegmentedButton(
                            selected = activePhonePane == PhonePane.CODE,
                            onClick = { activePhonePane = PhonePane.CODE },
                            shape = SegmentedButtonDefaults.itemShape(0, 3),
                            icon = { Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("playground_tab_code")
                        ) { Text(tr("কোড", "Code")) }
                        SegmentedButton(
                            selected = activePhonePane == PhonePane.PREVIEW,
                            onClick = { activePhonePane = PhonePane.PREVIEW },
                            shape = SegmentedButtonDefaults.itemShape(1, 3),
                            icon = { Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("playground_tab_preview")
                        ) { Text(tr("প্রিভিউ", "Preview")) }
                        SegmentedButton(
                            selected = activePhonePane == PhonePane.CONSOLE,
                            onClick = { activePhonePane = PhonePane.CONSOLE },
                            shape = SegmentedButtonDefaults.itemShape(2, 3),
                            icon = {
                                Icon(
                                    Icons.Rounded.Terminal,
                                    contentDescription = null,
                                    tint = if (errorLogs.isNotEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("playground_tab_console")
                        ) {
                            val badge = if (consoleLogs.isNotEmpty()) " (${consoleLogs.size})" else ""
                            Text(tr("কনসোল$badge", "Console$badge"))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp)
                    ) {
                        when (activePhonePane) {
                            PhonePane.CODE -> PlaygroundEditorPane(
                                activeTab = activeEditorTab,
                                onSelectTab = { activeEditorTab = it },
                                htmlCode = htmlCode,
                                cssCode = cssCode,
                                jsCode = jsCode,
                                onHtmlChange = { htmlCode = it },
                                onCssChange = { cssCode = it },
                                onJsChange = { jsCode = it },
                                codeFontSizeSp = codeFontSizeSp,
                                modifier = Modifier.fillMaxSize()
                            )
                            PhonePane.PREVIEW -> PlaygroundPreviewWebView(
                                htmlDocument = combinedHtml,
                                runVersion = runTrigger,
                                onConsoleLog = { level, msg ->
                                    consoleLogs.add(ConsoleLogEntry(level, msg))
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                            PhonePane.CONSOLE -> PlaygroundConsolePane(
                                logs = consoleLogs,
                                hasErrors = errorLogs.isNotEmpty(),
                                onFixErrorsWithAi = onFixErrorsWithAi,
                                onClear = { consoleLogs.clear() },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaygroundEditorPane(
    activeTab: EditorTab,
    onSelectTab: (EditorTab) -> Unit,
    htmlCode: String,
    cssCode: String,
    jsCode: String,
    onHtmlChange: (String) -> Unit,
    onCssChange: (String) -> Unit,
    onJsChange: (String) -> Unit,
    codeFontSizeSp: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = StudioTheme.colors.codeSurface,
        border = BorderStroke(1.dp, StudioTheme.colors.codeBorder)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioTheme.colors.codeHeader)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                EditorTab.entries.forEachIndexed { idx, tab ->
                    SegmentedButton(
                        selected = activeTab == tab,
                        onClick = { onSelectTab(tab) },
                        shape = SegmentedButtonDefaults.itemShape(idx, EditorTab.entries.size)
                    ) {
                        Text(tab.label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            val currentText = when (activeTab) {
                EditorTab.HTML -> htmlCode
                EditorTab.CSS -> cssCode
                EditorTab.JS -> jsCode
            }
            val onTextChange: (String) -> Unit = when (activeTab) {
                EditorTab.HTML -> onHtmlChange
                EditorTab.CSS -> onCssChange
                EditorTab.JS -> onJsChange
            }

            OutlinedTextField(
                value = currentText,
                onValueChange = onTextChange,
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = codeFontSizeSp.sp,
                    lineHeight = (codeFontSizeSp + 7).sp,
                    color = StudioTheme.colors.codeText
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = StudioTheme.colors.codeSurface,
                    unfocusedContainerColor = StudioTheme.colors.codeSurface,
                    cursorColor = StudioTheme.colors.accentCyan
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("playground_code_editor")
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PlaygroundPreviewWebView(
    htmlDocument: String,
    runVersion: Int,
    onConsoleLog: (level: String, message: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
        color = Color(0xFF0B1220)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = false
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.setSupportMultipleWindows(false)
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val scheme = request?.url?.scheme?.lowercase()
                            return scheme != "about" && scheme != "data"
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                            if (consoleMessage != null) {
                                onConsoleLog(
                                    consoleMessage.messageLevel().name,
                                    consoleMessage.message().orEmpty()
                                )
                            }
                            return true
                        }
                    }
                    tag = -1
                }
            },
            update = { webView ->
                if (webView.tag != runVersion) {
                    webView.tag = runVersion
                    webView.loadDataWithBaseURL(null, htmlDocument, "text/html", "utf-8", null)
                }
            }
        )
    }
}

@Composable
private fun PlaygroundConsolePane(
    logs: List<ConsoleLogEntry>,
    hasErrors: Boolean,
    onFixErrorsWithAi: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = StudioTheme.colors.codeSurface,
        border = BorderStroke(
            1.dp,
            if (hasErrors) MaterialTheme.colorScheme.error.copy(alpha = 0.6f) else StudioTheme.colors.codeBorder
        )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioTheme.colors.codeHeader)
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Terminal,
                    contentDescription = null,
                    tint = if (hasErrors) MaterialTheme.colorScheme.error else StudioTheme.colors.accentAmber,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tr("কনসোল আউটপুট", "Console Output"),
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioTheme.colors.codeText,
                    modifier = Modifier.weight(1f)
                )
                if (hasErrors) {
                    Button(
                        onClick = onFixErrorsWithAi,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .padding(end = 4.dp)
                            .testTag("playground_fix_error_ai_button")
                    ) {
                        Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("AI ফিক্স", "Fix with AI"), style = MaterialTheme.typography.labelSmall)
                    }
                }
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteSweep,
                        contentDescription = tr("ক্লিয়ার", "Clear console"),
                        tint = StudioTheme.colors.mutedText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (logs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tr("console.log() আউটপুট এখানে দেখাবে", "console.log() output will appear here"),
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioTheme.colors.mutedText
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(logs) { entry ->
                        val color = when (entry.level) {
                            "ERROR" -> MaterialTheme.colorScheme.error
                            "WARNING" -> StudioTheme.colors.accentAmber
                            else -> StudioTheme.colors.accentEmerald
                        }
                        Text(
                            text = "[${entry.level}] ${entry.message}",
                            color = color,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

private fun buildCombinedDocument(html: String, css: String, js: String): String = """
<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width, initial-scale=1" />
<style>$css</style>
</head>
<body>
$html
<script>
try {
$js
} catch (err) {
  console.error(err.message || err);
}
</script>
</body>
</html>
""".trimIndent()
