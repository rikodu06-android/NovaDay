package com.novaday.app.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.novaday.app.presentation.theme.NovaWhiteAlpha15
import com.novaday.app.presentation.theme.NovaWhiteAlpha30
import com.novaday.app.presentation.theme.progressAccentColor

/**
 * Jauge fractale en anneaux concentriques.
 *
 * - Anneau extérieur  : progression globale
 * - Anneaux intérieurs: progression par projet (jusqu'à 5)
 * - Halo central      : pulsation douce selon la progression globale
 *
 * @param globalProgress   Progression 0.0→1.0 (moyenne de tous projets)
 * @param subProgresses    Liste des progressions par projet
 * @param size             Diamètre total de la jauge
 */
@Composable
fun FractalGauge(
    globalProgress: Float,
    subProgresses: List<Float> = emptyList(),
    modifier: Modifier = Modifier,
    size: Dp = 260.dp
) {
    // ── Animation de la progression globale ─────────────────────────────────
    val animatedGlobal by animateFloatAsState(
        targetValue    = globalProgress.coerceIn(0f, 1f),
        animationSpec  = tween(1200, easing = FastOutSlowInEasing),
        label          = "global_progress"
    )

    // ── Animation des sous-progressions ─────────────────────────────────────
    val animatedSubs = subProgresses.take(5).map { sub ->
        animateFloatAsState(
            targetValue   = sub.coerceIn(0f, 1f),
            animationSpec = tween(1200, easing = FastOutSlowInEasing),
            label         = "sub_progress"
        ).value
    }

    // ── Pulsation du halo central ────────────────────────────────────────────
    val infiniteTransition = rememberInfiniteTransition(label = "halo_pulse")
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue   = 0.08f,
        targetValue    = 0.18f,
        animationSpec  = infiniteRepeatable(
            animation  = tween(1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_alpha"
    )

    val accentColor = progressAccentColor(globalProgress)

    Canvas(modifier = modifier) {
        val canvasSize = minOf(this.size.width, this.size.height)
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val center = Offset(cx, cy)

        val startAngle   = 135f
        val sweepMax     = 270f
        val mainRadius   = canvasSize / 2f - 16.dp.toPx()
        val ringStroke   = 14.dp.toPx()
        val ringGap      = 8.dp.toPx()

        // ── Anneaux intérieurs (projets) — du plus grand au plus petit ───────
        animatedSubs.forEachIndexed { index, subProgress ->
            val radius = mainRadius - (index + 1) * (ringStroke + ringGap)
            if (radius < ringStroke) return@forEachIndexed

            val alphaTrack = 0.15f - index * 0.02f
            val alphaFill  = 0.5f + index * 0.06f

            // Piste de fond
            drawArc(
                color      = Color.White.copy(alpha = alphaTrack.coerceAtLeast(0.06f)),
                startAngle = startAngle,
                sweepAngle = sweepMax,
                useCenter  = false,
                style      = Stroke(ringStroke * 0.55f, cap = StrokeCap.Round),
                topLeft    = Offset(cx - radius, cy - radius),
                size       = Size(radius * 2, radius * 2)
            )

            // Arc de progression
            if (subProgress > 0f) {
                drawArc(
                    color      = accentColor.copy(alpha = alphaFill.coerceAtMost(0.85f)),
                    startAngle = startAngle,
                    sweepAngle = sweepMax * subProgress,
                    useCenter  = false,
                    style      = Stroke(ringStroke * 0.55f, cap = StrokeCap.Round),
                    topLeft    = Offset(cx - radius, cy - radius),
                    size       = Size(radius * 2, radius * 2)
                )
            }
        }

        // ── Anneau principal (progression globale) ───────────────────────────

        // Piste de fond
        drawArc(
            color      = NovaWhiteAlpha15,
            startAngle = startAngle,
            sweepAngle = sweepMax,
            useCenter  = false,
            style      = Stroke(ringStroke, cap = StrokeCap.Round),
            topLeft    = Offset(cx - mainRadius, cy - mainRadius),
            size       = Size(mainRadius * 2, mainRadius * 2)
        )

        // Arc de progression
        if (animatedGlobal > 0f) {
            drawArc(
                color      = accentColor,
                startAngle = startAngle,
                sweepAngle = sweepMax * animatedGlobal,
                useCenter  = false,
                style      = Stroke(ringStroke, cap = StrokeCap.Round),
                topLeft    = Offset(cx - mainRadius, cy - mainRadius),
                size       = Size(mainRadius * 2, mainRadius * 2)
            )
        }

        // ── Halo central pulsant ─────────────────────────────────────────────
        val haloRadius = mainRadius * 0.28f * (0.5f + animatedGlobal * 0.5f)
        drawCircle(
            color  = accentColor.copy(alpha = haloAlpha),
            radius = haloRadius,
            center = center
        )

        // Point central fixe
        drawCircle(
            color  = accentColor.copy(alpha = 0.6f),
            radius = 6.dp.toPx(),
            center = center
        )
    }
}