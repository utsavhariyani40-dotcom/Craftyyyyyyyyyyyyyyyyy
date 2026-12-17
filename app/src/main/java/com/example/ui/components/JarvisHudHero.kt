package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.ui.theme.HudCyan
import com.example.ui.theme.HudCyanSoft
import com.example.ui.theme.HudDeepSpace
import com.example.ui.theme.HudGridLine
import com.example.ui.theme.HudNavyDark
import com.example.ui.theme.IronEyeRed
import com.example.ui.theme.IronEyeRedGlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

fun Modifier.hudGridBackground(): Modifier = this.drawBehind {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                HudNavyDark,
                HudDeepSpace
            ),
            center = Offset(size.width * 0.5f, size.height * 0.28f),
            radius = maxOf(size.width, size.height) * 0.85f
        )
    )

    val step = 48f
    val gridColor = HudGridLine.copy(alpha = 0.28f)
    var x = 0f
    while (x < size.width) {
        drawLine(
            color = gridColor,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1f
        )
        x += step
    }
    var y = 0f
    while (y < size.height) {
        drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1f
        )
        y += step
    }
}

@Composable
fun JarvisHudHero(
    isProcessing: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "jarvis_hud_animations")

    // Outer big circle rotates RIGHT (clockwise: 0f -> 360f)
    val outerClockwiseAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isProcessing) 9000 else 18000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_clockwise_rotation"
    )

    // Inner circle rotates LEFT (counter-clockwise: 0f -> -360f)
    val innerCounterClockwiseAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isProcessing) 6000 else 12000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_counter_clockwise_rotation"
    )

    // Iron Man eyes fade in and fade out smoothly in RED color
    val eyeRedAlpha by infiniteTransition.animateFloat(
        initialValue = 0.04f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isProcessing) 650 else 1500,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "iron_man_eye_red_pulse"
    )

    Box(
        modifier = modifier.semantics {
            contentDescription = "Hariyani Utsav Iron Man holographic HUD emblem"
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = min(size.width, size.height)
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = minDim * 0.46f

            // Subtle cyan ambient core glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        HudCyan.copy(alpha = 0.16f),
                        HudCyan.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxRadius * 1.15f
                ),
                center = center,
                radius = maxRadius * 1.15f
            )

            // OUTER LARGE CIRCLE -> rotates RIGHT (clockwise)
            rotate(degrees = outerClockwiseAngle, pivot = center) {
                drawOuterClockwiseHudRing(center = center, outerRadius = maxRadius)
            }

            // INNER CIRCLE -> rotates LEFT (counter-clockwise)
            rotate(degrees = innerCounterClockwiseAngle, pivot = center) {
                drawInnerCounterClockwiseHudRing(center = center, innerRadius = maxRadius * 0.72f)
            }

            // CENTER IRON MAN HELMET WIREFRAME + FADING RED EYES
            drawIronManHelmet(
                center = center,
                scaleRadius = maxRadius * 0.48f,
                eyeAlpha = eyeRedAlpha
            )
        }
    }
}

