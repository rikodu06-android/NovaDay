package com.novaday.app.presentation.tache

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
fun TacheScreen(
    onNavigateBack: () -> Unit,
    viewModel: TacheViewModel = hiltViewModel()
) {
    val uiState      by viewModel.uiState.collectAsStateWithLifecycle()
    val context      = LocalContext.current
    val focusManager = LocalFocusManager.current

    val tache = uiState.tache

    var titreLocal       by remember(tache?.titre)       { mutableStateOf(tache?.titre ?: "") }
    var descriptionLocal by remember(tache?.description) { mutableStateOf(tache?.description ?: "") }
    var showDatePicker   by remember { mutableStateOf(false) }
    var fullscreenPhoto  by remember { mutableStateOf<String?>(null) }
    var newNoteText      by remember { mutableStateOf("") }
    var editingNoteId    by remember { mutableStateOf<Long?>(null) }
    var editingNoteText  by remember { mutableStateOf("") }

    val photoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> -> uris.forEach { viewModel.addPhoto(it, context) } }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor     = Color.White,
        unfocusedTextColor   = Color.White,
        focusedBorderColor   = NovaPurple,
        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
        cursorColor          = NovaPurple,
        focusedLabelColor    = NovaPurple,
        unfocusedLabelColor  = Color.White.copy(alpha = 0.5f)
    )

    AnimatedGradientBackground(progress = tache?.progression ?: 0f) {

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        AnimatedVisibility(visible = uiState.savedFeedback) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Check,
                                    null,
                                    tint     = Color(0xFF4EF0A0),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Sauvegardé",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF4EF0A0)
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        Column(
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .clickable { onNavigateBack() }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Retour",
                                    tint     = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Objectif",
                                    style      = MaterialTheme.typography.titleLarge,
                                    color      = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            tache?.let {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text       = it.titre,
                                    style      = MaterialTheme.typography.bodyMedium,
                                    color      = Color.White.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text  = SimpleDateFormat("dd MMM yyyy", Locale.FRENCH)
                                        .format(Date(it.createdAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NovaPurple.copy(alpha = 0.9f)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->

            if (uiState.isLoading || tache == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NovaPurple)
                }
                return@Scaffold
            }

            LazyColumn(
                contentPadding = PaddingValues(
                    top    = padding.calculateTopPadding() + 8.dp,
                    bottom = padding.calculateBottomPadding() + 60.dp,
                    start  = 16.dp,
                    end    = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // ── En-tête tâche ──────────────────────────────────────────
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors   = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                        shape    = RoundedCornerShape(24.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MiniCircularGauge(
                                    progress = tache.progression,
                                    label    = "${(tache.progression * 100).toInt()}%",
                                    size     = 80
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    tache.categorie?.let { cat ->
                                        Surface(
                                            color = parseColor(cat.couleurHex).copy(alpha = 0.2f),
                                            shape = CircleShape
                                        ) {
                                            Text(
                                                "${cat.emoji} ${cat.nom}",
                                                style    = MaterialTheme.typography.labelSmall,
                                                color    = parseColor(cat.couleurHex),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                    }
                                    Surface(
                                        color = Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier          = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.DateRange, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(13.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                SimpleDateFormat("dd MMM yyyy", Locale.FRENCH).format(Date(tache.createdAt)),
                                                style      = MaterialTheme.typography.labelMedium,
                                                color      = Color.White.copy(alpha = 0.9f),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    if (tache.listeChoix.isNotEmpty()) {
                                        val done = tache.listeChoix.count { it.coche }
                                        Text(
                                            "$done/${tache.listeChoix.size} items cochés",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            // Titre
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

                            // Description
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
                                    val isSelected = statut == tache.statut
                                    Surface(
                                        onClick   = { viewModel.updateStatut(statut) },
                                        modifier  = Modifier.weight(1f),
                                        shape     = RoundedCornerShape(10.dp),
                                        color     = if (isSelected) statut.color.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f),
                                        border    = if (isSelected) BorderStroke(1.dp, statut.color.copy(alpha = 0.7f)) else null
                                    ) {
                                        Column(modifier = Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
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
                                    val isSelected = urgence == tache.urgence
                                    FilterChip(
                                        selected = isSelected,
                                        onClick  = { viewModel.updateUrgence(urgence) },
                                        label    = { Text(urgence.label, fontSize = 12.sp) },
                                        colors   = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = urgence.color.copy(alpha = 0.2f),
                                            selectedLabelColor     = urgence.color,
                                            containerColor         = Color.White.copy(alpha = 0.06f),
                                            labelColor             = Color.White.copy(alpha = 0.5f)
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled             = true,
                                            selected            = isSelected,
                                            selectedBorderColor = urgence.color.copy(alpha = 0.6f),
                                            borderColor         = Color.Transparent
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
                                            tache.dateEcheance?.let {
                                                val isLate = it < System.currentTimeMillis()
                                                val label = SimpleDateFormat("dd MMM yyyy", Locale.FRENCH).format(Date(it))
                                                if (isLate) "⚠ $label" else "📅 $label"
                                            } ?: "📅 Ajouter une échéance",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tache.dateEcheance?.let {
                                                if (it < System.currentTimeMillis()) Color(0xFFFF4757) else NovaPurple
                                            } ?: Color.White.copy(alpha = 0.5f)
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(containerColor = Color.White.copy(alpha = 0.06f)),
                                    border = AssistChipDefaults.assistChipBorder(enabled = true, borderColor = Color.White.copy(alpha = 0.1f))
                                )
                                if (tache.dateEcheance != null) {
                                    IconButton(onClick = { viewModel.updateEcheance(null) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Close, null, tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Photos ─────────────────────────────────────────────────
                val photos = tache.medias.filter { it.type == MediaType.PHOTO }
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

                // ── Bouton ajouter photo (si aucune) ───────────────────────
                if (photos.isEmpty()) {
                    item {
                        OutlinedButton(
                            onClick  = { photoLauncher.launch("image/*") },
                            modifier = Modifier.fillMaxWidth(),
                            shape    = RoundedCornerShape(12.dp),
                            colors   = ButtonDefaults.outlinedButtonColors(contentColor = NovaPurple),
                            border   = BorderStroke(1.dp, NovaPurple.copy(alpha = 0.4f))
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Ajouter des photos")
                        }
                    }
                }

                // ── Notes texte ────────────────────────────────────────────
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors   = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                        shape    = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("NOTES", style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, letterSpacing = 1.sp)
                            Spacer(Modifier.height(10.dp))

                            tache.notes.forEach { note ->
                                if (editingNoteId == note.id) {
                                    OutlinedTextField(
                                        value         = editingNoteText,
                                        onValueChange = { editingNoteText = it },
                                        modifier      = Modifier.fillMaxWidth(),
                                        shape         = RoundedCornerShape(10.dp),
                                        colors        = fieldColors,
                                        maxLines      = 5,
                                        trailingIcon  = {
                                            IconButton(onClick = {
                                                if (editingNoteText.isNotBlank()) viewModel.updateNoteTexte(note.id, editingNoteText)
                                                editingNoteId = null
                                            }) { Icon(Icons.Default.Check, null, tint = NovaPurple) }
                                        }
                                    )
                                } else {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        color    = Color.White.copy(alpha = 0.05f),
                                        shape    = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(note.contenu, style = MaterialTheme.typography.bodyMedium,
                                                color = Color.White.copy(alpha = 0.85f), modifier = Modifier.weight(1f))
                                            IconButton(onClick = { editingNoteId = note.id; editingNoteText = note.contenu },
                                                modifier = Modifier.size(22.dp)) {
                                                Icon(Icons.Default.Edit, null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(13.dp))
                                            }
                                            IconButton(onClick = { viewModel.deleteNoteTexte(note.id) },
                                                modifier = Modifier.size(22.dp)) {
                                                Icon(Icons.Default.Close, null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(13.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value         = newNoteText,
                                    onValueChange = { newNoteText = it },
                                    placeholder   = { Text("Ajouter une note…", color = Color.White.copy(alpha = 0.3f)) },
                                    modifier      = Modifier.weight(1f),
                                    shape         = RoundedCornerShape(12.dp),
                                    colors        = fieldColors,
                                    maxLines      = 3,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (newNoteText.isNotBlank()) { viewModel.addNoteTexte(newNoteText.trim()); newNoteText = "" }
                                    })
                                )
                                Spacer(Modifier.width(8.dp))
                                IconButton(
                                    onClick  = { if (newNoteText.isNotBlank()) { viewModel.addNoteTexte(newNoteText.trim()); newNoteText = "" } },
                                    modifier = Modifier.size(40.dp).clip(CircleShape).background(NovaPurple.copy(alpha = 0.8f))
                                ) {
                                    Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                // ── Liste à cocher ─────────────────────────────────────────
                item {
                    EditableChecklistSection(
                        items    = tache.listeChoix,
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
                        parentType = "TACHE",
                        onSave     = { path, nom, durationMs -> viewModel.addAudio(path, nom, durationMs) },
                        onDelete   = { viewModel.deleteAudio(it) }
                    )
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
            initialSelectedDateMillis = tache?.dateEcheance ?: System.currentTimeMillis()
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
}
