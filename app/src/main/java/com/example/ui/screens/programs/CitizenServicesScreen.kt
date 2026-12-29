package com.example.ui.screens.programs

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.data.AppLanguage
import com.example.data.CitizenServicesData
import com.example.data.ServiceCategory
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioTheme

@Composable
fun CitizenServicesScreen(
    onBack: () -> Unit,
    onAskAi: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ServiceCategory.ALL) }

    val filteredHelplines = remember(query, selectedCategory) {
        CitizenServicesData.helplines.filter { h ->
            val catOk = selectedCategory == ServiceCategory.ALL || h.category == selectedCategory
            val qOk = query.isBlank() ||
                h.nameBn.contains(query, true) ||
                h.nameEn.contains(query, true) ||
                h.number.contains(query, true) ||
                h.descBn.contains(query, true) ||
                h.descEn.contains(query, true)
            catOk && qOk
        }
    }

    fun dialNumber(number: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
            context.startActivity(intent)
        }.onFailure {
            onShowMessage("Dialer app not available.")
        }
    }

    fun openUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            onShowMessage("Browser not available.")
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
                    .widthIn(max = 720.dp)
                    .padding(start = 6.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("citizen_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = tr("ফিরে যান", "Back"))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tr("A-Z জনসেবা ও জরুরি হেল্পলাইন", "Citizen Services & SOS"), style = MaterialTheme.typography.titleLarge)
                        Text(
                            tr("এক ট্যাপে সরাসরি কল ও সরকারি পোর্টাল", "One-tap dialer & official Bangladesh portals"),
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioTheme.colors.mutedText
                        )
                    }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(tr("৯৯৯, স্বাস্থ্য, পাসপোর্ট খুঁজুন...", "Search 999, health, passport...")) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(start = 10.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(start = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ServiceCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(if (appLanguage == AppLanguage.BN) cat.labelBn else cat.labelEn) }
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "sim_check_helper") {
                OutlinedButton(
                    onClick = {
                        onAskAi(
                            if (appLanguage == AppLanguage.BN) {
                                "বাংলাদেশে আমার NID দিয়ে কয়টি সিম নিবন্ধিত আছে (*16001#), নতুন ই-পাসপোর্ট আবেদন এবং অনলাইন GD করার ধাপগুলো সংক্ষেপে বলো।"
                            } else {
                                "Briefly explain how to check SIM ownership (*16001#), apply for an e-Passport, and file an online GD in Bangladesh."
                            }
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr("SIM, NID ও ই-পাসপোর্ট গাইড AI-তে দেখুন", "Ask AI: SIM (*16001#), NID & Passport guide"))
                }
            }

            items(filteredHelplines, key = { it.id }) { help ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = help.number,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (help.tollFree) StudioTheme.colors.accentEmerald else StudioTheme.colors.accentCyan,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (help.tollFree) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = StudioTheme.colors.accentEmerald.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = tr("ফ্রি", "FREE"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StudioTheme.colors.accentEmerald,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (appLanguage == AppLanguage.BN) help.nameBn else help.nameEn,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (appLanguage == AppLanguage.BN) help.descBn else help.descEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioTheme.colors.mutedText
                            )
                            Text(
                                text = if (appLanguage == AppLanguage.BN) help.hoursBn else help.hoursEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioTheme.colors.accentAmber
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = { dialNumber(help.number) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StudioTheme.colors.accentEmerald,
                                contentColor = Color(0xFF022C22)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(48.dp).testTag("dial_${help.number}")
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr("কল", "Call"))
                        }
                    }
                }
            }

            item(key = "portals_header") {
                Text(
                    text = tr("অফিসিয়াল সরকারি পোর্টাল", "Official Government Portals"),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(CitizenServicesData.portals, key = { it.id }) { portal ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, StudioTheme.colors.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (appLanguage == AppLanguage.BN) portal.titleBn else portal.titleEn,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = portal.url,
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioTheme.colors.accentCyan
                            )
                        }
                        IconButton(onClick = { openUrl(portal.url) }) {
                            Icon(
                                imageVector = Icons.Outlined.OpenInNew,
                                contentDescription = tr("খুলুন", "Open portal")
                            )
                        }
                    }
                }
            }
        }
    }
}