private fun DrawScope.drawOuterClockwiseHudRing(
    center: Offset,
    outerRadius: Float
) {
    val beadRadius = outerRadius * 0.017f
    val beadRingRadius = outerRadius
    val beadCount = 64

    // Dotted outer perimeter ring
    for (i in 0 until beadCount) {
        val angleRad = (i.toDouble() / beadCount) * 2.0 * PI
        val bx = center.x + (beadRingRadius * cos(angleRad)).toFloat()
        val by = center.y + (beadRingRadius * sin(angleRad)).toFloat()
        val alpha = if (i % 4 == 0) 0.92f else 0.55f
        drawCircle(
            color = HudCyan.copy(alpha = alpha),
            radius = if (i % 4 == 0) beadRadius * 1.25f else beadRadius,
            center = Offset(bx, by)
        )
    }

    // Main outer continuous track
    val trackRadius = outerRadius * 0.92f
    drawCircle(
        color = HudCyan.copy(alpha = 0.7f),
        radius = trackRadius,
        center = center,
        style = Stroke(width = outerRadius * 0.016f)
    )

    // Radial ticks around outer track
    val tickCount = 36
    for (i in 0 until tickCount) {
        val angleRad = (i.toDouble() / tickCount) * 2.0 * PI
        val isMajor = i % 3 == 0
        val innerTick = trackRadius - (if (isMajor) outerRadius * 0.085f else outerRadius * 0.045f)
        val outerTick = trackRadius
        drawLine(
            color = HudCyan.copy(alpha = if (isMajor) 0.95f else 0.55f),
            start = Offset(
                center.x + (innerTick * cos(angleRad)).toFloat(),
                center.y + (innerTick * sin(angleRad)).toFloat()
            ),
            end = Offset(
                center.x + (outerTick * cos(angleRad)).toFloat(),
                center.y + (outerTick * sin(angleRad)).toFloat()
            ),
            strokeWidth = if (isMajor) outerRadius * 0.022f else outerRadius * 0.011f,
            cap = StrokeCap.Round
        )
    }

    // Outer segmented sweep arcs
    val outerSweepRadius = outerRadius * 0.84f
    val arcBox = Size(outerSweepRadius * 2f, outerSweepRadius * 2f)
    val arcTopLeft = Offset(center.x - outerSweepRadius, center.y - outerSweepRadius)
    listOf(10f to 65f, 110f to 55f, 195f to 70f, 290f to 50f).forEach { (start, sweep) ->
        drawArc(
            color = HudCyanSoft.copy(alpha = 0.8f),
            startAngle = start,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcBox,
            style = Stroke(width = outerRadius * 0.024f, cap = StrokeCap.Butt)
        )
    }
}

private fun DrawScope.drawInnerCounterClockwiseHudRing(
    center: Offset,
    innerRadius: Float
) {
    val arcBox = Size(innerRadius * 2f, innerRadius * 2f)
    val arcTopLeft = Offset(center.x - innerRadius, center.y - innerRadius)

    // Bold glowing left-side crescent arc + secondary arcs (matching reference HUD)
    drawArc(
        color = HudCyan.copy(alpha = 0.92f),
        startAngle = 115f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = arcTopLeft,
        size = arcBox,
        style = Stroke(width = innerRadius * 0.055f, cap = StrokeCap.Round)
    )

    drawArc(
        color = HudCyanSoft.copy(alpha = 0.72f),
        startAngle = 285f,
        sweepAngle = 65f,
        useCenter = false,
        topLeft = arcTopLeft,
        size = arcBox,
        style = Stroke(width = innerRadius * 0.04f, cap = StrokeCap.Round)
    )

    drawArc(
        color = HudCyan.copy(alpha = 0.65f),
        startAngle = 15f,
        sweepAngle = 72f,
        useCenter = false,
        topLeft = arcTopLeft,
        size = arcBox,
        style = Stroke(width = innerRadius * 0.04f, cap = StrokeCap.Round)
    )

    // Innermost fine segmented ring
    val coreRingRadius = innerRadius * 0.84f
    val coreBox = Size(coreRingRadius * 2f, coreRingRadius * 2f)
    val coreTopLeft = Offset(center.x - coreRingRadius, center.y - coreRingRadius)
    for (segment in 0 until 6) {
        drawArc(
            color = HudCyan.copy(alpha = 0.55f),
            startAngle = segment * 60f + 8f,
            sweepAngle = 38f,
            useCenter = false,
            topLeft = coreTopLeft,
            size = coreBox,
            style = Stroke(width = innerRadius * 0.02f, cap = StrokeCap.Round)
        )
    }

    // Inner alignment ticks
    for (i in 0 until 12) {
        val angleRad = (i.toDouble() / 12.0) * 2.0 * PI
        val rStart = coreRingRadius * 0.92f
        val rEnd = coreRingRadius * 1.05f
        drawLine(
            color = HudCyanSoft.copy(alpha = 0.6f),
            start = Offset(
                center.x + (rStart * cos(angleRad)).toFloat(),
                center.y + (rStart * sin(angleRad)).toFloat()
            ),
            end = Offset(
                center.x + (rEnd * cos(angleRad)).toFloat(),
                center.y + (rEnd * sin(angleRad)).toFloat()
            ),
            strokeWidth = innerRadius * 0.016f
        )
    }
}

