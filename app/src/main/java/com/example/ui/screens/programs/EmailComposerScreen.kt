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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.data.AppLanguage
import com.example.data.EmailTemplatesData
import com.example.ui.theme.StudioTheme

@Composable
fun EmailComposerScreen(
    onBack: () -> Unit,
    onAskAi: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val appLanguage = LocalAppLanguage.current
    val templates = remember { EmailTemplatesData.templates }

    var selectedId by remember { mutableStateOf(templates.first().id) }
    var recipient by remember { mutableStateOf("") }
    var subject by remember(appLanguage) {
        mutableStateOf(if (appLanguage == AppLanguage.BN) templates.first().subjectBn else templates.first().subjectEn)
    }
    var body by remember(appLanguage) {
        mutableStateOf(if (appLanguage == AppLanguage.BN) templates.first().bodyBn else templates.first().bodyEn)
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(start = 6.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("email_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = tr("ফিরে যান", "Back"))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(tr("ইমেইল ও জিডি কম্পোজার", "Email & GD Composer"), style = MaterialTheme.typography.titleLarge)
                    Text(
                        tr("প্রস্তুত টেমপ্লেট, AI পলিশ ও সরাসরি সেন্ড", "Templates, AI polish & send via mail app"),
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioTheme.colors.mutedText
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(templates, key = { it.id }) { tpl ->
                    FilterChip(
                        selected = selectedId == tpl.id,
                        onClick = {
                            selectedId = tpl.id
                            subject = if (appLanguage == AppLanguage.BN) tpl.subjectBn else tpl.subjectEn
                            body = if (appLanguage == AppLanguage.BN) tpl.bodyBn else tpl.bodyEn
                        },
                        label = { Text(if (appLanguage == AppLanguage.BN) tpl.titleBn else tpl.titleEn) }
                    )
                }
            }

            OutlinedTextField(
                value = recipient,
                onValueChange = { recipient = it },
                label = { Text(tr("প্রাপকের ইমেইল (ঐচ্ছিক)", "Recipient Email (optional)")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("email_recipient_input")
            )

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text(tr("বিষয় (Subject)", "Subject")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("email_subject_input")
            )

            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text(tr("মূল লেখা (Body)", "Message Body")) },
                minLines = 9,
                maxLines = 18,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("email_body_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString("Subject: $subject\n\n$body"))
                        onShowMessage(if (appLanguage == AppLanguage.BN) "ইমেইল কপি হয়েছে!" else "Email copied!")
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("কপি", "Copy"))
                }
                OutlinedButton(
                    onClick = {
                        onAskAi(
                            if (appLanguage == AppLanguage.BN) {
                                "নিচের ইমেইল/আবেদনটি আরও পেশাদার, স্পষ্ট ও সুন্দর বাংলায় এবং ইংরেজিতে লিখে দাও:\n\nবিষয়: $subject\n\n$body"
                            } else {
                                "Polish this email to sound clear, professional, and concise:\n\nSubject: $subject\n\n$body"
                            }
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("AI পলিশ", "AI Polish"))
                }
            }

            Button(
                onClick = {
                    val mailto = Uri.parse("mailto:${Uri.encode(recipient.trim())}")
                    val intent = Intent(Intent.ACTION_SENDTO, mailto).apply {
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        putExtra(Intent.EXTRA_TEXT, body)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(intent, "Send Email"))
                    }.onFailure {
                        onShowMessage("No email app found.")
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("email_send_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(tr("ইমেইল অ্যাপ দিয়ে পাঠান", "Open in Email App"))
            }
        }
    }
}
