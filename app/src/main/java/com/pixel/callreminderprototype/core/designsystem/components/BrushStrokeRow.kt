package com.pixel.callreminderprototype.core.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.R
import kotlin.math.abs

private val BrushStrokes = intArrayOf(
    R.drawable.brush_stroke_1,
    R.drawable.brush_stroke_2,
    R.drawable.brush_stroke_3,
    R.drawable.brush_stroke_4,
    R.drawable.brush_stroke_5,
    R.drawable.brush_stroke_6,
    R.drawable.brush_stroke_7,
    R.drawable.brush_stroke_8
)

private val BrushCircles = intArrayOf(
    R.drawable.brush_circle_1,
    R.drawable.brush_circle_2,
    R.drawable.brush_circle_3,
    R.drawable.brush_circle_4,
    R.drawable.brush_circle_5,
    R.drawable.brush_circle_6,
    R.drawable.brush_circle_7,
    R.drawable.brush_circle_8
)

@DrawableRes
fun brushStrokeForSeed(seed: String): Int {
    val idx = abs(seed.hashCode()) % BrushStrokes.size
    return BrushStrokes[idx]
}

@DrawableRes
fun brushCircleForSeed(seed: String): Int {
    val idx = abs((seed + "_c").hashCode()) % BrushCircles.size
    return BrushCircles[idx]
}

@Composable
fun BrushStrokeRow(
    seed: String,
    modifier: Modifier = Modifier,
    showCircle: Boolean = true
) {
    val strokeRes = remember(seed) { brushStrokeForSeed(seed) }
    val circleRes = remember(seed) { brushCircleForSeed(seed) }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showCircle) {
            Image(
                painter = painterResource(id = circleRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Image(
            painter = painterResource(id = strokeRes),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .width(72.dp)
                .height(10.dp)
        )
    }
}
