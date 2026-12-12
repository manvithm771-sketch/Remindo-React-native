package com.pixel.callreminderprototype.feature.dropbuy

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max

@Composable
fun DropbuyPriceChart(
    product: DropbuyProduct,
    modifier: Modifier = Modifier
) {
    val history = remember(product.priceHistory) {
        product.priceHistory
            .filter { (it.price.toDoubleOrNull() ?: -1.0) >= 0.0 && it.timestamp > 0L }
            .sortedBy { it.timestamp }
    }

    if (history.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(RemindoColors.DropbuyCardBg)
                .border(2.dp, RemindoColors.DropbuyBorder, RoundedCornerShape(16.dp))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Your graph will begin when the first successful price check is recorded.",
                color = RemindoColors.DropbuyBorder,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    val addedPoint = history.first()
    val addedPrice = addedPoint.price.toDoubleOrNull() ?: 0.0
    val visibleHistory = history.takeLast(10)
    val targetPrice = product.targetPrice.toDoubleOrNull()
    val validTarget = targetPrice != null && targetPrice >= 0.0

    val referenceGaps = listOf(10.0, 10.0, 25.0, 25.0)
    val offsets = mutableListOf(0.0)
    var cumulativeOffset = 0.0
    for (gap in referenceGaps) {
        cumulativeOffset += gap
        offsets.add(cumulativeOffset)
        offsets.add(-cumulativeOffset)
    }

    val visibleDeviations = visibleHistory.map { abs((it.price.toDoubleOrNull() ?: addedPrice) - addedPrice) }.toMutableList()
    if (validTarget && targetPrice != null) {
        visibleDeviations.add(abs(targetPrice - addedPrice))
    }
    val maxDev = max(cumulativeOffset, visibleDeviations.maxOrNull() ?: cumulativeOffset)
    val extraSteps = max(0, ceil((maxDev - cumulativeOffset) / 25.0).toInt())
    for (step in 1..extraSteps) {
        val ext = cumulativeOffset + step * 25.0
        offsets.add(ext)
        offsets.add(-ext)
    }
    val targetOffset = if (validTarget && targetPrice != null) targetPrice - addedPrice else null
    if (targetOffset != null && offsets.none { abs(it - targetOffset) < 1e-6 }) {
        offsets.add(targetOffset)
    }
    val tickOffsets = offsets.sortedDescending()

    val currencySym = DateTimeUtils.currencySymbol(product.currency)
    val chartWidthDp = max(360, (visibleHistory.size - 1) * 70 + 130).dp
    val density = LocalDensity.current

    val labelPaint = remember(density) {
        Paint().apply {
            isAntiAlias = true
            textSize = with(density) { 10.dp.toPx() }
            color = android.graphics.Color.parseColor("#B8B4A2")
        }
    }
    val boldTargetPaint = remember(density) {
        Paint().apply {
            isAntiAlias = true
            textSize = with(density) { 10.dp.toPx() }
            isFakeBoldText = true
            color = android.graphics.Color.parseColor("#35C65F")
        }
    }
    val boldAddedPaint = remember(density) {
        Paint().apply {
            isAntiAlias = true
            textSize = with(density) { 10.dp.toPx() }
            isFakeBoldText = true
            color = android.graphics.Color.parseColor("#E8E2CE")
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(RemindoColors.DropbuyCardBg)
            .border(2.dp, RemindoColors.DropbuyBorder, RoundedCornerShape(16.dp))
            .horizontalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Canvas(
            modifier = Modifier
                .width(chartWidthDp)
                .height(250.dp)
        ) {
            val left = 64.dp.toPx()
            val right = size.width - 18.dp.toPx()
            val top = 26.dp.toPx()
            val bottom = size.height - 34.dp.toPx()
            val refStep = (bottom - top) / max(1, tickOffsets.size - 1)

            fun xFor(index: Int): Float =
                if (visibleHistory.size == 1) (left + right) / 2f
                else left + (index.toFloat() / (visibleHistory.size - 1)) * (right - left)

            fun yFor(value: Double): Float {
                val offset = value - addedPrice
                for (i in 0 until tickOffsets.size - 1) {
                    val upper = tickOffsets[i]
                    val lower = tickOffsets[i + 1]
                    if (offset <= upper && offset >= lower) {
                        val frac = if (upper == lower) 0.0 else (upper - offset) / (upper - lower)
                        return (top + (i + frac) * refStep).toFloat()
                    }
                }
                return if (offset > tickOffsets.first()) top else bottom
            }

            // Reference lines and Y labels
            tickOffsets.forEach { off ->
                val value = max(0.0, addedPrice + off)
                val y = yFor(addedPrice + off)
                val isTarget = targetOffset != null && abs(off - targetOffset) < 1e-6
                val isAdded = off == 0.0
                val lineColor = when {
                    isTarget -> RemindoColors.DropbuyGreen
                    else -> RemindoColors.DropbuyBorder.copy(alpha = 0.65f)
                }
                drawLine(
                    color = lineColor,
                    start = Offset(left, y),
                    end = Offset(right, y),
                    strokeWidth = if (isTarget || isAdded) 3.5f else 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
                val paint = when {
                    isTarget -> boldTargetPaint
                    isAdded -> boldAddedPaint
                    else -> labelPaint
                }
                val formatted = "$currencySym${value.toInt()}"
                drawContext.canvas.nativeCanvas.drawText(formatted, 2f, y + 4.dp.toPx(), paint)
            }

            val coords = visibleHistory.mapIndexed { idx, pt ->
                Offset(xFor(idx), yFor(pt.price.toDoubleOrNull() ?: addedPrice))
            }

            if (coords.size > 1) {
                val path = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) lineTo(coords[i].x, coords[i].y)
                }
                drawPath(
                    path = path,
                    color = RemindoColors.DropbuyBorder,
                    style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            coords.forEachIndexed { idx, offset ->
                drawCircle(
                    color = RemindoColors.DropbuyBorder,
                    radius = if (idx == 0) 11f else 8f,
                    center = offset
                )
            }

            // ADDED badge
            if (visibleHistory.first().timestamp == history.first().timestamp) {
                val badgeW = 92.dp.toPx()
                val badgeH = 20.dp.toPx()
                val bx = (coords.first().x - badgeW / 2f).coerceIn(left, (right - badgeW).coerceAtLeast(left))
                val by = (coords.first().y - badgeH - 10.dp.toPx()).coerceAtLeast(2.dp.toPx())
                drawRoundRect(
                    color = Color(0xFF3A3528),
                    topLeft = Offset(bx, by),
                    size = Size(badgeW, badgeH),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawContext.canvas.nativeCanvas.drawText(
                    "ADDED · $currencySym${addedPrice.toInt()}",
                    bx + 8.dp.toPx(),
                    by + 14.dp.toPx(),
                    boldAddedPaint
                )
            }

            // Time axis labels
            val showDates = (visibleHistory.last().timestamp - visibleHistory.first().timestamp) >= 86_400_000L
            val fmt = SimpleDateFormat(if (showDates) "dd MMM" else "HH:mm", Locale.US)
            drawLine(
                color = Color(0xFF625B4D),
                start = Offset(left, bottom + 10.dp.toPx()),
                end = Offset(right, bottom + 10.dp.toPx()),
                strokeWidth = 2f
            )
            coords.forEachIndexed { idx, pt ->
                val text = fmt.format(Date(visibleHistory[idx].timestamp))
                drawContext.canvas.nativeCanvas.drawText(
                    text,
                    (pt.x - 16.dp.toPx()).coerceIn(left, right - 32.dp.toPx()),
                    size.height - 6.dp.toPx(),
                    labelPaint
                )
            }
        }
    }
}
