package com.pixel.callreminderprototype.feature.faq

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground

private data class FaqEntry(val question: String, val answer: String)

private val REMINDO_FAQS = listOf(
    FaqEntry(
        "How do I create a reminder?",
        "Open the Reminder page, tap Add Call, enter your reminder title and what you remind, select the date and time, and swipe right to save your reminder."
    ),
    FaqEntry(
        "How do I edit or delete an existing reminder?",
        "Open your Reminder list or tap a reminder card to view details, then tap Edit or swipe right on the delete bar."
    ),
    FaqEntry(
        "How do I create a To-do task?",
        "Open the To-Do page, tap Add Task, enter your task details, select a date and optional notification time, and swipe right to save."
    ),
    FaqEntry(
        "What is Automation in Remindo?",
        "Automation helps you manage scheduled activities through Tablets, Auto Reminder, Hydration, Weather Report, and Dropbuy. Once configured, Remindo reminds you automatically."
    ),
    FaqEntry(
        "How do I set an Automation Reminder?",
        "Open the Automation page, select the category you want, tap Add, fill in the details and time, and swipe right to save."
    ),
    FaqEntry(
        "What is Dropbuy, and how does it work?",
        "Dropbuy helps you track products toward your target price. Paste a product link or share message, review the price details, set your target price and check interval, and Remindo checks in the background."
    ),
    FaqEntry(
        "What happens if I clear Remindo's app data or uninstall the app?",
        "Remindo stores your information locally on your device. If you clear app data or uninstall Remindo, your locally stored reminders, To-do tasks, and tracked products will be permanently deleted."
    ),
    FaqEntry(
        "What should I do if Remindo is not reminding me?",
        "Check Settings > Permissions to verify Notifications, Alarms & Reminders, Phone Status, and the ReminDO Calling Account are enabled, and ensure battery optimization does not restrict background execution."
    )
)

@Composable
fun FaqScreen(onBack: () -> Unit) {
    var expandedIndex by remember { mutableIntStateOf(0) }

    UniverseDustBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text("FAQ", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(RemindoColors.DarkSurface)
                        .border(1.dp, RemindoColors.DarkBorder, RoundedCornerShape(22.dp))
                ) {
                    REMINDO_FAQS.forEachIndexed { idx, faq ->
                        val expanded = expandedIndex == idx
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedIndex = if (expanded) -1 else idx }
                                .padding(horizontal = 18.dp, vertical = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(modifier = Modifier.weight(1f).padding(end = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = (idx + 1).toString().padStart(2, '0'),
                                        color = RemindoColors.ActiveNavTan,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(faq.question, color = Color.White, style = MaterialTheme.typography.titleMedium)
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            if (expanded) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = faq.answer,
                                    color = RemindoColors.DarkTextMuted,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(start = 28.dp)
                                )
                            }
                        }
                        if (idx < REMINDO_FAQS.lastIndex) {
                            HorizontalDivider(color = RemindoColors.DarkDivider)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeedbackScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val whatsAppNumber = "916366381703"

    fun openWhatsApp(message: String) {
        val url = "https://wa.me/$whatsAppNumber?text=${Uri.encode(message)}"
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    UniverseDustBackground {
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Feedback & Issues", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(RemindoColors.CardGreenBg)
                    .clickable { openWhatsApp("Hello Remindo Team, I have a feature request.") }
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = RemindoColors.CardCreamText)
                Text(
                    text = "Feature request & feedback",
                    color = RemindoColors.CardCreamText,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Share ideas directly with the ReminDO team via WhatsApp.",
                    color = RemindoColors.CardCreamText.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(RemindoColors.CardRedBg)
                    .clickable { openWhatsApp("Hello Remindo Team, I found an issue in the Remindo app.") }
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Message, contentDescription = null, tint = RemindoColors.CardCreamText)
                Text(
                    text = "Issues",
                    color = RemindoColors.CardCreamText,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Report a bug or scheduling problem via WhatsApp.",
                    color = RemindoColors.CardCreamText.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
