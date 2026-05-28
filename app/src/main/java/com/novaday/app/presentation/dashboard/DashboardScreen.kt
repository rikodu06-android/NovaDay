package com.novaday.app.presentation.dashboard

import com.novaday.app.presentation.theme.parseColor
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novaday.app.presentation.components.*
import com.novaday.app.presentation.edit.ItemLevel
import com.novaday.app.presentation.edit.UniversalEditSheet
import com.novaday.app.presentation.theme.*

@Composable
fun DashboardScreen(
    onProjetClick: (Long) -> Unit,
    onDashboardAnalytiqueClick: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showCreateSheet by remember { mutableStateOf(false) }
    var editingProjetId by remember { mutableStateOf<Long?>(null) }
    var statutProjetId by remember { mutableStateOf<Long?>(null) }

    AnimatedGradientBackground(progress = uiState.globalProgress) {

        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    text = { Text("Nouveau projet") },
                    icon = { Icon(Icons.Default.Add, null) },
                    onClick = { showCreateSheet = true },
                    containerColor = NovaPurple,
                    contentColor = Color.White
                )
            }
        ) { padding ->

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NovaPurple)
                }
                return@Scaffold
            }

            LazyColumn(
                contentPadding = PaddingValues(
                    top = padding.calculateTopPadding() + 12.dp,
                    bottom = padding.calculateBottomPadding() + 100.dp,
                    start = 20.dp,
                    end = 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // ── En-tête logo + titre ───────────────────────────────────
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.clickable { onDashboardAnalytiqueClick() },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "✦",
                                style = MaterialTheme.typography.headlineMedium,
                                color = NovaPurple
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "NovaDay",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Ton univers",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NovaWhiteAlpha60
                                )
                            }
                        }

                        IconButton(onClick = onDashboardAnalytiqueClick) {
                            Icon(
                                Icons.Default.Dashboard,
                                contentDescription = "Dashboard",
                                tint = NovaWhiteAlpha60
                            )
                        }
                    }
                }

                // ── Jauge fractale + % ─────────────────────────────────────
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FractalGauge(
                            globalProgress = uiState.globalProgress,
                            subProgresses = uiState.projets.map { it.progression },
                            size = 220.dp
                        )

                        Spacer(Modifier.height(8.dp))

                        val displayPercent by animateIntAsState(
                            targetValue = (uiState.globalProgress * 100).toInt(),
                            animationSpec = tween(1000),
                            label = "pct"
                        )

                        Text(
                            text = "$displayPercent%",
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = progressLabel(uiState.globalProgress),
                            style = MaterialTheme.typography.bodySmall,
                            color = NovaWhiteAlpha60,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // ── Timeline ───────────────────────────────────────────────
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = NovaWhiteAlpha15),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        NovaTimeline(
                            projets    = uiState.tousLesProjets,  // ← était uiState.projets
                            onDayClick = { ts -> viewModel.setJourFiltre(ts) },
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }

                // ── Filtres catégories ─────────────────────────────────────
                if (uiState.categories.isNotEmpty()) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = uiState.filtreCategorie == null,
                                    onClick = { viewModel.setFiltreCategorie(null) },
                                    label = {
                                        Text("Tous", style = MaterialTheme.typography.labelSmall)
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NovaPurple.copy(alpha = 0.3f),
                                        selectedLabelColor = NovaPurple,
                                        containerColor = NovaWhiteAlpha15,
                                        labelColor = NovaWhiteAlpha60
                                    )
                                )
                            }
                            items(uiState.categories) { cat ->
                                val catColor = parseColor(cat.couleurHex)
                                FilterChip(
                                    selected = uiState.filtreCategorie == cat.id,
                                    onClick = { viewModel.setFiltreCategorie(cat.id) },
                                    label = {
                                        Text(
                                            "${cat.emoji} ${cat.nom}",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = catColor.copy(alpha = 0.3f),
                                        selectedLabelColor = catColor,
                                        containerColor = NovaWhiteAlpha15,
                                        labelColor = NovaWhiteAlpha60
                                    )
                                )
                            }
                        }
                    }
                }

                // ── Divider + label projets ────────────────────────────────
                if (uiState.projets.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = NovaWhiteAlpha15
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "MES PROJETS",
                                style = MaterialTheme.typography.labelSmall,
                                color = NovaWhiteAlpha60,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(12.dp))
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = NovaWhiteAlpha15
                            )
                        }
                    }
                }

                // ── Liste projets avec swipe ───────────────────────────────
                items(uiState.projets, key = { it.id }) { projet ->
                    SwipeableCard(
                        currentStatut = projet.statut,
                        onStatutChange = { viewModel.updateStatutProjet(projet.id, it) },
                        onDelete = { viewModel.deleteProjet(projet.id) }
                    ) {
                        EnrichedProjetCard(
                            projet = projet,
                            onClick = { onProjetClick(projet.id) },
                            onDelete = { viewModel.deleteProjet(projet.id) },
                            onCloture = { viewModel.cloturerProjet(projet.id) },
                            onDeleteMedia = { mediaId -> viewModel.deleteMedia(mediaId) },
                            onEdit = { editingProjetId = projet.id },
                            onCreateObjectif = { onProjetClick(projet.id) },
                            onChangeStatut = { statutProjetId = projet.id }
                        )
                    }
                }

                    // ── État vide ──────────────────────────────────────────────
                    if (uiState.projets.isEmpty()) {
                        item {
                            EmptySection(
                                "✦",
                                "Ton univers est vide",
                                "Crée ton premier projet\npour allumer les étoiles"
                            )
                        }
                    }
                }
            }

            // ── Sheet édition projet ───────────────────────────────────────────
            editingProjetId?.let { id ->
                UniversalEditSheet(
                    itemLevel = ItemLevel.PROJET,
                    itemId = id,
                    onDismiss = { editingProjetId = null },
                    onCreateSubItem = { parentId ->
                        editingProjetId = null
                        onProjetClick(parentId)
                    }
                )
            }
        }

        // ── Sheet création projet ──────────────────────────────────────────────
        if (showCreateSheet) {
            UniversalCreateSheet(
                level = CreateLevel.PROJET,
                categories = uiState.categories,
                onDismiss = { showCreateSheet = false },
                onCreate = { params, photoUri -> viewModel.createProjet(params, photoUri, context) }
            )
        }
    }
