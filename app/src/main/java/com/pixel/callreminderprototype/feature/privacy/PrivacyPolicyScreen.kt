package com.pixel.callreminderprototype.feature.privacy

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            RowHeader(onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                RemindoColors.PrivacyRedStart,
                                RemindoColors.PrivacyRedMid,
                                RemindoColors.PrivacyRedEnd
                            )
                        )
                    )
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val ink = Color(0xFF080807)

                Text(
                    text = "Remindo is a personal productivity application designed to help users manage reminders, To-do lists, automated reminders, and more.",
                    color = ink,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Your privacy matters to us. This Privacy Policy explains what information Remindo uses, how that information is handled, why certain Android permissions are required, and what choices you have regarding your information.",
                    color = ink,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "By using Remindo, you acknowledge the practices described in this Privacy Policy.",
                    color = ink,
                    style = MaterialTheme.typography.bodyLarge
                )

                PolicySection(
                    title = "Location Information",
                    body = "Remindo may access your device's location to identify your district and provide relevant weather information through the Weather Report feature. Remindo does not continuously ask for or track your location in the background.",
                    ink = ink
                )

                PolicySection(
                    title = "Dropbuy",
                    body = "When you use Dropbuy, you may provide product links and target prices for price tracking. Product information is stored locally on your device.",
                    ink = ink
                )

                PolicySection(
                    title = "Data Storage and Security",
                    body = "Remindo is designed to keep application information locally on your device. We do not sell your information because your data is stored locally on your device.",
                    ink = ink
                )

                PolicySection(
                    title = "External Websites and Services",
                    body = "Remindo may allow you to interact with external websites and services, including shopping websites through Dropbuy, to check product prices and images.",
                    ink = ink
                )

                PolicySection(
                    title = "Contact Us",
                    body = "If you have questions, concerns, or requests regarding this Privacy Policy, go to Feedback & Issues in Settings and tap Issues or Feature request & feedback.",
                    ink = ink
                )

                HorizontalDivider(color = Color.Black.copy(alpha = 0.25f))

                Text("Thank you for using", color = ink, style = MaterialTheme.typography.titleMedium)

                RemindoHandwrittenSignature(
                    modifier = Modifier
                        .width(240.dp)
                        .height(94.dp)
                )
            }
        }
    }
}

