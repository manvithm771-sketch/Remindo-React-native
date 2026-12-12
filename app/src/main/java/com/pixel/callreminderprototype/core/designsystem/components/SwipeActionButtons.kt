package com.pixel.callreminderprototype.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun SwipeRightButton(
    label: String,
    enabled: Boolean = true,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbSizeDp = 46.dp
    val horizontalPadDp = 5.dp
    val density = LocalDensity.current

    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    var awaitingCommit by remember { mutableStateOf(false) }

    val thumbPx = with(density) { thumbSizeDp.toPx() }
    val padPx = with(density) { horizontalPadDp.toPx() }
    val maxOffsetPx = (trackWidthPx - thumbPx - padPx * 2f).coerceAtLeast(1f)

    LaunchedEffect(awaitingCommit) {
        if (awaitingCommit) {
            delay(1_000L)
            onCompleted()
            dragOffsetPx = 0f
            awaitingCommit = false
        }
    }

    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> RemindoColors.MutedGray.copy(alpha = 0.25f)
            awaitingCommit -> RemindoColors.SuccessGreen
            else -> RemindoColors.EspressoDark
        },
        label = "swipeSaveTrack"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
            .border(1.5.dp, RemindoColors.EspressoBorder, RoundedCornerShape(999.dp))
            .onSizeChanged { trackWidthPx = it.width.toFloat() }
            .padding(horizontal = horizontalPadDp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = if (awaitingCommit) "Confirming..." else label,
            color = if (enabled) Color.White else Color.White.copy(alpha = 0.55f),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.align(Alignment.Center)
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                .size(thumbSizeDp)
                .clip(CircleShape)
                .background(if (awaitingCommit) Color.White else RemindoColors.ActionOrange)
                .pointerInput(enabled, awaitingCommit, maxOffsetPx) {
                    if (!enabled || awaitingCommit) return@pointerInput
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            dragOffsetPx = (dragOffsetPx + dragAmount).coerceIn(0f, maxOffsetPx)
                        },
                        onDragEnd = {
                            if (dragOffsetPx >= maxOffsetPx * 0.72f) {
                                dragOffsetPx = maxOffsetPx
                                awaitingCommit = true
                            } else {
                                dragOffsetPx = 0f
                            }
                        },
                        onDragCancel = {
                            dragOffsetPx = 0f
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (awaitingCommit) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = label,
                tint = if (awaitingCommit) RemindoColors.SuccessGreen else Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun SwipeDeleteButton(
    label: String = "Swipe right to delete",
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbSizeDp = 44.dp
    val horizontalPadDp = 5.dp
    val density = LocalDensity.current

    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    var armedDelete by remember { mutableStateOf(false) }

    val thumbPx = with(density) { thumbSizeDp.toPx() }
    val padPx = with(density) { horizontalPadDp.toPx() }
    val maxOffsetPx = (trackWidthPx - thumbPx - padPx * 2f).coerceAtLeast(1f)

    LaunchedEffect(armedDelete) {
        if (armedDelete) {
            delay(2_000L)
            onDelete()
            dragOffsetPx = 0f
            armedDelete = false
        }
    }

    val trackColor by animateColorAsState(
        targetValue = if (armedDelete) RemindoColors.DeleteRed else Color(0xFF3E1919),
        label = "swipeDeleteTrack"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
            .border(1.5.dp, RemindoColors.DeleteRed.copy(alpha = 0.75f), RoundedCornerShape(999.dp))
            .onSizeChanged { trackWidthPx = it.width.toFloat() }
            .padding(horizontal = horizontalPadDp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = if (armedDelete) "Deleting in 2s..." else label,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.align(Alignment.Center)
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                .size(thumbSizeDp)
                .clip(CircleShape)
                .background(if (armedDelete) Color.White else RemindoColors.DeleteRed)
                .pointerInput(armedDelete, maxOffsetPx) {
                    if (armedDelete) return@pointerInput
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            dragOffsetPx = (dragOffsetPx + dragAmount).coerceIn(0f, maxOffsetPx)
                        },
                        onDragEnd = {
                            if (dragOffsetPx >= maxOffsetPx * 0.72f) {
                                dragOffsetPx = maxOffsetPx
                                armedDelete = true
                            } else {
                                dragOffsetPx = 0f
                            }
                        },
                        onDragCancel = {
                            dragOffsetPx = 0f
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = label,
                tint = if (armedDelete) RemindoColors.DeleteRed else Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
