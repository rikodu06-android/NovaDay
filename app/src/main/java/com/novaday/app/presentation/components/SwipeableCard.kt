package com.novaday.app.presentation.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FractionalThreshold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.rememberSwipeableState
import androidx.compose.material.swipeable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaday.app.domain.model.Statut
import com.novaday.app.presentation.theme.NovaPurple
import kotlin.math.roundToInt

// ─── Couleurs statut ──────────────────────────────────────────────────────────

private val statutColors = mapOf(
    Statut.DEBUT     to Color(0xFF7C6AF7),
    Statut.EN_COURS  to Color(0xFF4EAAF0),
    Statut.COINCE    to Color(0xFFF0A84E),
    Statut.FIN       to Color(0xFF4EF0A0)
)

private val statutLabels = mapOf(
    Statut.DEBUT     to "Début",
    Statut.EN_COURS  to "En cours",
    Statut.COINCE    to "Coincé",
    Statut.FIN       to "Fin"
)

private val statutIcons = mapOf(
    Statut.DEBUT     to Icons.Outlined.RocketLaunch,
    Statut.EN_COURS  to Icons.Outlined.AutoMode,
    Statut.COINCE    to Icons.Outlined.Warning,
    Statut.FIN       to Icons.Outlined.CheckCircle
)

// ─── Ancres swipe ─────────────────────────────────────────────────────────────

private enum class SwipeAnchor { NONE, LEFT, RIGHT }

private val DELETE_COLOR  = Color(0xFFF04E4E)
private val REVEAL_WIDTH  = 80.dp

// ─── SwipeableCard ────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun SwipeableCard(
    currentStatut: Statut = Statut.DEBUT,
    onStatutChange: (Statut) -> Unit = {},
    onDelete: () -> Unit,
    onOpen:()-> Unit ={},
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val density  = LocalDensity.current
    val revealPx = with(density) { REVEAL_WIDTH.toPx() }

    val swipeState = rememberSwipeableState(initialValue = SwipeAnchor.NONE)
    var showStatutSelector by remember { mutableStateOf(false) }

    val anchors = mapOf(
        -revealPx to SwipeAnchor.LEFT,
        0f        to SwipeAnchor.NONE,
        revealPx  to SwipeAnchor.RIGHT
    )

    val offset = swipeState.offset.value

    // Swipe droit → affiche le sélecteur de statut
    LaunchedEffect(swipeState.currentValue) {
        when (swipeState.currentValue) {
            SwipeAnchor.RIGHT -> {
                showStatutSelector = true
                swipeState.animateTo(SwipeAnchor.NONE)
            }
            SwipeAnchor.LEFT -> {
                onOpen()
                swipeState.animateTo(SwipeAnchor.NONE)
            }
            SwipeAnchor.NONE  -> { }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {

        Box(modifier = Modifier.fillMaxWidth()) {

            // ── Fond gauche — Statut (swipe droit) ────────────────────────
            if (offset > 0f) {
                val progress = (offset / revealPx).coerceIn(0f, 1f)
                val color    = statutColors[currentStatut] ?: NovaPurple
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp))
                        .background(color.copy(alpha = 0.15f + progress * 0.1f)),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column(
                        modifier            = Modifier.padding(start = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector        = Icons.Outlined.Edit,
                            contentDescription = "Statut",
                            tint               = color,
                            modifier           = Modifier.size((18 + progress * 6).dp)
                        )
                        Text(
                            "Statut",
                            color      = color,
                            fontSize   = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // ── Fond droit — Supprimer (swipe gauche) ─────────────────────
            if (offset < 0f) {
                val progress = (-offset / revealPx).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp))
                        .background(DELETE_COLOR.copy(alpha = 0.12f + progress * 0.1f)),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Column(
                        modifier            = Modifier.padding(end = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector        = Icons.Outlined.Delete,
                            contentDescription = "Supprimer",
                            tint               = DELETE_COLOR,
                            modifier           = Modifier.size((18 + progress * 6).dp)
                        )
                        Text(
                            "Supprimer",
                            color      = DELETE_COLOR,
                            fontSize   = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // ── Card principale ────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .offset { IntOffset(offset.roundToInt(), 0) }
                    .swipeable(
                        state       = swipeState,
                        anchors     = anchors,
                        thresholds  = { _, _ -> FractionalThreshold(0.35f) },
                        orientation = Orientation.Horizontal
                    )
            ) {
                content()
            }
        }

        // ── Sélecteur statut inline ────────────────────────────────────────
        AnimatedVisibility(
            visible = showStatutSelector,
            enter   = fadeIn() + expandVertically(),
            exit    = fadeOut() + shrinkVertically()
        ) {
            StatutSelectorInline(
                current  = currentStatut,
                onSelect = { statut ->
                    onStatutChange(statut)
                    showStatutSelector = false
                },
                onDismiss = { showStatutSelector = false }
            )
        }
    }
}

// ─── Sélecteur statut inline ──────────────────────────────────────────────────

@Composable
private fun StatutSelectorInline(
    current  : Statut,
    onSelect : (Statut) -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E1E35)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                "Changer le statut",
                color      = Color.White.copy(alpha = 0.5f),
                fontSize   = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp,
                modifier   = Modifier.padding(bottom = 10.dp)
            )
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Statut.entries.forEach { statut ->
                    val isSelected = statut == current
                    val color      = statutColors[statut] ?: Color.Gray
                    val label      = statutLabels[statut] ?: ""
                    val icon       = statutIcons[statut] ?: Icons.Outlined.Circle

                    Surface(
                        onClick   = { onSelect(statut) },
                        modifier  = Modifier.weight(1f),
                        shape     = RoundedCornerShape(12.dp),
                        color     = if (isSelected) color.copy(alpha = 0.25f)
                        else Color.White.copy(alpha = 0.06f),
                        border    = if (isSelected)
                            androidx.compose.foundation.BorderStroke(
                                1.dp, color.copy(alpha = 0.7f)
                            )
                        else null
                    ) {
                        Column(
                            modifier            = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector        = icon,
                                contentDescription = label,
                                tint               = if (isSelected) color
                                else Color.White.copy(alpha = 0.4f),
                                modifier           = Modifier.size(18.dp)
                            )
                            Text(
                                text       = label,
                                color      = if (isSelected) color
                                else Color.White.copy(alpha = 0.4f),
                                fontSize   = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold
                                else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // Bouton annuler
            TextButton(
                onClick  = onDismiss,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 4.dp)
            ) {
                Text(
                    "Annuler",
                    color    = Color.White.copy(alpha = 0.4f),
                    fontSize = 12.sp
                )
            }
        }
    }
}