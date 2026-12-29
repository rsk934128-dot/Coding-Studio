package com.example.ui.screens.programs

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.data.AppLanguage
import com.example.data.ChatMessage
import com.example.data.CodeSnippet
import com.example.ui.theme.StudioTheme

enum class ProgramRoute {
    HUB, CITIZEN_SERVICES, EMAIL_COMPOSER, MINI_BROWSER, VOICE_TTS, METRICS, FOUNDER_CARD, QUICK_APPS
}

private enum class ProgramCategory(val labelBn: String, val labelEn: String) {
    ALL("সব", "All"),
    CITIZEN("জনসেবা", "Citizen"),
    COMMS("যোগাযোগ", "Comms"),
    TOOLS("টুলস", "Tools"),
    PROFILE("প্রোফাইল", "Profile")
}

private data class ProgramItem(
    val id: String,
    val route: ProgramRoute?,
    val category: ProgramCategory,
    val badgeBn: String,
    val badgeEn: String,
    val titleBn: String,
    val titleEn: String,
    val descBn: String,
    val descEn: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun ProgramsHubHost(
    sessionsCount: Int,
    snippets: List<CodeSnippet>,
    completedStepsCount: Int,
    totalStepsCount: Int,
    activeMessages: List<ChatMessage>,
    onAskAi: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onExportActiveChat: () -> Unit,
    onExitHub: () -> Unit
) {
    val context = LocalContext.current
    var activeRoute by remember { mutableStateOf(ProgramRoute.HUB) }

    BackHandler {
        if (activeRoute == ProgramRoute.HUB) {
            onExitHub()
        } else {
            activeRoute = ProgramRoute.HUB
        }
    }

    when (activeRoute) {
        ProgramRoute.HUB -> ProgramsHubGrid(
            onBack = onExitHub,
            onLaunch = { item ->
                when (item.id) {
                    "export_chat" -> onExportActiveChat()
                    "share_app" -> {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Check out AI Assistant & Coding Studio — built for coding, live HTML/CSS/JS playground, AI quizzes, and essential citizen tools!"
                            )
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Coding Studio"))
                    }
                    else -> item.route?.let { activeRoute = it }
                }
            }
        )
        ProgramRoute.CITIZEN_SERVICES -> CitizenServicesScreen(
            onBack = { activeRoute = ProgramRoute.HUB },
            onAskAi = onAskAi,
            onShowMessage = onShowMessage
        )
        ProgramRoute.EMAIL_COMPOSER -> EmailComposerScreen(
            onBack = { activeRoute = ProgramRoute.HUB },
            onAskAi = onAskAi,
            onShowMessage = onShowMessage
        )
        ProgramRoute.MINI_BROWSER -> MiniBrowserScreen(
            onBack = { activeRoute = ProgramRoute.HUB },
            onShowMessage = onShowMessage
        )
        ProgramRoute.VOICE_TTS -> VoiceTtsScreen(
            onBack = { activeRoute = ProgramRoute.HUB },
            onSendVoicePrompt = onAskAi,
            onShowMessage = onShowMessage
        )
        ProgramRoute.METRICS -> ProjectMetricsScreen(
            sessionsCount = sessionsCount,
            snippets = snippets,
            completedStepsCount = completedStepsCount,
            totalStepsCount = totalStepsCount,
            activeMessagesCount = activeMessages.size,
            onBack = { activeRoute = ProgramRoute.HUB }
        )
        ProgramRoute.FOUNDER_CARD -> FounderCardScreen(
            onBack = { activeRoute = ProgramRoute.HUB },
            onShowMessage = onShowMessage
        )
        ProgramRoute.QUICK_APPS -> QuickAppsScreen(
            onBack = { activeRoute = ProgramRoute.HUB },
            onOpenInMiniBrowser = { activeRoute = ProgramRoute.MINI_BROWSER },
            onShowMessage = onShowMessage
        )
    }
}

