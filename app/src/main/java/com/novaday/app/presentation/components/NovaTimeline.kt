package com.novaday.app.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.novaday.app.domain.model.Projet
import com.novaday.app.presentation.theme.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

/**
 * Timeline calendrier miniature horizontale.
 *
 * - Un carreau par jour du mois affiché
 * - Coloré si un projet a été créé ou a une échéance ce jour
 * - Jour courant mis en évidence
 * - Swipe gauche/droite pour changer de mois
 * - Clic sur un jour → callback [onDayClick]
 */
@Composable
fun NovaTimeline(
    projets: List<Projet>,
    onDayClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var monthOffset by remember { mutableIntStateOf(0) }
    var dragAccum   by remember { mutableFloatStateOf(0f) }
    var selectedDay by remember { mutableStateOf<Int?>(null) }

    val calendar = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }

    val year        = calendar.get(Calendar.YEAR)
    val month       = calendar.get(Calendar.MONTH)
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val today          = Calendar.getInstance()
    val isCurrentMonth = today.get(Calendar.MONTH) == month && today.get(Calendar.YEAR) == year
    val todayDay       = today.get(Calendar.DAY_OF_MONTH)

    val monthLabel = SimpleDateFormat("MMMM yyyy", Locale.FRENCH).format(calendar.time)
        .replaceFirstChar { it.uppercaseChar() }

    // Jours avec projets — indépendant de la sélection
    val activeDays = remember(projets, year, month) {
        buildSet<Int> {
            val cal = Calendar.getInstance()
            projets.forEach { projet ->
                cal.timeInMillis = projet.createdAt
                if (cal.get(Calendar.YEAR) == year && cal.get(Calendar.MONTH) == month)
                    add(cal.get(Calendar.DAY_OF_MONTH))
                projet.dateEcheance?.let { echeance ->
                    cal.timeInMillis = echeance
                    if (cal.get(Calendar.YEAR) == year && cal.get(Calendar.MONTH) == month)
                        add(cal.get(Calendar.DAY_OF_MONTH))
                }
            }
        }
    }

    val dayColors = remember(projets, year, month) {
        buildMap<Int, Color> {
            val cal = Calendar.getInstance()
            projets.forEach { projet ->
                fun addDay(ts: Long) {
                    cal.timeInMillis = ts
                    if (cal.get(Calendar.YEAR) == year && cal.get(Calendar.MONTH) == month) {
                        val day = cal.get(Calendar.DAY_OF_MONTH)
                        if (!containsKey(day)) put(day, projet.urgence.color)
                    }
                }
                addDay(projet.createdAt)
                projet.dateEcheance?.let { addDay(it) }
            }
        }
    }

    // Reset sélection si on change de mois
    LaunchedEffect(monthOffset) { selectedDay = null }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (abs(dragAccum) > 80f) {
                            monthOffset += if (dragAccum < 0) 1 else -1
                        }
                        dragAccum = 0f
                    },
                    onHorizontalDrag = { _, delta -> dragAccum += delta }
                )
            }
    ) {
        // ── En-tête mois ──────────────────────────────────────────────────────
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            IconButton(onClick = { monthOffset-- }) {
                Icon(Icons.Default.ChevronLeft, null, tint = NovaWhiteAlpha60)
            }
            Text(
                text       = monthLabel,
                style      = MaterialTheme.typography.labelLarge,
                color      = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(onClick = { monthOffset++ }) {
                Icon(Icons.Default.ChevronRight, null, tint = NovaWhiteAlpha60)
            }
        }

        Spacer(Modifier.height(6.dp))

        // ── Jours de la semaine ───────────────────────────────────────────────
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("L", "M", "M", "J", "V", "S", "D").forEach { jour ->
                Text(
                    text      = jour,
                    style     = MaterialTheme.typography.labelSmall,
                    color     = NovaWhiteAlpha60,
                    modifier  = Modifier.width(32.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // ── Grille des jours ──────────────────────────────────────────────────
        val firstDayOfWeek = Calendar.getInstance().apply {
            set(year, month, 1)
        }.get(Calendar.DAY_OF_WEEK).let { raw -> (raw + 5) % 7 }

        val totalCells = firstDayOfWeek + daysInMonth
        val rows       = (totalCells + 6) / 7

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            repeat(rows) { row ->
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    repeat(7) { col ->
                        val cellIndex = row * 7 + col
                        val day       = cellIndex - firstDayOfWeek + 1

                        if (day < 1 || day > daysInMonth) {
                            Box(modifier = Modifier.size(32.dp))
                        } else {
                            val isToday    = isCurrentMonth && day == todayDay
                            val isSelected = day == selectedDay
                            val hasProjet  = day in activeDays
                            val dayColor   = dayColors[day] ?: NovaPurple

                            DayCell(
                                day        = day,
                                isToday    = isToday,
                                isSelected = isSelected,
                                hasProjet  = hasProjet,
                                color      = dayColor,
                                onClick    = {
                                    selectedDay = if (selectedDay == day) null else day
                                    val cal = Calendar.getInstance().apply {
                                        set(year, month, day, 0, 0, 0)
                                        set(Calendar.MILLISECOND, 0)
                                    }
                                    onDayClick(cal.timeInMillis)
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun DayCell(
    day       : Int,
    isToday   : Boolean,
    isSelected: Boolean,
    hasProjet : Boolean,
    color     : Color,
    onClick   : () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier         = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    isToday    -> NovaPurple
                    isSelected -> Color.White.copy(alpha = 0.15f)
                    hasProjet  -> color.copy(alpha = 0.25f)  // ← toujours visible
                    else       -> Color.Transparent
                }
            )
            .then(
                when {
                    isToday    -> Modifier.border(1.dp, NovaPurple, RoundedCornerShape(8.dp))
                    isSelected -> Modifier.border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    hasProjet  -> Modifier.border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                    else       -> Modifier
                }
            )
            .clickable(onClick = onClick)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text       = day.toString(),
                style      = MaterialTheme.typography.labelSmall,
                color      = when {
                    isToday    -> Color.White
                    isSelected -> Color.White
                    hasProjet  -> Color.White
                    else       -> NovaWhiteAlpha60
                },
                fontWeight = if (isToday || hasProjet) FontWeight.Bold else FontWeight.Normal
            )
            // Point indicateur — visible même si le jour est sélectionné
            if (hasProjet && !isToday) {
                Spacer(Modifier.height(1.dp))
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}