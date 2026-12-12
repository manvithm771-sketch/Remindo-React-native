package com.pixel.callreminderprototype.feature.todo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.BrushStrokeRow
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.domain.model.TodoItem
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun TodoTaskCard(
    item: TodoItem,
    isFutureLocked: Boolean,
    onSwipeCompleted: () -> Unit,
    onSwipeMissed: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dragX by remember(item.id) { mutableFloatStateOf(0f) }
    var futureHintMessage by remember(item.id) { mutableStateOf<String?>(null) }
    val swipeThreshold = 140f

    val canSwipe = !item.completed && !item.missed

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        if (canSwipe && abs(dragX) > 12f) {
            val isRight = dragX > 0f
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (isRight) RemindoColors.StatusCompleted else RemindoColors.StatusMissed)
                    .padding(horizontal = 24.dp),
                contentAlignment = if (isRight) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                Text(
                    text = if (isRight) "Completed" else "Missed",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        Column(
            modifier = Modifier
                .offset { IntOffset(dragX.roundToInt(), 0) }
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(RemindoColors.WarmCardTan)
                .border(1.5.dp, RemindoColors.EspressoBorder.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
                .pointerInput(item.id, canSwipe, isFutureLocked) {
                    if (!canSwipe) return@pointerInput
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, delta ->
                            dragX = (dragX + delta).coerceIn(-220f, 220f)
                        },
                        onDragEnd = {
                            if (abs(dragX) >= swipeThreshold) {
                                if (isFutureLocked) {
                                    val days = DateTimeUtils.daysUntilTask(item.dueAt ?: System.currentTimeMillis())
                                    futureHintMessage = "$days days after you complete this task"
                                } else if (dragX > 0f) {
                                    onSwipeCompleted()
                                } else {
                                    onSwipeMissed()
                                }
                            }
                            dragX = 0f
                        },
                        onDragCancel = { dragX = 0f }
                    )
                }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BrushStrokeRow(seed = item.id)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val statusLabel = when {
                        item.completed -> "Completed" to RemindoColors.StatusCompleted
                        item.missed -> "Missed" to RemindoColors.StatusMissed
                        else -> "Pending" to RemindoColors.StatusPending
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = statusLabel.second.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = statusLabel.first,
                            color = statusLabel.second,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete task",
                            tint = RemindoColors.BrownSubtle,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = item.title,
                    color = RemindoColors.InkBlack,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (item.completed) TextDecoration.LineThrough else TextDecoration.None
                    )
                )

                if (item.completed) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val seed = abs(item.id.hashCode())
                        val path = Path().apply {
                            val y1 = size.height * 0.48f
                            val y2 = size.height * (0.42f + (seed % 15) / 100f)
                            moveTo(0f, y1)
                            quadraticTo(size.width * 0.45f, y2 - 6f, size.width * 0.96f, y2)
                        }
                        drawPath(
                            path = path,
                            color = RemindoColors.StatusCompleted.copy(alpha = 0.55f),
                            style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }

            val dueAt = item.dueAt
            if (dueAt != null) {
                val dateText = if (item.hasTime) {
                    DateTimeUtils.formatDateTimeMedium(dueAt)
                } else {
                    DateTimeUtils.formatShortCardDate(dueAt)
                }
                Text(
                    text = dateText,
                    color = RemindoColors.BrownSubtle,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (futureHintMessage != null) {
                Text(
                    text = futureHintMessage.orEmpty(),
                    color = RemindoColors.ActionOrange,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
