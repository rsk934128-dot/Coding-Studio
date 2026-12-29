package com.example.ui.screens.programs

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.data.AppLanguage
import com.example.data.CitizenServicesData
import com.example.data.CodeSnippet
import com.example.ui.theme.StudioTheme
import java.util.Locale

@Composable
private fun ProgramSubHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, StudioTheme.colors.subtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(start = 6.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = tr("ফিরে যান", "Back"))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = StudioTheme.colors.mutedText)
            }
        }
    }
}

@Composable
fun VoiceTtsScreen(
    onBack: () -> Unit,
    onSendVoicePrompt: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    var sampleText by remember(appLanguage) {
        mutableStateOf(
            if (appLanguage == AppLanguage.BN) {
                "স্বাগতম এআই অ্যাসিস্ট্যান্ট ও কোডিং স্টুডিওতে। আপনার যেকোনো কোডিং প্রশ্ন কথা বলে লিখতে পারেন।"
            } else {
                "Welcome to AI Assistant and Coding Studio. You can speak your coding question directly into AI Chat."
            }
        )
    }
    var speechRate by remember { mutableFloatStateOf(1.0f) }
    var speechPitch by remember { mutableFloatStateOf(1.0f) }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
            }
        }
        instance
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull().orEmpty().trim()
            if (spoken.isNotBlank()) {
                sampleText = spoken
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ProgramSubHeader(
            title = tr("ভয়েস ইনপুট ও TTS রিডার", "Voice & TTS Reader"),
            subtitle = tr("নেটিভ অ্যান্ড্রয়েড স্পিচ ও পড়ার সেটিংস", "Zero-permission native speech & voice reader"),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = sampleText,
                        onValueChange = { sampleText = it },
                        label = { Text(tr("পড়ার বা AI-তে পাঠানোর লেখা", "Text to read or send to AI")) },
                        minLines = 4,
                        maxLines = 8,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("voice_text_input")
                    )

                    Text(
                        text = "${tr("স্পিচ স্পিড", "Speech Rate")}: ${String.format(Locale.US, "%.1fx", speechRate)}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = speechRate,
                        onValueChange = { speechRate = it },
                        valueRange = 0.6f..1.6f
                    )

                    Text(
                        text = "${tr("পিচ", "Pitch")}: ${String.format(Locale.US, "%.1fx", speechPitch)}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = speechPitch,
                        onValueChange = { speechPitch = it },
                        valueRange = 0.7f..1.4f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (!ttsReady) {
                                    onShowMessage("TTS engine initializing...")
                                    return@Button
                                }
                                val locale = if (appLanguage == AppLanguage.BN) Locale.forLanguageTag("bn-BD") else Locale.US
                                tts.language = locale
                                tts.setSpeechRate(speechRate)
                                tts.setPitch(speechPitch)
                                tts.speak(sampleText, TextToSpeech.QUEUE_FLUSH, null, "coding_studio_tts")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("tts_play_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("পড়ে শোনান", "Read Aloud"))
                        }
                        OutlinedButton(
                            onClick = { tts.stop() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr("থামান", "Stop"))
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(
                            RecognizerIntent.EXTRA_LANGUAGE,
                            if (appLanguage == AppLanguage.BN) "bn-BD" else "en-US"
                        )
                        putExtra(
                            RecognizerIntent.EXTRA_PROMPT,
                            if (appLanguage == AppLanguage.BN) "আপনার কোডিং প্রশ্ন বলুন..." else "Speak your coding question..."
                        )
                    }
                    runCatching {
                        speechLauncher.launch(intent)
                    }.onFailure {
                        onShowMessage("Speech recognition not available on this device.")
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudioTheme.colors.accentEmerald,
                    contentColor = Color(0xFF022C22)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("voice_dictate_button")
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(tr("কথা বলে টেক্সট লিখুন", "Dictate with Voice"))
            }

            OutlinedButton(
                onClick = { if (sampleText.isNotBlank()) onSendVoicePrompt(sampleText) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(tr("AI চ্যাটে পাঠান", "Send to AI Chat"))
            }
        }
    }
}

