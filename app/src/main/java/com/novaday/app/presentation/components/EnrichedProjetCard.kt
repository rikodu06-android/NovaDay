package com.novaday.app.presentation.components

import com.novaday.app.presentation.theme.parseColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.novaday.app.domain.model.Projet
import com.novaday.app.domain.model.Urgence
import com.novaday.app.presentation.theme.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

// ── Badges ────────────────────────────────────────────────────────────────────

@Composable
fun UrgenceBadge(urgence: Urgence) {
    val (label, color) = when (urgence) {
        Urgence.FAIBLE    -> "Faible"    to Color(0xFF43E97B)
        Urgence.IMPORTANT -> "Important" to Color(0xFFFFB347)
        Urgence.CRITIQUE  -> "Critique"  to Color(0xFFFF4757)
    }
    Surface(
        color = color.copy(alpha = 0.25f),
        shape = CircleShape
    ) {
        Row(
            modifier          = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                label,
                style      = MaterialTheme.typography.labelSmall,
                color      = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CategorieBadge(emoji: String, nom: String, colorHex: String) {
    val color = parseColor(colorHex)
    Surface(
        color = color.copy(alpha = 0.20f),
        shape = CircleShape
    ) {
        Text(
            text     = "$emoji $nom",
            style    = MaterialTheme.typography.labelSmall,
            color    = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StatutBadge(statut: com.novaday.app.domain.model.Statut) {
    Surface(
        color = statut.color.copy(alpha = 0.20f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text     = "${statut.emoji} ${statut.label}",
            style    = MaterialTheme.typography.labelSmall,
            color    = statut.color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

// ── EnrichedProjetCard ────────────────────────────────────────────────────────

@Composable
fun EnrichedProjetCard(
    projet: Projet,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onCloture: () -> Unit,
    onDeleteMedia: (Long) -> Unit,
    onEdit: () -> Unit,
    onCreateObjectif: () -> Unit,
    onChangeStatut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradientColors = projectCardGradients[projet.couleurIndex % projectCardGradients.size]
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(gradientColors))
            .clickable(onClick = onClick)
    ) {
        // ── Photo de couverture ───────────────────────────────────────────────
        projet.photoCouverturePath?.let { path ->
            if (File(path).exists()) {
                AsyncImage(
                    model              = File(path),
                    contentDescription = "Couverture",
                    contentScale       = ContentScale.Crop,
                    modifier           = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                            )
                        )
                )
            }
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Color.Black.copy(alpha = 0.15f))
        )

        Column(modifier = Modifier.padding(18.dp)) {

            // ── Ligne 1 : Badges ──────────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    UrgenceBadge(urgence = projet.urgence)
                    projet.categorie?.let { cat ->
                        CategorieBadge(
                            emoji    = cat.emoji,
                            nom      = cat.nom,
                            colorHex = cat.couleurHex
                        )
                    }
                }
                StatutBadge(statut = projet.statut)
            }

            Spacer(Modifier.height(10.dp))

            // ── Ligne 2 : Titre + Jauge ───────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                verticalAlignment     = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = projet.titre,
                        style      = MaterialTheme.typography.titleLarge,
                        color      = Color.White,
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

                MiniCircularGauge(
                    progress = projet.progression,
                    label    = "${(projet.progression * 100).toInt()}%"
                )
            }

            // ── Carousel photos ───────────────────────────────────────────────
            if (projet.medias.any { it.type.name == "PHOTO" }) {
                Spacer(Modifier.height(10.dp))
                PhotoCarousel(
                    medias   = projet.medias,
                    onDelete = onDeleteMedia,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(10.dp))

            // ── Ligne 3 : Stats + Menu ────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatChip(Icons.Default.TrackChanges, "${projet.objectifs.size} obj.")
                    StatChip(Icons.Default.CheckCircle, "${projet.tachesCompleted}/${projet.tachesTotal}")
                    if (projet.medias.isNotEmpty()) {
                        StatChip(Icons.Default.Photo, "${projet.medias.size}")
                    }
                }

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
                            text        = { Text("Créer un Objectif") },
                            onClick     = { onCreateObjectif(); showMenu = false },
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

            Spacer(Modifier.height(8.dp))

            // ── Dates ─────────────────────────────────────────────────────────────
            Spacer(Modifier.height(8.dp))
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                // Date de création — plus visible
                Surface(
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier          = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.DateRange,
                            null,
                            tint     = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text       = SimpleDateFormat("dd MMM yyyy", Locale.FRENCH)
                                .format(Date(projet.createdAt)),
                            style      = MaterialTheme.typography.labelMedium,
                            color      = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Date d'échéance — mise en évidence si présente
                projet.dateEcheance?.let { ts ->
                    val label  = SimpleDateFormat("dd MMM yyyy", Locale.FRENCH).format(Date(ts))
                    val isLate = ts < System.currentTimeMillis()
                    Surface(
                        color = if (isLate) Color(0xFFFF4757).copy(alpha = 0.25f)
                        else NovaPurple.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier          = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CalendarToday,
                                null,
                                tint     = if (isLate) Color(0xFFFF4757) else Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text       = if (isLate) "⚠ $label" else "📅 $label",
                                style      = MaterialTheme.typography.labelMedium,
                                color      = if (isLate) Color(0xFFFF4757) else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            // ── Checklist — bloc unifié ───────────────────────────────────────────
            if (projet.listeChoix.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.2f))
                        .border(
                            1.dp,
                            NovaPurple.copy(alpha = 0.3f),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // En-tête du bloc
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircleOutline,
                            null,
                            tint     = NovaPurple.copy(alpha = 0.8f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text  = "${projet.listeChoix.count { it.coche }}/${projet.listeChoix.size} complétés",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    Spacer(Modifier.height(2.dp))

                    // Items
                    projet.listeChoix.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (item.coche) Color.White.copy(alpha = 0.04f)
                                    else Color.Transparent
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (item.coche) Icons.Default.CheckBox
                                else Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint     = if (item.coche) NovaPurple else Color.White.copy(alpha = 0.5f),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text  = item.libelle,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (item.coche) Color.White.copy(alpha = 0.4f)
                                else Color.White,
                                textDecoration = if (item.coche)
                                    androidx.compose.ui.text.style.TextDecoration.LineThrough
                                else null
                            )
                        }
                    }

                    // Mini barre de progression checklist
                    val checkProgress = if (projet.listeChoix.isEmpty()) 0f
                    else projet.listeChoix.count { it.coche }.toFloat() / projet.listeChoix.size
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress   = { checkProgress },
                        modifier   = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .height(3.dp),
                        color      = NovaPurple,
                        trackColor = Color.White.copy(alpha = 0.1f)
                    )
                }
            }

            // ── Barre de progression ──────────────────────────────────────────
            LinearProgressIndicator(
                progress   = { projet.progression },
                modifier   = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .height(5.dp),
                color      = Color.White,
                trackColor = NovaWhiteAlpha30
            )
        }
    }
}