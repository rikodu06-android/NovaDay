package com.novaday.app.presentation.objectif

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.novaday.app.domain.model.*
import com.novaday.app.presentation.components.*
import com.novaday.app.presentation.theme.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObjectifScreen(
    onTacheClick  : (Long) -> Unit,          // ← Navigation vers TacheScreen
    onNavigateBack: () -> Unit,
    viewModel: ObjectifViewModel = hiltViewModel()
) {
    val uiState      by viewModel.uiState.collectAsStateWithLifecycle()
    val context      = LocalContext.current
    val focusManager = LocalFocusManager.current

    val objectif = uiState.objectif

    var titreLocal       by remember(objectif?.titre)       { mutableStateOf(objectif?.titre ?: "") }
    var descriptionLocal by remember(objectif?.description) { mutableStateOf(objectif?.description ?: "") }
    var showDatePicker   by remember { mutableStateOf(false) }
    var showCreateSheet  by remember { mutableStateOf(false) }
    var fullscreenPhoto  by remember { mutableStateOf<String?>(null) }

    val photoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { viewModel.addPhoto(it, context) } }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor     = Color.White,
        unfocusedTextColor   = Color.White,
        focusedBorderColor   = NovaPurple,
        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
        cursorColor          = NovaPurple,
        focusedLabelColor    = NovaPurple,
        unfocusedLabelColor  = Color.White.copy(alpha = 0.5f)
    )

    AnimatedGradientBackground(progress = objectif?.progression ?: 0f) {

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        AnimatedVisibility(visible = uiState.savedFeedback) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Check, null,
                                    tint = Color(0xFF4EF0A0), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Sauvegardé", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4EF0A0))
                            }
                        }
                    },
                    navigationIcon = {
                        Column(
                            modifier = Modifier.padding(start = 8.dp).clickable { onNavigateBack() }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Retour",
                                    tint = Color.White, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Projet", style = MaterialTheme.typography.titleLarge,
                                    color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            objectif?.let {
                                Spacer(Modifier.height(2.dp))
                                Text(it.titre, style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.SemiBold)
                                Text(
                                    SimpleDateFormat("dd MMM yyyy", Locale.FRENCH).format(Date(it.createdAt)),
                                    style = MaterialTheme.typography.labelSmall, color = NovaPurple.copy(alpha = 0.9f)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick        = { showCreateSheet = true },
                    containerColor = NovaPurple,
                    contentColor   = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Nouvelle tâche")
                }
            }
        ) { padding ->

            if (uiState.isLoading || objectif == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NovaPurple)
                }
                return@Scaffold
            }

            LazyColumn(
                contentPadding = PaddingValues(
                    top    = padding.calculateTopPadding() + 8.dp,
                    bottom = padding.calculateBottomPadding() + 100.dp,
                    start  = 16.dp,
                    end    = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // ── En-tête objectif ───────────────────────────────────────
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors   = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                        shape    = RoundedCornerShape(24.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MiniCircularGauge(
                                    progress = objectif.progression,
                                    label    = "${(objectif.progression * 100).toInt()}%",
                                    size     = 80
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    objectif.categorie?.let { cat ->
                                        Surface(
                                            color = parseColor(cat.couleurHex).copy(alpha = 0.2f),
                                            shape = CircleShape
                                        ) {
                                            Text("${cat.emoji} ${cat.nom}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = parseColor(cat.couleurHex),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                        }
                                        Spacer(Modifier.height(6.dp))
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.DateRange, null,
                                            tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(12.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            SimpleDateFormat("dd MMM yyyy", Locale.FRENCH).format(Date(objectif.createdAt)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text("${objectif.tachesCompleted}/${objectif.tachesTotal} tâches",
                                        style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            OutlinedTextField(
                                value         = titreLocal,
                                onValueChange = { titreLocal = it; viewModel.onTitreChange(it) },
                                label         = { Text("Titre") },
                                modifier      = Modifier.fillMaxWidth(),
                                shape         = RoundedCornerShape(12.dp),
                                colors        = fieldColors,
                                singleLine    = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value         = descriptionLocal,
                                onValueChange = { descriptionLocal = it; viewModel.onDescriptionChange(it) },
                                label         = { Text("Description") },
                                modifier      = Modifier.fillMaxWidth().heightIn(min = 70.dp),
                                shape         = RoundedCornerShape(12.dp),
                                colors        = fieldColors,
                                maxLines      = 4,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                            )

                            Spacer(Modifier.height(16.dp))

                            // Statut
                            Text("STATUT", style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, letterSpacing = 1.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Statut.entries.forEach { statut ->
                                    val isSelected = statut == objectif.statut
                                    Surface(
                                        onClick  = { viewModel.updateStatutObjectif(statut) },
                                        modifier = Modifier.weight(1f),
                                        shape    = RoundedCornerShape(10.dp),
                                        color    = if (isSelected) statut.color.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f),
                                        border   = if (isSelected) BorderStroke(1.dp, statut.color.copy(alpha = 0.7f)) else null
                                    ) {
                                        Column(modifier = Modifier.padding(vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(statut.emoji, fontSize = 14.sp)
                                            Text(statut.label,
                                                color = if (isSelected) statut.color else Color.White.copy(alpha = 0.4f),
                                                fontSize = 9.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            // Urgence
                            Text("URGENCE", style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, letterSpacing = 1.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Urgence.entries.forEach { urgence ->
                                    val isSelected = urgence == objectif.urgence
                                    FilterChip(
                                        selected = isSelected,
                                        onClick  = { viewModel.updateUrgenceObjectif(urgence) },
                                        label    = { Text(urgence.label, fontSize = 12.sp) },
                                        colors   = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = urgence.color.copy(alpha = 0.2f),
                                            selectedLabelColor     = urgence.color,
                                            containerColor         = Color.White.copy(alpha = 0.06f),
                                            labelColor             = Color.White.copy(alpha = 0.5f)
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true, selected = isSelected,
                                            selectedBorderColor = urgence.color.copy(alpha = 0.6f),
                                            borderColor = Color.Transparent
                                        )
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            // Échéance
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AssistChip(
                                    onClick = { showDatePicker = true },
                                    label   = {
                                        Text(
                                            objectif.dateEcheance?.let {
                                                val isLate = it < System.currentTimeMillis()
                                                val label = SimpleDateFormat("dd MMM yyyy", Locale.FRENCH).format(Date(it))
                                                if (isLate) "⚠ $label" else "📅 $label"
                                            } ?: "📅 Ajouter une échéance",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = objectif.dateEcheance?.let {
                                                if (it < System.currentTimeMillis()) Color(0xFFFF4757) else NovaPurple
                                            } ?: Color.White.copy(alpha = 0.5f)
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(containerColor = Color.White.copy(alpha = 0.06f)),
                                    border = AssistChipDefaults.assistChipBorder(enabled = true, borderColor = Color.White.copy(alpha = 0.1f))
                                )
                                if (objectif.dateEcheance != null) {
                                    IconButton(onClick = { viewModel.updateEcheance(null) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Close, null, tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Photos ─────────────────────────────────────────────────
                val photos = objectif.medias.filter { it.type == MediaType.PHOTO }
                if (photos.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors   = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                            shape    = RoundedCornerShape(20.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("PHOTOS", style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, letterSpacing = 1.sp)
                                    IconButton(
                                        onClick  = { photoLauncher.launch("image/*") },
                                        modifier = Modifier.size(28.dp).clip(CircleShape).background(NovaPurple.copy(alpha = 0.2f))
                                    ) {
                                        Icon(Icons.Default.Add, null, tint = NovaPurple, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                photos.chunked(2).forEach { row ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        row.forEach { media ->
                                            Box(
                                                modifier = Modifier.weight(1f).aspectRatio(1f)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { fullscreenPhoto = media.path }
                                            ) {
                                                AsyncImage(model = File(media.path), contentDescription = null,
                                                    contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                                IconButton(
                                                    onClick  = { viewModel.deleteMedia(media.id) },
                                                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(24.dp)
                                                        .clip(CircleShape).background(Color.Black.copy(alpha = 0.5f))
                                                ) {
                                                    Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                                }
                                            }
                                        }
                                        if (row.size == 1) Box(modifier = Modifier.weight(1f))
                                    }
                                    Spacer(Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }

                // ── Valeurs numériques ─────────────────────────────────────
                val valeurs = objectif.valeurs
                if (valeurs.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors   = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                            shape    = RoundedCornerShape(20.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("VALEUR", style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, letterSpacing = 1.sp)
                                Spacer(Modifier.height(12.dp))
                                valeurs.forEach { valeur ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                                                .background(NovaPurple.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Numbers, null, tint = NovaPurple, modifier = Modifier.size(22.dp))
                                        }
                                        Column {
                                            Row(verticalAlignment = Alignment.Bottom) {
                                                Text(
                                                    valeur.valeur.let { if (it == it.toLong().toDouble()) it.toLong().toString() else it.toString() },
                                                    style = MaterialTheme.typography.headlineMedium,
                                                    color = Color.White, fontWeight = FontWeight.Bold
                                                )
                                                if (valeur.unite.isNotBlank()) {
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(valeur.unite, style = MaterialTheme.typography.titleMedium,
                                                        color = NovaPurple, fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.padding(bottom = 4.dp))
                                                }
                                            }
                                        }
                                        Spacer(Modifier.weight(1f))
                                        IconButton(onClick = { viewModel.deleteValeurNumerique(valeur.id) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Close, null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Liste à cocher (éditable) ──────────────────────────────
                item {
                    EditableChecklistSection(
                        items    = objectif.listeChoix,
                        onToggle = { id, coche -> viewModel.toggleListeChoixItem(id, coche) },
                        onAdd    = { viewModel.addListeChoixItem(it) },
                        onEdit   = { id, text -> viewModel.updateListeChoixItem(id, text) },
                        onDelete = { viewModel.deleteListeChoixItem(it) }
                    )
                }

                // ── Magnétophone ───────────────────────────────────────────
                item {
                    AudioRecorderSection(
                        audios     = uiState.audios,
                        parentType = "OBJECTIF",
                        onSave     = { path, nom, durationMs -> viewModel.addAudio(path, nom, durationMs) },
                        onDelete   = { viewModel.deleteAudio(it) }
                    )
                }

                // ── Section Tâches ─────────────────────────────────────────
                item {
                    Row(
                        modifier          = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tâches", style = MaterialTheme.typography.titleMedium,
                            color = Color.White, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(8.dp))
                        Badge(containerColor = NovaPurple.copy(alpha = 0.7f), contentColor = Color.White) {
                            Text("${objectif.taches.size}")
                        }
                    }
                }

                val (completed, pending) = objectif.taches
                    .filter { !it.cloture }
                    .partition { it.completed }

                items(pending, key = { it.id }) { tache ->
                    AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically()) {
                        SwipeableCard(
                            currentStatut  = tache.statut,
                            onStatutChange = { viewModel.updateStatutTache(tache.id, it) },
                            onDelete       = { viewModel.deleteTache(tache.id) },
                            onOpen         = { onTacheClick(tache.id) }    // ← Navigation Niveau 3
                        ) {
                            TacheItem(
                                tache         = tache,
                                onToggle      = { viewModel.toggleTache(tache.id, !tache.completed) },
                                onDelete      = { viewModel.deleteTache(tache.id) },
                                onOpen        = { onTacheClick(tache.id) },
                                onToggleChoix = { itemId, coche -> viewModel.toggleListeChoixItem(itemId, coche) },
                                onPhotoClick  = { path -> fullscreenPhoto = path },
                                onDeleteMedia = { mediaId -> viewModel.deleteMedia(mediaId) }
                            )
                        }
                    }
                }

                if (completed.isNotEmpty()) {
                    item {
                        Text("Complétées (${completed.size})", style = MaterialTheme.typography.labelMedium,
                            color = NovaWhiteAlpha60, fontWeight = FontWeight.Medium)
                    }
                    items(completed, key = { it.id }) { tache ->
                        SwipeableCard(
                            currentStatut  = tache.statut,
                            onStatutChange = { viewModel.updateStatutTache(tache.id, it) },
                            onDelete       = { viewModel.deleteTache(tache.id) },
                            onOpen         = { onTacheClick(tache.id) }
                        ) {
                            TacheItem(
                                tache         = tache,
                                onToggle      = { viewModel.toggleTache(tache.id, !tache.completed) },
                                onDelete      = { viewModel.deleteTache(tache.id) },
                                onOpen        = { onTacheClick(tache.id) },
                                onToggleChoix = { itemId, coche -> viewModel.toggleListeChoixItem(itemId, coche) },
                                onPhotoClick  = { path -> fullscreenPhoto = path },
                                onDeleteMedia = { mediaId -> viewModel.deleteMedia(mediaId) }
                            )
                        }
                    }
                }

                if (objectif.taches.isEmpty()) {
                    item {
                        EmptySection(
                            emoji    = "⭐",
                            title    = "Aucune tâche",
                            subtitle = "Appuie sur + pour ajouter\nune tâche à cet objectif"
                        )
                    }
                }
            }
        }
    }

    // ── Photo plein écran ──────────────────────────────────────────────────────
    fullscreenPhoto?.let { path ->
        Dialog(
            onDismissRequest = { fullscreenPhoto = null },
            properties       = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black).clickable { fullscreenPhoto = null },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(model = File(path), contentDescription = null,
                    contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                IconButton(onClick = { fullscreenPhoto = null },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
                    Icon(Icons.Default.Close, null, tint = Color.White)
                }
            }
        }
    }

    // ── DatePicker ────────────────────────────────────────────────────────────
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = objectif?.dateEcheance ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton    = {
                TextButton(onClick = {
                    viewModel.updateEcheance(datePickerState.selectedDateMillis)
                    showDatePicker = false
                }) { Text("OK", color = NovaPurple) }
            },
            dismissButton    = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Annuler", color = Color.White.copy(alpha = 0.6f))
                }
            },
            colors = DatePickerDefaults.colors(containerColor = NovaSurface)
        ) {
            DatePicker(state = datePickerState, colors = DatePickerDefaults.colors(containerColor = NovaSurface))
        }
    }

    // ── Sheet création tâche ───────────────────────────────────────────────────
    if (showCreateSheet) {
        UniversalCreateSheet(
            level           = CreateLevel.TACHE,
            categories      = uiState.categories,
            lockedCategorie = uiState.objectif?.categorie,
            parentTitre     = uiState.objectif?.titre,
            onDismiss       = { showCreateSheet = false },
            onCreate        = { params, photoUris ->
                viewModel.createTache(params, photoUris, context)
            }
        )
    }
}

// ── TacheItem ─────────────────────────────────────────────────────────────────

@Composable
private fun TacheItem(
    tache        : Tache,
    onToggle     : () -> Unit,
    onDelete     : () -> Unit,
    onOpen       : () -> Unit,                  // ← Naviguer vers TacheScreen
    onToggleChoix: (Long, Boolean) -> Unit,
    onPhotoClick : (String) -> Unit,
    onDeleteMedia: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = if (tache.completed) 0.05f else 0.10f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked         = tache.completed,
                onCheckedChange = { onToggle() },
                colors          = CheckboxDefaults.colors(
                    checkedColor   = NovaPurple,
                    uncheckedColor = NovaWhiteAlpha60,
                    checkmarkColor = Color.White
                )
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text           = tache.titre,
                    style          = MaterialTheme.typography.bodyMedium,
                    color          = if (tache.completed) NovaWhiteAlpha60 else Color.White,
                    fontWeight     = if (tache.completed) FontWeight.Normal else FontWeight.Medium,
                    textDecoration = if (tache.completed) TextDecoration.LineThrough else null
                )
                if (tache.description.isNotBlank()) {
                    Text(text = tache.description, style = MaterialTheme.typography.bodySmall,
                        color = NovaWhiteAlpha60.copy(alpha = if (tache.completed) 0.4f else 0.6f))
                }
                if (!tache.completed) {
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        UrgenceBadge(urgence = tache.urgence)
                        tache.categorie?.let { cat ->
                            CategorieBadge(emoji = cat.emoji, nom = cat.nom, colorHex = cat.couleurHex)
                        }
                    }
                }
            }
            // ── Bouton "Voir détails" → TacheScreen ────────────────────────
            IconButton(
                onClick  = onOpen,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(NovaPurple.copy(alpha = 0.15f))
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, "Détails",
                    tint = NovaPurple, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Close, "Supprimer",
                    tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
            }
        }

        // Photos miniatures
        val photos = tache.medias.filter { it.type == MediaType.PHOTO }
        if (photos.isNotEmpty()) {
            val chunked = photos.chunked(2)
            chunked.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { media ->
                        Box(
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                                .clip(RoundedCornerShape(10.dp)).clickable { onPhotoClick(media.path) }
                        ) {
                            AsyncImage(model = File(media.path), contentDescription = null,
                                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            IconButton(
                                onClick  = { onDeleteMedia(media.id) },
                                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(22.dp)
                                    .clip(CircleShape).background(Color.Black.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(10.dp))
                            }
                        }
                    }
                    if (row.size == 1) Box(modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
            }
        }

        // Checklist aperçu (lecture seule — édition complète dans TacheScreen)
        if (tache.listeChoix.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.05f)).padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Liste", style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp)
                    Text("${tache.listeChoix.count { it.coche }}/${tache.listeChoix.size}",
                        style = MaterialTheme.typography.labelSmall, color = NovaPurple, fontSize = 10.sp)
                }
                Spacer(Modifier.height(4.dp))
                tache.listeChoix.take(3).forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleChoix(item.id, !item.coche) }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = item.coche, onCheckedChange = { onToggleChoix(item.id, it) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = NovaPurple, uncheckedColor = Color.White.copy(alpha = 0.4f),
                                checkmarkColor = Color.White
                            )
                        )
                        Text(item.libelle, style = MaterialTheme.typography.bodySmall,
                            color = if (item.coche) Color.White.copy(alpha = 0.4f) else Color.White,
                            textDecoration = if (item.coche) TextDecoration.LineThrough else null,
                            modifier = Modifier.weight(1f))
                    }
                }
                if (tache.listeChoix.size > 3) {
                    TextButton(onClick = onOpen, modifier = Modifier.align(Alignment.End)) {
                        Text("Voir tout (${tache.listeChoix.size})", fontSize = 10.sp, color = NovaPurple)
                    }
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress   = { tache.listeChoix.count { it.coche }.toFloat() / tache.listeChoix.size },
                    modifier   = Modifier.fillMaxWidth().clip(CircleShape).height(3.dp),
                    color      = NovaPurple,
                    trackColor = Color.White.copy(alpha = 0.1f)
                )
            }
        }
    }
}