@Composable
fun ProjectMetricsScreen(
    sessionsCount: Int,
    snippets: List<CodeSnippet>,
    completedStepsCount: Int,
    totalStepsCount: Int,
    activeMessagesCount: Int,
    onBack: () -> Unit
) {
    val favoritesCount = remember(snippets) { snippets.count { it.favorite } }
    val languageStats = remember(snippets) {
        snippets.groupingBy { it.language.uppercase().ifBlank { "CODE" } }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(6)
    }
    val barColor = StudioTheme.colors.accentCyan
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ProgramSubHeader(
            title = tr("মেট্রিক্স ও অ্যানালিটিক্স", "Studio Analytics"),
            subtitle = tr("আপনার ক্লাউড ডাটা থেকে লাইভ পরিসংখ্যান", "Live stats computed from your cloud workspace"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile(tr("চ্যাট সেশন", "Chat Sessions"), "$sessionsCount", StudioTheme.colors.accentCyan, Modifier.weight(1f))
                    MetricTile(tr("মোট স্নিপেট", "Total Snippets"), "${snippets.size}", StudioTheme.colors.accentEmerald, Modifier.weight(1f))
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile(tr("প্রিয় স্নিপেট", "Favorites"), "$favoritesCount", StudioTheme.colors.accentAmber, Modifier.weight(1f))
                    MetricTile(tr("গাইড সম্পন্ন", "Guide Done"), "$completedStepsCount/$totalStepsCount", StudioTheme.colors.accentEmerald, Modifier.weight(1f))
                }
            }
            item {
                MetricTile(tr("সক্রিয় চ্যাটে মেসেজ", "Messages in Active Chat"), "$activeMessagesCount", StudioTheme.colors.accentCyan, Modifier.fillMaxWidth())
            }
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tr("ভাষাভিত্তিক স্নিপেট চার্ট", "Snippets by Language"), style = MaterialTheme.typography.titleMedium)
                        if (languageStats.isEmpty()) {
                            Text(
                                text = tr("স্নিপেট সেভ করলে এখানে চার্ট দেখা যাবে।", "Save snippets to see your language distribution chart."),
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioTheme.colors.mutedText
                            )
                        } else {
                            val maxVal = languageStats.maxOf { it.value }.coerceAtLeast(1)
                            languageStats.forEach { (lang, count) ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Text(lang, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                                        Text("$count", style = MaterialTheme.typography.labelMedium, color = barColor)
                                    }
                                    Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                                        val ratio = count.toFloat() / maxVal.toFloat()
                                        drawRoundRect(
                                            color = trackColor,
                                            topLeft = Offset.Zero,
                                            size = size,
                                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                        )
                                        drawRoundRect(
                                            color = barColor,
                                            topLeft = Offset.Zero,
                                            size = Size(size.width * ratio, size.height),
                                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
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

@Composable
private fun MetricTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = StudioTheme.colors.mutedText)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FounderCardScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val emblemPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_creator_emblem_1798541388887) else null
    val cardText = "Sheikh Farid (শেখ ফরিদ) — Founder & Chief Software Architect, AI Assistant & Coding Studio | Sirajganj, Bangladesh | Stack: Kotlin, Jetpack Compose, React, Next.js, FastAPI, Firebase AI Logic."

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ProgramSubHeader(
            title = tr("ডিজিটাল স্মার্ট আইডি কার্ড", "Founder Smart ID Card"),
            subtitle = tr("প্রতিষ্ঠাতা ও প্রধান আর্কিটেক্ট পরিচিতি", "Creator profile & platform stack"),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.2.dp, StudioTheme.colors.accentCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = R.drawable.img_creator_emblem_1798541388887,
                            contentDescription = "Sheikh Farid Studio Emblem",
                            placeholder = emblemPainter,
                            error = emblemPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(18.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(tr("শেখ ফরিদ", "Sheikh Farid"), style = MaterialTheme.typography.headlineSmall)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = StudioTheme.colors.accentCyan, modifier = Modifier.size(20.dp))
                            }
                            Text(
                                tr("স্বশিক্ষিত সফটওয়্যার স্থপতি ও ফুল-স্ট্যাক ডেভেলপার", "Self-taught Software Architect & Full-Stack Developer"),
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioTheme.colors.accentCyan
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = StudioTheme.colors.mutedText, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(tr("সিরাজগঞ্জ, বাংলাদেশ", "Sirajganj, Bangladesh"), style = MaterialTheme.typography.bodySmall, color = StudioTheme.colors.mutedText)
                            }
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Kotlin", "Jetpack Compose", "React", "Next.js", "FastAPI", "Node.js", "Firebase", "Gemini AI").forEach { tag ->
                            AssistChip(onClick = {}, label = { Text(tag, style = MaterialTheme.typography.labelSmall) })
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(cardText))
                                onShowMessage("Profile card copied!")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("কপি", "Copy"))
                        }
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, cardText)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Smart ID"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("শেয়ার", "Share"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickAppsScreen(
    onBack: () -> Unit,
    onOpenInMiniBrowser: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ProgramSubHeader(
            title = tr("অ্যাপস ও কুইক লিংক হাব", "Quick Apps Connect"),
            subtitle = tr("এক ট্যাপে জনপ্রিয় ডেভেলপার ও ক্লাউড অ্যাপস", "One-tap launch for developer & cloud services"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(CitizenServicesData.quickApps, key = { it.id }) { app ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(app.url)))
                            }.onFailure {
                                onShowMessage("Could not open link.")
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (appLanguage == AppLanguage.BN) app.titleBn else app.titleEn, style = MaterialTheme.typography.titleMedium)
                            Text(if (appLanguage == AppLanguage.BN) app.subtitleBn else app.subtitleEn, style = MaterialTheme.typography.bodySmall, color = StudioTheme.colors.mutedText)
                        }
                        Icon(Icons.Outlined.OpenInNew, contentDescription = tr("খুলুন", "Open"), tint = StudioTheme.colors.accentCyan)
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = onOpenInMiniBrowser,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(tr("মিনি গুগল ব্রাউজার খুলুন", "Open Mini Google Browser"))
                }
            }
        }
    }
}
