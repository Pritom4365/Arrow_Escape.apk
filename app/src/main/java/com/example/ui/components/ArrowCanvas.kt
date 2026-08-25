package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.PuzzleArrow
import com.example.model.TapRipple
import com.example.ui.theme.ArrowHint
import com.example.ui.theme.ArrowHintGlow
import com.example.ui.theme.ArrowNavy
import com.example.ui.theme.DotGridColor
import com.example.util.TapHitTester
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ArrowCanvas(
    rows: Int,
    cols: Int,
    arrows: List<PuzzleArrow>,
    isDotGridVisible: Boolean,
    hintedArrowId: Int?,
    slidingArrowId: Int?,
    slidingProgress: Float,
    shakingArrowId: Int?,
    latestTapRipple: TapRipple?,
    onArrowTapped: (PuzzleArrow, Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    // Pulse animation for hint
    val infiniteTransition = rememberInfiniteTransition(label = "hint_pulse")
    val hintGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    // Shake animation timer
    val shakeOscillation by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 80, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shake_offset"
    )

    BoxWithConstraints(
        modifier = modifier
            .padding(16.dp)
            .aspectRatio(cols.toFloat() / rows.toFloat())
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(rows, cols, arrows) {
                    detectTapGestures { tapOffset ->
                        val sizeW = size.width.toFloat()
                        val sizeH = size.height.toFloat()
                        val cellSize = min(sizeW / cols.toFloat(), sizeH / rows.toFloat())
                        val totalW = cellSize * cols.toFloat()
                        val totalH = cellSize * rows.toFloat()
                        val gridLeft = (sizeW - totalW) / 2f
                        val gridTop = (sizeH - totalH) / 2f

                        val clicked = TapHitTester.findClickedArrow(
                            tapX = tapOffset.x,
                            tapY = tapOffset.y,
                            arrows = arrows,
                            gridLeft = gridLeft,
                            gridTop = gridTop,
                            cellSize = cellSize
                        )

                        if (clicked != null) {
                            onArrowTapped(clicked, tapOffset)
                        }
                    }
                }
        ) {
            val cellSize = min(size.width / cols.toFloat(), size.height / rows.toFloat())
            val totalW = cellSize * cols.toFloat()
            val totalH = cellSize * rows.toFloat()
            val gridLeft = (size.width - totalW) / 2f
            val gridTop = (size.height - totalH) / 2f

            // 1. Draw Dot Grid
            if (isDotGridVisible) {
                drawDotGrid(
                    rows = rows,
                    cols = cols,
                    gridLeft = gridLeft,
                    gridTop = gridTop,
                    cellSize = cellSize
                )
            }

            // 2. Draw Arrows
            val strokeWidth = cellSize * 0.12f
            val arrowheadLength = cellSize * 0.38f

            for (arrow in arrows) {
                val isHinted = arrow.id == hintedArrowId
                val isSliding = arrow.id == slidingArrowId
                val isShaking = arrow.id == shakingArrowId

                var offsetX = 0f
                var offsetY = 0f

                if (isSliding) {
                    val slideDistance = maxOf(size.width, size.height) * 1.2f * slidingProgress
                    offsetX = arrow.direction.dx.toFloat() * slideDistance
                    offsetY = arrow.direction.dy.toFloat() * slideDistance
                } else if (isShaking) {
                    offsetX = shakeOscillation * (cellSize * 0.14f)
                }

                drawSingleArrow(
                    arrow = arrow,
                    gridLeft = gridLeft,
                    gridTop = gridTop,
                    cellSize = cellSize,
                    strokeWidth = strokeWidth,
                    arrowheadLength = arrowheadLength,
                    offsetX = offsetX,
                    offsetY = offsetY,
                    isHinted = isHinted,
                    hintAlpha = hintGlowAlpha
                )
            }

            // 3. Draw Tap Feedback Ripple
            if (latestTapRipple != null) {
                val elapsed = System.currentTimeMillis() - latestTapRipple.id
                if (elapsed in 0..400) {
                    val progress = elapsed / 400f
                    val radius = cellSize * 0.7f * progress
                    val alpha = (1f - progress) * 0.6f
                    drawCircle(
                        color = ArrowHintGlow.copy(alpha = alpha),
                        radius = radius,
                        center = latestTapRipple.position,
                        style = Stroke(width = 4.dp.toPx())
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawDotGrid(
    rows: Int,
    cols: Int,
    gridLeft: Float,
    gridTop: Float,
    cellSize: Float
) {
    val dotRadius = (cellSize * 0.055f).coerceIn(2.5f, 4.5f)
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val cx = gridLeft + c * cellSize + cellSize / 2f
            val cy = gridTop + r * cellSize + cellSize / 2f
            drawCircle(
                color = DotGridColor,
                radius = dotRadius,
                center = Offset(cx, cy)
            )
        }
    }
}

private fun DrawScope.drawSingleArrow(
    arrow: PuzzleArrow,
    gridLeft: Float,
    gridTop: Float,
    cellSize: Float,
    strokeWidth: Float,
    arrowheadLength: Float,
    offsetX: Float,
    offsetY: Float,
    isHinted: Boolean,
    hintAlpha: Float
) {
    val path = arrow.path
    if (path.size < 2) return

    val centers = path.map { cell ->
        Offset(
            x = gridLeft + cell.col * cellSize + cellSize / 2f + offsetX,
            y = gridTop + cell.row * cellSize + cellSize / 2f + offsetY
        )
    }

    val arrowPath = Path().apply {
        moveTo(centers[0].x, centers[0].y)
        for (i in 1 until centers.size) {
            lineTo(centers[i].x, centers[i].y)
        }
    }

    val arrowColor = if (isHinted) ArrowHint else ArrowNavy
    val shadowColor = Color.Black.copy(alpha = 0.10f)

    // Drop Shadow
    val shadowPath = Path().apply {
        moveTo(centers[0].x + 2f, centers[0].y + 4f)
        for (i in 1 until centers.size) {
            lineTo(centers[i].x + 2f, centers[i].y + 4f)
        }
    }
    drawPath(
        path = shadowPath,
        color = shadowColor,
        style = Stroke(
            width = strokeWidth + 2f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )

    // Hint Glow
    if (isHinted) {
        drawPath(
            path = arrowPath,
            color = ArrowHintGlow.copy(alpha = hintAlpha * 0.65f),
            style = Stroke(
                width = strokeWidth + 14f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }

    // Main Arrow Body
    drawPath(
        path = arrowPath,
        color = arrowColor,
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )

    // Draw Arrowhead at Head Cell pointing in arrow.direction
    val headCenter = centers.last()
    val dir = arrow.direction
    drawArrowHead(
        center = headCenter,
        direction = dir,
        color = arrowColor,
        size = arrowheadLength,
        isHinted = isHinted,
        hintAlpha = hintAlpha
    )
}

private fun DrawScope.drawArrowHead(
    center: Offset,
    direction: Direction,
    color: Color,
    size: Float,
    isHinted: Boolean,
    hintAlpha: Float
) {
    val tipX: Float
    val tipY: Float
    val leftX: Float
    val leftY: Float
    val rightX: Float
    val rightY: Float

    val halfWidth = size * 0.55f

    when (direction) {
        Direction.UP -> {
            tipX = center.x
            tipY = center.y - size * 0.7f
            leftX = center.x - halfWidth
            leftY = center.y + size * 0.3f
            rightX = center.x + halfWidth
            rightY = center.y + size * 0.3f
        }
        Direction.DOWN -> {
            tipX = center.x
            tipY = center.y + size * 0.7f
            leftX = center.x - halfWidth
            leftY = center.y - size * 0.3f
            rightX = center.x + halfWidth
            rightY = center.y - size * 0.3f
        }
        Direction.LEFT -> {
            tipX = center.x - size * 0.7f
            tipY = center.y
            leftX = center.x + size * 0.3f
            leftY = center.y - halfWidth
            rightX = center.x + size * 0.3f
            rightY = center.y + halfWidth
        }
        Direction.RIGHT -> {
            tipX = center.x + size * 0.7f
            tipY = center.y
            leftX = center.x - size * 0.3f
            leftY = center.y - halfWidth
            rightX = center.x - size * 0.3f
            rightY = center.y + halfWidth
        }
    }

    val headPath = Path().apply {
        moveTo(tipX, tipY)
        lineTo(leftX, leftY)
        lineTo(rightX, rightY)
        close()
    }

    if (isHinted) {
        drawPath(
            path = headPath,
            color = ArrowHintGlow.copy(alpha = hintAlpha * 0.8f),
            style = Fill
        )
    }

    drawPath(
        path = headPath,
        color = color,
        style = Fill
    )
}