private fun DrawScope.drawIronManHelmet(
    center: Offset,
    scaleRadius: Float,
    eyeAlpha: Float
) {
    fun pt(nx: Float, ny: Float): Offset = Offset(
        x = center.x + nx * scaleRadius,
        y = center.y + ny * scaleRadius
    )

    val outerStroke = Stroke(
        width = scaleRadius * 0.032f,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )
    val midStroke = Stroke(
        width = scaleRadius * 0.022f,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )
    val fineStroke = Stroke(
        width = scaleRadius * 0.015f,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )

    // 1. Rounded Helmet Cranium + Sculpted Jaw Silhouette
    val helmetPath = Path().apply {
        val top = pt(0f, -0.88f)
        moveTo(top.x, top.y)
        // Right dome -> temple -> ear -> jaw -> chin
        cubicTo(
            pt(0.28f, -0.88f).x, pt(0.28f, -0.88f).y,
            pt(0.49f, -0.74f).x, pt(0.49f, -0.74f).y,
            pt(0.55f, -0.45f).x, pt(0.55f, -0.45f).y
        )
        cubicTo(
            pt(0.59f, -0.26f).x, pt(0.59f, -0.26f).y,
            pt(0.59f, -0.02f).x, pt(0.59f, -0.02f).y,
            pt(0.56f, 0.22f).x, pt(0.56f, 0.22f).y
        )
        lineTo(pt(0.49f, 0.44f).x, pt(0.49f, 0.44f).y)
        cubicTo(
            pt(0.43f, 0.60f).x, pt(0.43f, 0.60f).y,
            pt(0.30f, 0.76f).x, pt(0.30f, 0.76f).y,
            pt(0.18f, 0.84f).x, pt(0.18f, 0.84f).y
        )
        lineTo(pt(-0.18f, 0.84f).x, pt(-0.18f, 0.84f).y)
        cubicTo(
            pt(-0.30f, 0.76f).x, pt(-0.30f, 0.76f).y,
            pt(-0.43f, 0.60f).x, pt(-0.43f, 0.60f).y,
            pt(-0.49f, 0.44f).x, pt(-0.49f, 0.44f).y
        )
        lineTo(pt(-0.56f, 0.22f).x, pt(-0.56f, 0.22f).y)
        cubicTo(
            pt(-0.59f, -0.02f).x, pt(-0.59f, -0.02f).y,
            pt(-0.59f, -0.26f).x, pt(-0.59f, -0.26f).y,
            pt(-0.55f, -0.45f).x, pt(-0.55f, -0.45f).y
        )
        cubicTo(
            pt(-0.49f, -0.74f).x, pt(-0.49f, -0.74f).y,
            pt(-0.28f, -0.88f).x, pt(-0.28f, -0.88f).y,
            top.x, top.y
        )
        close()
    }

    drawPath(path = helmetPath, color = HudCyan.copy(alpha = 0.08f))
    drawPath(path = helmetPath, color = HudCyanSoft.copy(alpha = 0.94f), style = outerStroke)

    // 2. Side Ear Armor Pods
    val leftEar = Path().apply {
        moveTo(pt(-0.58f, -0.14f).x, pt(-0.58f, -0.14f).y)
        lineTo(pt(-0.66f, -0.05f).x, pt(-0.66f, -0.05f).y)
        lineTo(pt(-0.65f, 0.27f).x, pt(-0.65f, 0.27f).y)
        lineTo(pt(-0.52f, 0.39f).x, pt(-0.52f, 0.39f).y)
    }
    val rightEar = Path().apply {
        moveTo(pt(0.58f, -0.14f).x, pt(0.58f, -0.14f).y)
        lineTo(pt(0.66f, -0.05f).x, pt(0.66f, -0.05f).y)
        lineTo(pt(0.65f, 0.27f).x, pt(0.65f, 0.27f).y)
        lineTo(pt(0.52f, 0.39f).x, pt(0.52f, 0.39f).y)
    }
    drawPath(path = leftEar, color = HudCyan.copy(alpha = 0.85f), style = midStroke)
    drawPath(path = rightEar, color = HudCyan.copy(alpha = 0.85f), style = midStroke)

    // 3. Sculpted Inner Faceplate Mask (forehead crest -> temple -> cheek -> jaw)
    val faceplatePath = Path().apply {
        moveTo(pt(-0.22f, -0.82f).x, pt(-0.22f, -0.82f).y)
        lineTo(pt(-0.17f, -0.45f).x, pt(-0.17f, -0.45f).y)
        lineTo(pt(-0.24f, -0.30f).x, pt(-0.24f, -0.30f).y)
        lineTo(pt(-0.49f, -0.20f).x, pt(-0.49f, -0.20f).y)
        lineTo(pt(-0.48f, 0.12f).x, pt(-0.48f, 0.12f).y)
        lineTo(pt(-0.32f, 0.45f).x, pt(-0.32f, 0.45f).y)
        lineTo(pt(-0.21f, 0.56f).x, pt(-0.21f, 0.56f).y)
        lineTo(pt(-0.17f, 0.72f).x, pt(-0.17f, 0.72f).y)
        lineTo(pt(0.17f, 0.72f).x, pt(0.17f, 0.72f).y)
        lineTo(pt(0.21f, 0.56f).x, pt(0.21f, 0.56f).y)
        lineTo(pt(0.32f, 0.45f).x, pt(0.32f, 0.45f).y)
        lineTo(pt(0.48f, 0.12f).x, pt(0.48f, 0.12f).y)
        lineTo(pt(0.49f, -0.20f).x, pt(0.49f, -0.20f).y)
        lineTo(pt(0.24f, -0.30f).x, pt(0.24f, -0.30f).y)
        lineTo(pt(0.17f, -0.45f).x, pt(0.17f, -0.45f).y)
        lineTo(pt(0.22f, -0.82f).x, pt(0.22f, -0.82f).y)
    }
    drawPath(path = faceplatePath, color = HudCyan.copy(alpha = 0.06f))
    drawPath(path = faceplatePath, color = HudCyanSoft.copy(alpha = 0.88f), style = midStroke)

    // 4. Internal Armor Panel Lines (forehead vent, brow ridge, cheeks, mouth slit, neck/shoulders)
    val detailLines = Path().apply {
        // Forehead central notch & crown ridge
        moveTo(pt(-0.17f, -0.45f).x, pt(-0.17f, -0.45f).y)
        lineTo(pt(0.17f, -0.45f).x, pt(0.17f, -0.45f).y)
        moveTo(pt(-0.08f, -0.78f).x, pt(-0.08f, -0.78f).y)
        lineTo(pt(-0.08f, -0.58f).x, pt(-0.08f, -0.58f).y)
        lineTo(pt(0.08f, -0.58f).x, pt(0.08f, -0.58f).y)
        lineTo(pt(0.08f, -0.78f).x, pt(0.08f, -0.78f).y)

        // Sculpted brow ridge & nose bridge
        moveTo(pt(-0.49f, -0.10f).x, pt(-0.49f, -0.10f).y)
        lineTo(pt(-0.14f, -0.01f).x, pt(-0.14f, -0.01f).y)
        lineTo(pt(-0.07f, 0.04f).x, pt(-0.07f, 0.04f).y)
        lineTo(pt(0.07f, 0.04f).x, pt(0.07f, 0.04f).y)
        lineTo(pt(0.14f, -0.01f).x, pt(0.14f, -0.01f).y)
        lineTo(pt(0.49f, -0.10f).x, pt(0.49f, -0.10f).y)

        // Cheekbone bevels & nose-to-mouth lines
        moveTo(pt(-0.48f, 0.12f).x, pt(-0.48f, 0.12f).y)
        lineTo(pt(-0.18f, 0.24f).x, pt(-0.18f, 0.24f).y)
        lineTo(pt(-0.13f, 0.48f).x, pt(-0.13f, 0.48f).y)
        moveTo(pt(0.48f, 0.12f).x, pt(0.48f, 0.12f).y)
        lineTo(pt(0.18f, 0.24f).x, pt(0.18f, 0.24f).y)
        lineTo(pt(0.13f, 0.48f).x, pt(0.13f, 0.48f).y)

        // Mouth slit & chin plate vents
        moveTo(pt(-0.21f, 0.56f).x, pt(-0.21f, 0.56f).y)
        lineTo(pt(0.21f, 0.56f).x, pt(0.21f, 0.56f).y)
        moveTo(pt(-0.15f, 0.63f).x, pt(-0.15f, 0.63f).y)
        lineTo(pt(0.15f, 0.63f).x, pt(0.15f, 0.63f).y)
        moveTo(pt(-0.11f, 0.77f).x, pt(-0.11f, 0.77f).y)
        lineTo(pt(0.11f, 0.77f).x, pt(0.11f, 0.77f).y)

        // Neck & Collar Wireframe extending cleanly beneath jaw
        moveTo(pt(-0.36f, 0.68f).x, pt(-0.36f, 0.68f).y)
        lineTo(pt(-0.46f, 0.84f).x, pt(-0.46f, 0.84f).y)
        lineTo(pt(-0.82f, 0.96f).x, pt(-0.82f, 0.96f).y)
        moveTo(pt(0.36f, 0.68f).x, pt(0.36f, 0.68f).y)
        lineTo(pt(0.46f, 0.84f).x, pt(0.46f, 0.84f).y)
        lineTo(pt(0.82f, 0.96f).x, pt(0.82f, 0.96f).y)

        moveTo(pt(-0.28f, 0.80f).x, pt(-0.28f, 0.80f).y)
        lineTo(pt(-0.16f, 0.95f).x, pt(-0.16f, 0.95f).y)
        lineTo(pt(0.16f, 0.95f).x, pt(0.16f, 0.95f).y)
        lineTo(pt(0.28f, 0.80f).x, pt(0.28f, 0.80f).y)
    }
    drawPath(path = detailLines, color = HudCyan.copy(alpha = 0.68f), style = fineStroke)

    // 5. Sleek Angled Iron Man Eyes - Red Fade-In / Fade-Out Glow
    val leftEye = Path().apply {
        moveTo(pt(-0.43f, -0.02f).x, pt(-0.43f, -0.02f).y)
        lineTo(pt(-0.12f, 0.05f).x, pt(-0.12f, 0.05f).y)
        lineTo(pt(-0.15f, 0.14f).x, pt(-0.15f, 0.14f).y)
        lineTo(pt(-0.39f, 0.08f).x, pt(-0.39f, 0.08f).y)
        close()
    }
    val rightEye = Path().apply {
        moveTo(pt(0.43f, -0.02f).x, pt(0.43f, -0.02f).y)
        lineTo(pt(0.12f, 0.05f).x, pt(0.12f, 0.05f).y)
        lineTo(pt(0.15f, 0.14f).x, pt(0.15f, 0.14f).y)
        lineTo(pt(0.39f, 0.08f).x, pt(0.39f, 0.08f).y)
        close()
    }

    // Recessed eye socket shadow when faded out
    drawPath(path = leftEye, color = HudDeepSpace.copy(alpha = 0.9f))
    drawPath(path = rightEye, color = HudDeepSpace.copy(alpha = 0.9f))

    // Radial red glow bloom behind eyes
    val leftEyeCenter = pt(-0.27f, 0.06f)
    val rightEyeCenter = pt(0.27f, 0.06f)
    val bloomRadius = scaleRadius * 0.30f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                IronEyeRedGlow.copy(alpha = eyeAlpha * 0.7f),
                IronEyeRed.copy(alpha = eyeAlpha * 0.25f),
                Color.Transparent
            ),
            center = leftEyeCenter,
            radius = bloomRadius
        ),
        center = leftEyeCenter,
        radius = bloomRadius
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                IronEyeRedGlow.copy(alpha = eyeAlpha * 0.7f),
                IronEyeRed.copy(alpha = eyeAlpha * 0.25f),
                Color.Transparent
            ),
            center = rightEyeCenter,
            radius = bloomRadius
        ),
        center = rightEyeCenter,
        radius = bloomRadius
    )

    // Crimson glowing eye fill
    drawPath(path = leftEye, color = IronEyeRed.copy(alpha = eyeAlpha))
    drawPath(path = rightEye, color = IronEyeRed.copy(alpha = eyeAlpha))

    // Crisp luminous eye edge
    drawPath(
        path = leftEye,
        color = IronEyeRedGlow.copy(alpha = (0.35f + eyeAlpha * 0.65f).coerceAtMost(1f)),
        style = Stroke(width = scaleRadius * 0.014f)
    )
    drawPath(
        path = rightEye,
        color = IronEyeRedGlow.copy(alpha = (0.35f + eyeAlpha * 0.65f).coerceAtMost(1f)),
        style = Stroke(width = scaleRadius * 0.014f)
    )
}
