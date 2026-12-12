package com.pixel.callreminderprototype.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors

@Composable
fun PermissionEditorialCard(
    stepLabel: String,
    title: String,
    description: String,
    granted: Boolean,
    buttonLabel: String,
    containerColor: Color,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(containerColor)
            .border(
                width = 1.dp,
                color = if (granted) RemindoColors.CardGreenAccent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stepLabel.uppercase(),
                color = RemindoColors.CardCreamText.copy(alpha = 0.72f),
                style = MaterialTheme.typography.labelSmall
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (granted) RemindoColors.CardGreenAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.12f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (granted) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = RemindoColors.CardGreenAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = if (granted) "Allowed" else "Required",
                        color = if (granted) RemindoColors.CardGreenAccent else RemindoColors.CardCreamText,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = title,
            color = RemindoColors.CardCreamText,
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            color = RemindoColors.CardCreamText.copy(alpha = 0.84f),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onActionClick,
            enabled = !granted,
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RemindoColors.CardCreamText,
                contentColor = containerColor,
                disabledContainerColor = RemindoColors.CardGreenAccent.copy(alpha = 0.2f),
                disabledContentColor = RemindoColors.CardGreenAccent
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (granted) "Permission Ready" else buttonLabel,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