@Composable
private fun RowHeader(onBack: () -> Unit) {
    androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Text("Privacy & Policy", color = Color.White, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
private fun PolicySection(title: String, body: String, ink: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            color = ink,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
        )
        Text(text = body, color = ink, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun RemindoHandwrittenSignature(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 430f
        val sy = size.height / 170f
        fun p(x: Float, y: Float) = Offset(x * sx, y * sy)

        val strokeStyle = Stroke(
            width = 4.2f * ((sx + sy) / 2f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        val strokes = listOf(
            Path().apply {
                moveTo(48f * sx, 100f * sy)
                cubicTo(26f * sx, 91f * sy, 18f * sx, 72f * sy, 22f * sx, 49f * sy)
                cubicTo(26f * sx, 22f * sy, 39f * sx, 10f * sy, 66f * sx, 10f * sy)
                cubicTo(91f * sx, 10f * sy, 105f * sx, 18f * sy, 105f * sx, 38f * sy)
                cubicTo(105f * sx, 58f * sy, 88f * sx, 81f * sy, 69f * sx, 94f * sy)
                cubicTo(60f * sx, 100f * sy, 52f * sx, 103f * sy, 43f * sx, 103f * sy)
            },
            Path().apply {
                moveTo(49f * sx, 34f * sy)
                cubicTo(50f * sx, 68f * sy, 50f * sx, 111f * sy, 51f * sx, 151f * sy)
            },
            Path().apply {
                moveTo(51f * sx, 103f * sy)
                cubicTo(75f * sx, 99f * sy, 91f * sx, 112f * sy, 101f * sx, 139f * sy)
                lineTo(112f * sx, 158f * sy)
            },
            Path().apply {
                moveTo(108f * sx, 145f * sy)
                cubicTo(116f * sx, 133f * sy, 125f * sx, 126f * sy, 132f * sx, 130f * sy)
                cubicTo(137f * sx, 134f * sy, 130f * sx, 145f * sy, 120f * sx, 146f * sy)
                cubicTo(113f * sx, 147f * sy, 108f * sx, 143f * sy, 108f * sx, 138f * sy)
            },
            Path().apply {
                moveTo(132f * sx, 145f * sy)
                cubicTo(143f * sx, 147f * sy, 153f * sx, 148f * sy, 161f * sx, 143f * sy)
                cubicTo(168f * sx, 138f * sy, 166f * sx, 125f * sy, 176f * sx, 125f * sy)
                cubicTo(185f * sx, 125f * sy, 187f * sx, 140f * sy, 195f * sx, 140f * sy)
                cubicTo(202f * sx, 140f * sy, 204f * sx, 132f * sy, 209f * sx, 130f * sy)
            },
            Path().apply {
                moveTo(211f * sx, 129f * sy)
                cubicTo(211f * sx, 138f * sy, 211f * sx, 145f * sy, 217f * sx, 146f * sy)
                cubicTo(224f * sx, 147f * sy, 228f * sx, 139f * sy, 228f * sx, 131f * sy)
            },
            Path().apply {
                moveTo(228f * sx, 119f * sy)
                cubicTo(228f * sx, 127f * sy, 229f * sx, 139f * sy, 236f * sx, 144f * sy)
                cubicTo(244f * sx, 149f * sy, 252f * sx, 143f * sy, 259f * sx, 137f * sy)
            },
            Path().apply {
                moveTo(260f * sx, 130f * sy)
                cubicTo(255f * sx, 139f * sy, 258f * sx, 147f * sy, 267f * sx, 147f * sy)
                cubicTo(277f * sx, 147f * sy, 283f * sx, 138f * sy, 282f * sx, 130f * sy)
                cubicTo(281f * sx, 122f * sy, 271f * sx, 120f * sy, 265f * sx, 126f * sy)
                cubicTo(260f * sx, 131f * sy, 260f * sx, 139f * sy, 264f * sx, 144f * sy)
            },
            Path().apply {
                moveTo(282f * sx, 130f * sy)
                cubicTo(290f * sx, 136f * sy, 296f * sx, 145f * sy, 305f * sx, 145f * sy)
                cubicTo(314f * sx, 145f * sy, 319f * sx, 135f * sy, 319f * sx, 121f * sy)
                lineTo(319f * sx, 75f * sy)
            },
            Path().apply {
                moveTo(319f * sx, 121f * sy)
                cubicTo(319f * sx, 138f * sy, 315f * sx, 151f * sy, 304f * sx, 151f * sy)
                cubicTo(295f * sx, 151f * sy, 290f * sx, 144f * sy, 288f * sx, 137f * sy)
            },
            Path().apply {
                moveTo(320f * sx, 139f * sy)
                cubicTo(328f * sx, 146f * sy, 339f * sx, 148f * sy, 349f * sx, 144f * sy)
                cubicTo(359f * sx, 140f * sy, 364f * sx, 130f * sy, 359f * sx, 123f * sy)
                cubicTo(354f * sx, 116f * sy, 342f * sx, 119f * sy, 337f * sx, 127f * sy)
                cubicTo(331f * sx, 136f * sy, 338f * sx, 145f * sy, 349f * sx, 145f * sy)
            },
            Path().apply {
                moveTo(120f * sx, 160f * sy)
                cubicTo(190f * sx, 166f * sy, 286f * sx, 165f * sy, 420f * sx, 158f * sy)
            }
        )

        strokes.forEach { drawPath(it, color = Color.Black, style = strokeStyle) }
        drawCircle(Color.Black, radius = 3.5f * sx, center = p(228f, 105f))
        drawCircle(Color.Black, radius = 2.8f * sx, center = p(379f, 143f))
        drawCircle(Color.Black, radius = 2.8f * sx, center = p(394f, 143f))
    }
}
