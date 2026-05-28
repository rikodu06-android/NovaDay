package com.novaday.app.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.novaday.app.presentation.theme.progressGradientColors

/**
 * Fond dégradé vertical animé.
 * Les couleurs transitionnent en douceur quand [progress] change.
 */
@Composable
fun AnimatedGradientBackground(
    progress: Float,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val targetColors = progressGradientColors(progress)

    val color1 by animateColorAsState(
        targetValue = targetColors[0],
        animationSpec = tween(durationMillis = 900),
        label = "bg_color1"
    )
    val color2 by animateColorAsState(
        targetValue = targetColors[1],
        animationSpec = tween(durationMillis = 900),
        label = "bg_color2"
    )
    val color3 by animateColorAsState(
        targetValue = targetColors[2],
        animationSpec = tween(durationMillis = 900),
        label = "bg_color3"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(color1, color2, color3))),
        content = content
    )
}