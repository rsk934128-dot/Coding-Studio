package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.tr
import com.example.data.AppLanguage
import com.example.data.ThemeMode
import com.example.ui.components.CodeBlockCard
import com.example.ui.theme.StudioTheme

@Composable
fun StudioScreen(
    userDisplayName: String?,
    userEmail: String?,
    sessionCount: Int,
    snippetCount: Int,
    completedStepsCount: Int,
    totalStepsCount: Int,
    appLanguage: AppLanguage,
    themeMode: ThemeMode,
    codeFontSizeSp: Int,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onCodeFontSizeChange: (Int) -> Unit,
    onSignOut: () -> Unit,
    onBack: (() -> Unit)? = null,
    onOpenProgramsHub: (() -> Unit)? = null
) {
    val emblemPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_creator_emblem_1798541388887)
    } else null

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = if (onBack != null) 6.dp else 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("studio_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = tr("ফিরে যান", "Back")
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("স্টুডিও ও সেটিংস", "Studio & Settings"),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = tr(
                            "পরিচিতি, ভাষা, অ্যাকাউন্ট এবং কোড এডিটর পছন্দসমূহ",
                            "Profile, language, account, and code viewer preferences"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioTheme.colors.mutedText
                    )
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
            // Creator & Platform Identity Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, StudioTheme.colors.accentCyan.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = R.drawable.img_creator_emblem_1798541388887,
                                contentDescription = "AI Assistant & Coding Studio Emblem",
                                placeholder = emblemPainter,
                                error = emblemPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI Assistant & Coding Studio",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = tr(
                                        "প্রতিষ্ঠাতা ও প্রধান আর্কিটেক্ট: শেখ ফরিদ",
                                        "Founder & Chief Architect: Sheikh Farid"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioTheme.colors.accentCyan
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = StudioTheme.colors.mutedText,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = tr(
                                            "সিরাজগঞ্জ, বাংলাদেশ • Full-Stack Architect",
                                            "Sirajganj, Bangladesh • Full-Stack Architect"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StudioTheme.colors.mutedText
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatPill(
                                label = tr("চ্যাট", "Chats"),
                                value = "$sessionCount",
                                accent = StudioTheme.colors.accentCyan,
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                label = tr("স্নিপেট", "Snippets"),
                                value = "$snippetCount",
                                accent = StudioTheme.colors.accentEmerald,
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                label = tr("গাইড", "Guide"),
                                value = "$completedStepsCount/$totalStepsCount",
                                accent = StudioTheme.colors.accentAmber,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (onOpenProgramsHub != null) {
                item(key = "programs_hub_launcher") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StudioTheme.colors.accentEmerald.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, StudioTheme.colors.accentEmerald.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenProgramsHub)
                            .testTag("studio_open_programs_hub")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = null,
                                tint = StudioTheme.colors.accentEmerald,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("অ্যান্ড্রয়েড প্রোগ্রাম হাব", "Android Programs Hub"),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = tr(
                                        "জনসেবা ৯৯৯, ইমেইল, মিনি ব্রাউজার, ভয়েস TTS, মেট্রিক্স ও আইডি কার্ড",
                                        "Citizen 999, Email, Mini Browser, Voice TTS, Analytics & ID Card"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioTheme.colors.mutedText
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = StudioTheme.colors.accentEmerald
                            )
                        }
                    }
                }
            }

            // Preferences Card (Language + Theme + Code font size)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                tint = StudioTheme.colors.accentCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr("অ্যাপের ভাষা", "App Language"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            AppLanguage.entries.forEachIndexed { index, lang ->
                                SegmentedButton(
                                    selected = appLanguage == lang,
                                    onClick = { onLanguageChange(lang) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = AppLanguage.entries.size
                                    ),
                                    modifier = Modifier.testTag("lang_${lang.name.lowercase()}")
                                ) {
                                    Text(lang.label, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }

                        Text(
                            text = tr("অ্যাপিয়ারেন্স ও কোড প্রিভিউ", "Appearance & Code Preview"),
                            style = MaterialTheme.typography.titleMedium
                        )

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ThemeMode.entries.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = ThemeMode.entries.size
                                    ),
                                    modifier = Modifier.testTag("theme_${mode.name.lowercase()}")
                                ) {
                                    Text(
                                        if (appLanguage == AppLanguage.BN) mode.labelBn else mode.labelEn,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr("কোড ফন্ট সাইজ", "Code Font Size"),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { if (codeFontSizeSp > 11) onCodeFontSizeChange(codeFontSizeSp - 1) },
                                enabled = codeFontSizeSp > 11,
                                modifier = Modifier.testTag("code_font_decrease")
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = tr("ফন্ট ছোট করুন", "Decrease font size"))
                            }
                            Text(
                                text = "${codeFontSizeSp}sp",
                                style = MaterialTheme.typography.labelMedium,
                                color = StudioTheme.colors.accentCyan
                            )
                            IconButton(
                                onClick = { if (codeFontSizeSp < 18) onCodeFontSizeChange(codeFontSizeSp + 1) },
                                enabled = codeFontSizeSp < 18,
                                modifier = Modifier.testTag("code_font_increase")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = tr("ফন্ট বড় করুন", "Increase font size"))
                            }
                        }

                        CodeBlockCard(
                            language = "kotlin",
                            code = "val studio = \"Coding Studio\"\nprintln(\"Welcome! — \$studio\")",
                            fontSizeSp = codeFontSizeSp
                        )
                    }
                }
            }

            // Stack & Security Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr("ইঞ্জিন ও নিরাপত্তা", "Engine & Security"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        StatusRow(
                            icon = Icons.Rounded.Verified,
                            tint = StudioTheme.colors.accentCyan,
                            title = "Firebase AI Logic (Gemini)",
                            subtitle = tr("স্ট্রিমিং কোডিং অ্যাসিস্ট্যান্স ও অটো-ফেইলওভার", "Streaming coding assistance with auto-failover")
                        )
                        StatusRow(
                            icon = Icons.Rounded.Security,
                            tint = StudioTheme.colors.accentEmerald,
                            title = "Firebase App Check",
                            subtitle = tr("ক্লায়েন্ট API কী ছাড়াই নিরাপদ রিকোয়েস্ট", "Secure attestation with zero client API keys")
                        )
                        StatusRow(
                            icon = Icons.Rounded.CloudDone,
                            tint = StudioTheme.colors.accentAmber,
                            title = "Firestore Enterprise Sync",
                            subtitle = tr("ইউজারের নিজস্ব সেশন, স্নিপেট ও নোটস আইসোলেশন", "Per-user isolated sessions, snippets, and notes")
                        )
                    }
                }
            }

            // Signed-in User Account Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = userDisplayName?.ifBlank { null } ?: tr("ডেভেলপার অ্যাকাউন্ট", "Developer Account"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = userEmail ?: "Google Sign-In",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioTheme.colors.mutedText
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tr("সাইন-আউট করুন", "Sign Out"), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = StudioTheme.colors.mutedText
            )
        }
    }
}

@Composable
private fun StatusRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = StudioTheme.colors.mutedText
            )
        }
    }
}
