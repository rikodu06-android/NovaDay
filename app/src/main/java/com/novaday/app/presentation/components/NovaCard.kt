package com.novaday.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaday.app.domain.model.Objectif
import com.novaday.app.domain.model.Projet
import com.novaday.app.presentation.theme.NovaWhiteAlpha30
import com.novaday.app.presentation.theme.NovaWhiteAlpha60
import com.novaday.app.presentation.theme.projectCardGradients
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ── Carte Projet ─────────────────────────────────────────────────────────────

@Composable
fun ProjetCard(
    projet: Projet,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradientColors = projectCardGradients[projet.couleurIndex % projectCardGradients.size]
    var showDeleteDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(gradientColors))
            .clickable(onClick = onClick)
    ) {
        // Voile sombre pour lisibilité
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Color.Black.copy(alpha = 0.18f))
        )

        Column(modifier = Modifier.padding(20.dp)) {
            // ── Ligne titre + jauge circulaire ────────────────────────────
            Row(
                modifier            = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment   = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text      = projet.titre,
                        style     = MaterialTheme.typography.titleLarge,
                        color     = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    if (projet.description.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text     = projet.description,
                            style    = MaterialTheme.typography.bodySmall,
                            color    = Color.White.copy(alpha = 0.75f),
                            maxLines = 2
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                // Mini jauge circulaire
                MiniCircularGauge(
                    progress = projet.progression,
                    label    = "${(projet.progression * 100).toInt()}%"
                )
            }

            Spacer(Modifier.height(16.dp))

            // ── Stats ─────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatChip(
                    icon  = Icons.Default.TrackChanges,
                    value = "${projet.objectifs.size} objectif${if (projet.objectifs.size > 1) "s" else ""}"
                )
                StatChip(
                    icon  = Icons.Default.CheckCircle,
                    value = "${projet.tachesCompleted}/${projet.tachesTotal} tâches"
                )
            }

            Spacer(Modifier.height(14.dp))

            // ── Barre de progression linéaire ─────────────────────────────
            LinearProgressIndicator(
                progress      = { projet.progression },
                modifier      = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .height(5.dp),
                color         = Color.White,
                trackColor    = NovaWhiteAlpha30
            )

            Spacer(Modifier.height(8.dp))

            // ── Actions ───────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick  = { showDeleteDialog = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Supprimer",
                        tint   = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    // ── Dialog de confirmation de suppression ─────────────────────────────
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Supprimer le projet ?") },
            text  = { Text("Cette action supprimera « ${projet.titre} » et tous ses objectifs et tâches.") },
            confirmButton = {
                TextButton(onClick = { onDelete(); showDeleteDialog = false }) {
                    Text("Supprimer", color = Color(0xFFE53935))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Annuler") }
            }
        )
    }
}

// ── Carte Objectif ────────────────────────────────────────────────────────────

@Composable
fun ObjectifCard(
    objectif: Objectif,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onCreateTache: () -> Unit,
    onChangeStatut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ── Mini jauge ────────────────────────────────────────────────
            MiniCircularGauge(
                progress = objectif.progression,
                label    = "${(objectif.progression * 100).toInt()}%",
                size     = 52
            )

            Spacer(Modifier.width(14.dp))

            // ── Infos ─────────────────────────────────────────────────────
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = objectif.titre,
                    style      = MaterialTheme.typography.titleMedium,
                    color      = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                if (objectif.description.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text     = objectif.description,
                        style    = MaterialTheme.typography.bodySmall,
                        color    = NovaWhiteAlpha60,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text  = "${objectif.tachesCompleted}/${objectif.tachesTotal} tâches",
                    style = MaterialTheme.typography.labelSmall,
                    color = NovaWhiteAlpha60
                )
                Spacer(Modifier.height(2.dp))
                // Date de création
                val dateCreation = SimpleDateFormat(
                    "dd MMM yyyy", Locale.FRENCH
                ).format(Date(objectif.createdAt))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DateRange,
                        null,
                        tint     = Color.White.copy(alpha = 0.35f),
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text     = dateCreation,
                        style    = MaterialTheme.typography.labelSmall,
                        color    = Color.White.copy(alpha = 0.35f),
                        fontSize = 10.sp
                    )
                }
                // Date d'échéance si présente
                objectif.dateEcheance?.let { ts ->
                    val label  = SimpleDateFormat("dd MMM yyyy", Locale.FRENCH).format(Date(ts))
                    val isLate = ts < System.currentTimeMillis()
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CalendarToday,
                            null,
                            tint     = if (isLate) Color(0xFFFF4757)
                            else Color.White.copy(0.5f),
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text       = if (isLate) "⚠ $label" else label,
                            style      = MaterialTheme.typography.labelSmall,
                            color      = if (isLate) Color(0xFFFF4757)
                            else Color.White.copy(0.5f),
                            fontSize   = 10.sp,
                            fontWeight = if (isLate) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // ── Menu ⋮ ────────────────────────────────────────────────────
            Box {
                IconButton(
                    onClick  = { showMenu = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.MoreVert,
                        null,
                        tint     = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                DropdownMenu(
                    expanded         = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text        = { Text("Modifier") },
                        onClick     = { onEdit(); showMenu = false },
                        leadingIcon = { Icon(Icons.Default.Edit, null) }
                    )
                    DropdownMenuItem(
                        text        = { Text("Créer une Tâche") },
                        onClick     = { onCreateTache(); showMenu = false },
                        leadingIcon = { Icon(Icons.Default.Add, null) }
                    )
                    DropdownMenuItem(
                        text        = { Text("Changer le statut") },
                        onClick     = { onChangeStatut(); showMenu = false },
                        leadingIcon = { Icon(Icons.Default.SwapHoriz, null) }
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text        = { Text("Supprimer", color = Color(0xFFE53935)) },
                        onClick     = { onDelete(); showMenu = false },
                        leadingIcon = {
                            Icon(Icons.Default.Delete, null, tint = Color(0xFFE53935))
                        }
                    )
                }
            }
        }
    }
}

// ── Composants utilitaires ────────────────────────────────────────────────────

@Composable
fun MiniCircularGauge(
    progress: Float,
    label: String,
    size: Int = 56
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier         = Modifier.size(size.dp)
    ) {
        CircularProgressIndicator(
            progress      = { progress.coerceIn(0f, 1f) },
            modifier      = Modifier.fillMaxSize(),
            color         = Color.White,
            trackColor    = NovaWhiteAlpha30,
            strokeWidth   = (size / 12f).dp
        )
        Text(
            text      = label,
            style     = MaterialTheme.typography.labelSmall,
            color     = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StatChip(
    icon: ImageVector,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier          = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint   = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text  = value,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}