@Composable
private fun ProgramsHubGrid(
    onBack: () -> Unit,
    onLaunch: (ProgramItem) -> Unit
) {
    val appLanguage = LocalAppLanguage.current
    val cyan = StudioTheme.colors.accentCyan
    val emerald = StudioTheme.colors.accentEmerald
    val amber = StudioTheme.colors.accentAmber
    val error = MaterialTheme.colorScheme.error

    val programs = remember(cyan, emerald, amber, error) {
        listOf(
            ProgramItem(
                id = "citizen_services",
                route = ProgramRoute.CITIZEN_SERVICES,
                category = ProgramCategory.CITIZEN,
                badgeBn = "জরুরি",
                badgeEn = "SOS",
                titleBn = "A-Z জনসেবা ও হেল্পলাইন",
                titleEn = "Citizen Services & SOS",
                descBn = "৯৯৯, ৩৩৩, স্বাস্থ্য, ভূমি, NID ও সরকারি পোর্টালে এক ট্যাপে কল।",
                descEn = "One-tap dial for 999, 333, health, NID, land, and govt portals.",
                icon = Icons.Rounded.LocalHospital,
                accent = error
            ),
            ProgramItem(
                id = "email_composer",
                route = ProgramRoute.EMAIL_COMPOSER,
                category = ProgramCategory.COMMS,
                badgeBn = "ড্রাফটার",
                badgeEn = "Draft",
                titleBn = "ইমেইল ও জিডি কম্পোজার",
                titleEn = "Email & GD Composer",
                descBn = "চাকরি, প্রজেক্ট আপডেট, ছুটি ও GD টেমপ্লেট + সরাসরি মেইল সেন্ড।",
                descEn = "Ready templates for jobs, updates, leave & GD + send via email app.",
                icon = Icons.Rounded.Email,
                accent = cyan
            ),
            ProgramItem(
                id = "mini_browser",
                route = ProgramRoute.MINI_BROWSER,
                category = ProgramCategory.TOOLS,
                badgeBn = "ওয়েব",
                badgeEn = "Web",
                titleBn = "মিনি গুগল ব্রাউজার",
                titleEn = "Mini Google Browser",
                descBn = "অ্যাপের ভেতরেই দ্রুত ওয়েব সার্চ, MDN, GitHub ও বুকমার্ক।",
                descEn = "Fast in-app search & browsing with developer bookmarks.",
                icon = Icons.Rounded.Public,
                accent = emerald
            ),
            ProgramItem(
                id = "voice_tts",
                route = ProgramRoute.VOICE_TTS,
                category = ProgramCategory.TOOLS,
                badgeBn = "ভয়েস",
                badgeEn = "Voice",
                titleBn = "ভয়েস ইনপুট ও TTS রিডার",
                titleEn = "Voice & TTS Reader",
                descBn = "কথা বলে AI প্রশ্ন লিখুন এবং বাংলা/ইংরেজি লেখা পড়ে শোনান।",
                descEn = "Speak prompts into AI Chat & tune native text-to-speech speed.",
                icon = Icons.Rounded.RecordVoiceOver,
                accent = amber
            ),
            ProgramItem(
                id = "metrics",
                route = ProgramRoute.METRICS,
                category = ProgramCategory.TOOLS,
                badgeBn = "লাইভ",
                badgeEn = "Live",
                titleBn = "মেট্রিক্স ও অ্যানালিটিক্স",
                titleEn = "Studio Analytics",
                descBn = "চ্যাট, স্নিপেট ভাষা চার্ট ও গাইড প্রোগ্রেসের রিয়েল-টাইম পরিসংখ্যান।",
                descEn = "Real-time charts of snippets, languages, chats, and progress.",
                icon = Icons.Rounded.Analytics,
                accent = cyan
            ),
            ProgramItem(
                id = "quick_apps",
                route = ProgramRoute.QUICK_APPS,
                category = ProgramCategory.COMMS,
                badgeBn = "কানেক্ট",
                badgeEn = "Hub",
                titleBn = "অ্যাপস ও কুইক লিংক হাব",
                titleEn = "Quick Apps Connect",
                descBn = "GitHub, Drive, YouTube, Music, Gmail ও Maps-এ দ্রুত প্রবেশ।",
                descEn = "Launch GitHub, Drive, YouTube, Music, Gmail & Maps fast.",
                icon = Icons.Rounded.Apps,
                accent = emerald
            ),
            ProgramItem(
                id = "founder_card",
                route = ProgramRoute.FOUNDER_CARD,
                category = ProgramCategory.PROFILE,
                badgeBn = "আইডি",
                badgeEn = "Smart ID",
                titleBn = "ডিজিটাল ফাউন্ডার আইডি কার্ড",
                titleEn = "Founder Smart ID Card",
                descBn = "শেখ ফরিদ — সফটওয়্যার আর্কিটেক্ট পরিচিতি, টেক-স্ট্যাক ও শেয়ার।",
                descEn = "Sheikh Farid — Software Architect card, stack, and share.",
                icon = Icons.Rounded.Badge,
                accent = amber
            ),
            ProgramItem(
                id = "export_chat",
                route = null,
                category = ProgramCategory.TOOLS,
                badgeBn = ".md",
                badgeEn = "Export",
                titleBn = "চ্যাট হিস্ট্রি এক্সপোর্ট",
                titleEn = "Export Active Chat",
                descBn = "বর্তমান চ্যাট কনভারসেশন Markdown ফাইল হিসেবে সেভ করুন।",
                descEn = "Save your current conversation as a clean Markdown file.",
                icon = Icons.Rounded.Download,
                accent = cyan
            ),
            ProgramItem(
                id = "share_app",
                route = null,
                category = ProgramCategory.COMMS,
                badgeBn = "শেয়ার",
                badgeEn = "Share",
                titleBn = "বন্ধুদের সাথে শেয়ার",
                titleEn = "Share Coding Studio",
                descBn = "সোশ্যাল মিডিয়া বা মেসেজিং অ্যাপে স্টুডিওটি শেয়ার করুন।",
                descEn = "Share Coding Studio via WhatsApp, Messenger, or email.",
                icon = Icons.Rounded.Share,
                accent = emerald
            )
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ProgramCategory.ALL) }

    val filtered = remember(programs, searchQuery, selectedCategory) {
        programs.filter { item ->
            val catOk = selectedCategory == ProgramCategory.ALL || item.category == selectedCategory
            val qOk = searchQuery.isBlank() ||
                item.titleBn.contains(searchQuery, true) ||
                item.titleEn.contains(searchQuery, true) ||
                item.descBn.contains(searchQuery, true) ||
                item.descEn.contains(searchQuery, true)
            catOk && qOk
        }
    }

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
                    .widthIn(max = 760.dp)
                    .padding(start = 6.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("programs_hub_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = tr("ফিরে যান", "Back"))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("অ্যান্ড্রয়েড প্রোগ্রাম হাব", "Android Programs Hub"),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = tr(
                                "জনসেবা, ইমেইল, ব্রাউজার, ভয়েস ও ডেভেলপার টুলস",
                                "Citizen services, email, browser, voice & developer tools"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioTheme.colors.mutedText
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(tr("প্রোগ্রাম খুঁজুন...", "Search programs...")) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp)
                        .testTag("programs_search_input")
                )

                LazyRow(
                    contentPadding = PaddingValues(start = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ProgramCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(if (appLanguage == AppLanguage.BN) cat.labelBn else cat.labelEn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 260.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, item.accent.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLaunch(item) }
                        .testTag("program_card_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(item.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = item.accent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = item.accent.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = if (appLanguage == AppLanguage.BN) item.badgeBn else item.badgeEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = item.accent,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (appLanguage == AppLanguage.BN) item.titleBn else item.titleEn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (appLanguage == AppLanguage.BN) item.descBn else item.descEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioTheme.colors.mutedText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = StudioTheme.colors.mutedText
                        )
                    }
                }
            }
        }
    }
}
