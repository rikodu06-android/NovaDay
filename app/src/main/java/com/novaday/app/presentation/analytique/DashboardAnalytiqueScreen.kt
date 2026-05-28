package com.novaday.app.presentation.analytique

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novaday.app.domain.model.Categorie
import com.novaday.app.domain.model.Projet
import com.novaday.app.presentation.components.AnimatedGradientBackground
import com.novaday.app.presentation.theme.parseColor
import com.novaday.app.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardAnalytiqueScreen(
    onNavigateBack: () -> Unit,
    viewModel: DashboardAnalytiqueViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AnimatedGradientBackground(progress = uiState.globalProgress) {

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Dashboard Nova", style = MaterialTheme.typography.titleLarge,
                                color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Vue globale", style = MaterialTheme.typography.labelSmall,
                                color = NovaWhiteAlpha60)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NovaPurple)
                }
                return@Scaffold
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // ── Phrase motivante ───────────────────────────────────────
                Card(
                    colors = CardDefaults.cardColors(containerColor = NovaPurple.copy(alpha = 0.2f)),
                    shape  = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text      = uiState.phraseMotivante,
                        style     = MaterialTheme.typography.bodyMedium,
                        color     = Color.White,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier  = Modifier.padding(16.dp).fillMaxWidth()
                    )
                }

                // ── Stats globales ─────────────────────────────────────────
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard("Projets",   "${uiState.projets.size}",         Modifier.weight(1f))
                    StatCard("Complétés", "${(uiState.globalProgress * 100).toInt()}%", Modifier.weight(1f))
                    val tachesTotal = uiState.projets.sumOf { it.tachesTotal }
                    val tachesOk    = uiState.projets.sumOf { it.tachesCompleted }
                    StatCard("Tâches",    "$tachesOk/$tachesTotal",           Modifier.weight(1f))
                }

                // ── Graphique barres : progression par projet ──────────────
                if (uiState.projets.isNotEmpty()) {
                    NovaCard(title = "Progression par projet") {
                        BarChart(projets = uiState.projets)
                    }
                }

                // ── Graphique anneaux : répartition par catégorie ──────────
                if (uiState.categories.isNotEmpty() && uiState.projets.isNotEmpty()) {
                    NovaCard(title = "Répartition par catégorie") {
                        DonutChart(
                            projets    = uiState.projets,
                            categories = uiState.categories
                        )
                    }
                }

                // ── Insights Nova ──────────────────────────────────────────
                if (uiState.insights.isNotEmpty()) {
                    NovaCard(title = "✦ Insights Nova") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.insights.forEach { insight ->
                                Text(
                                    text  = insight,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ── Composants internes ───────────────────────────────────────────────────────

@Composable
private fun NovaCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = NovaWhiteAlpha15),
        shape    = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text       = title,
                style      = MaterialTheme.typography.titleSmall,
                color      = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors   = CardDefaults.cardColors(containerColor = NovaWhiteAlpha15),
        shape    = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier            = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = NovaWhiteAlpha60)
        }
    }
}

// ── Graphique barres ──────────────────────────────────────────────────────────

@Composable
private fun BarChart(projets: List<Projet>) {
    val maxTitre = 12
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        projets.take(8).forEach { projet ->
            val progressAnim by animateFloatAsState(
                targetValue   = projet.progression,
                animationSpec = tween(900, easing = FastOutSlowInEasing),
                label         = "bar_${projet.id}"
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text     = projet.titre.take(maxTitre) + if (projet.titre.length > maxTitre) "…" else "",
                    style    = MaterialTheme.typography.labelSmall,
                    color    = NovaWhiteAlpha60,
                    modifier = Modifier.width(90.dp)
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(NovaWhiteAlpha15)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressAnim)
                            .clip(RoundedCornerShape(5.dp))
                            .background(progressAccentColor(projet.progression))
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "${(projet.progression * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

// ── Graphique anneau (Donut) ──────────────────────────────────────────────────

@Composable
private fun DonutChart(
    projets: List<Projet>,
    categories: List<Categorie>
) {
    // Calcul des parts
    val total = projets.size.toFloat().coerceAtLeast(1f)
    val segments = categories.mapNotNull { cat ->
        val count = projets.count { it.categorie?.id == cat.id }
        if (count == 0) null
        else Triple(cat, count, count / total)
    } + run {
        val sansCategorie = projets.count { it.categorie == null }
        if (sansCategorie > 0) listOf(Triple(
            Categorie(nom = "Autre", couleurHex = "#8E8E93"),
            sansCategorie,
            sansCategorie / total
        )) else emptyList()
    }

    Row(
        modifier          = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Canvas anneau
        val animatedSegments = segments.map { (cat, _, fraction) ->
            val anim by animateFloatAsState(
                targetValue   = fraction,
                animationSpec = tween(900),
                label         = "donut_${cat.nom}"
            )
            Pair(parseColor(cat.couleurHex), anim)
        }

        androidx.compose.foundation.Canvas(
            modifier = Modifier.size(130.dp)
        ) {
            val strokeWidth = 22.dp.toPx()
            val radius      = (size.minDimension - strokeWidth) / 2f
            val cx          = size.width / 2f
            val cy          = size.height / 2f
            var startAngle  = -90f

            animatedSegments.forEach { (color, fraction) ->
                val sweep = fraction * 360f
                drawArc(
                    color      = color,
                    startAngle = startAngle,
                    sweepAngle = sweep - 2f, // gap
                    useCenter  = false,
                    style      = Stroke(strokeWidth, cap = StrokeCap.Round),
                    topLeft    = Offset(cx - radius, cy - radius),
                    size       = Size(radius * 2, radius * 2)
                )
                startAngle += sweep
            }
        }

        Spacer(Modifier.width(16.dp))

        // Légende
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            segments.forEach { (cat, count, _) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(parseColor(cat.couleurHex))
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "${cat.emoji.takeIf { it.isNotBlank() }?.let { "$it " } ?: ""}${cat.nom} ($count)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}