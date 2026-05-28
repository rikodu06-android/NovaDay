package com.novaday.app.presentation.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaday.app.domain.model.Categorie
import com.novaday.app.domain.model.Statut
import com.novaday.app.domain.model.Urgence
import com.novaday.app.domain.repository.CreateNoteParams
import com.novaday.app.presentation.theme.*
import java.text.SimpleDateFormat
import java.util.*

enum class CreateLevel { PROJET, OBJECTIF, TACHE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalCreateSheet(
    level           : CreateLevel,
    categories      : List<Categorie>,
    lockedCategorie : Categorie? = null,
    parentTitre     : String? = null,    // ← AJOUTER
    onDismiss       : () -> Unit,
    onCreate        : (params: CreateNoteParams, photoUris: List<Uri>) -> Unit
) {
    val focusManager = LocalFocusManager.current

    // ── États communs ─────────────────────────────────────────────────────────
    var titre by remember { mutableStateOf(parentTitre ?: "") }  // ← pré-rempli
    var description    by remember { mutableStateOf("") }
    var urgence        by remember { mutableStateOf(Urgence.FAIBLE) }
    var statut         by remember { mutableStateOf(Statut.DEBUT) }
    var selectedCatId  by remember { mutableStateOf(lockedCategorie?.id) }
    var showDatePicker by remember { mutableStateOf(false) }
    var dateEcheance   by remember { mutableStateOf<Long?>(null) }
    var photoUris      by remember { mutableStateOf<List<Uri>>(emptyList()) }

    // ── États spécifiques Objectif ────────────────────────────────────────────
    var valeurNumerique by remember { mutableStateOf("") }
    var uniteNumerique  by remember { mutableStateOf("") }

    // ── États spécifiques Tâche ───────────────────────────────────────────────
    var checklistItems by remember { mutableStateOf<List<String>>(emptyList()) }
    var newItemText    by remember { mutableStateOf("") }

    val photoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris -> photoUris = photoUris + uris }

    val levelLabel = when (level) {
        CreateLevel.PROJET   -> "Projet"
        CreateLevel.OBJECTIF -> "Objectif"
        CreateLevel.TACHE    -> "Tâche"
    }
    val levelIcon: ImageVector = when (level) {
        CreateLevel.PROJET   -> Icons.Default.FolderOpen
        CreateLevel.OBJECTIF -> Icons.Default.TrackChanges
        CreateLevel.TACHE    -> Icons.Default.CheckCircleOutline
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor     = Color.White,
        unfocusedTextColor   = Color.White,
        focusedLabelColor    = NovaPurple,
        unfocusedLabelColor  = NovaWhiteAlpha60,
        focusedBorderColor   = NovaPurple,
        unfocusedBorderColor = NovaWhiteAlpha30,
        cursorColor          = NovaPurple
    )

    // Validation — tâche doit avoir au moins 1 item checklist
    val isValid = titre.isNotBlank() && when (level) {
        CreateLevel.TACHE -> checklistItems.isNotEmpty()
        else              -> true
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState       = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor   = NovaSurface,
        shape            = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .navigationBarsPadding()
        ) {

            // ── En-tête ───────────────────────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(levelIcon, null, tint = NovaPurple, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "Nouveau $levelLabel",
                    style      = MaterialTheme.typography.titleLarge,
                    color      = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(20.dp))

            // ── Titre ─────────────────────────────────────────────────────────
            OutlinedTextField(
                value         = titre,
                onValueChange = { titre = it },
                label         = { Text("Titre *") },
                modifier      = Modifier.fillMaxWidth(),
                shape         = RoundedCornerShape(12.dp),
                colors        = fieldColors,
                singleLine    = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            Spacer(Modifier.height(10.dp))

            // ── Description (Projet + Objectif seulement) ─────────────────────
            if (level != CreateLevel.TACHE) {
                OutlinedTextField(
                    value         = description,
                    onValueChange = { description = it },
                    label         = { Text("Description") },
                    modifier      = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    shape         = RoundedCornerShape(12.dp),
                    colors        = fieldColors,
                    maxLines      = 3
                )
                Spacer(Modifier.height(16.dp))
            } else {
                // Tâche — description courte 1 ligne
                OutlinedTextField(
                    value         = description,
                    onValueChange = { description = it },
                    label         = { Text("Note courte (optionnel)") },
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = RoundedCornerShape(12.dp),
                    colors        = fieldColors,
                    singleLine    = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
                Spacer(Modifier.height(16.dp))
            }

            // ── Urgence ───────────────────────────────────────────────────────
            SectionLabel("Urgence")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Urgence.entries.forEach { u ->
                    FilterChip(
                        selected = urgence == u,
                        onClick  = { urgence = u },
                        label    = { Text(u.label, style = MaterialTheme.typography.labelMedium) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = u.color.copy(alpha = 0.25f),
                            selectedLabelColor     = u.color,
                            containerColor         = NovaWhiteAlpha15,
                            labelColor             = NovaWhiteAlpha60
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled             = true,
                            selected            = urgence == u,
                            selectedBorderColor = u.color,
                            borderColor         = Color.Transparent
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Statut ────────────────────────────────────────────────────────
            SectionLabel("État initial")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Statut.entries.forEach { s ->
                    FilterChip(
                        selected = statut == s,
                        onClick  = { statut = s },
                        label    = {
                            Text(
                                "${s.emoji} ${s.label}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = s.color.copy(alpha = 0.25f),
                            selectedLabelColor     = s.color,
                            containerColor         = NovaWhiteAlpha15,
                            labelColor             = NovaWhiteAlpha60
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled             = true,
                            selected            = statut == s,
                            selectedBorderColor = s.color,
                            borderColor         = Color.Transparent
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Catégorie ─────────────────────────────────────────────────────
            SectionLabel("Catégorie")
            if (lockedCategorie != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(parseColor(lockedCategorie.couleurHex).copy(alpha = 0.15f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${lockedCategorie.emoji} ${lockedCategorie.nom}",
                        style      = MaterialTheme.typography.bodyMedium,
                        color      = parseColor(lockedCategorie.couleurHex),
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Lock,
                            null,
                            tint     = parseColor(lockedCategorie.couleurHex).copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "héritée",
                            style = MaterialTheme.typography.labelSmall,
                            color = parseColor(lockedCategorie.couleurHex).copy(alpha = 0.7f)
                        )
                    }
                }
            } else if (categories.isNotEmpty()) {
                Row(
                    modifier              = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val selected = selectedCatId == cat.id
                        val catColor = parseColor(cat.couleurHex)
                        FilterChip(
                            selected = selected,
                            onClick  = { selectedCatId = if (selected) null else cat.id },
                            label    = {
                                Text(
                                    "${cat.emoji} ${cat.nom}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = catColor.copy(alpha = 0.25f),
                                selectedLabelColor     = catColor,
                                containerColor         = NovaWhiteAlpha15,
                                labelColor             = NovaWhiteAlpha60
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled             = true,
                                selected            = selected,
                                selectedBorderColor = catColor,
                                borderColor         = Color.Transparent
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ══════════════════════════════════════════════════════════════════
            // ── Contenu spécifique par niveau ─────────────────────────────────
            // ══════════════════════════════════════════════════════════════════

            when (level) {

                // ── PROJET — Photos uniquement ────────────────────────────────
                CreateLevel.PROJET -> {
                    SectionLabel("Photos (optionnel)")
                    PhotoPickerRow(
                        photoUris = photoUris,
                        onLaunch  = { photoLauncher.launch("image/*") }
                    )
                }

                // ── OBJECTIF — Photos + Valeur numérique ──────────────────────
                CreateLevel.OBJECTIF -> {
                    SectionLabel("Photos (optionnel)")
                    PhotoPickerRow(
                        photoUris = photoUris,
                        onLaunch  = { photoLauncher.launch("image/*") }
                    )

                    Spacer(Modifier.height(16.dp))

                    SectionLabel("Valeur numérique (optionnel)")
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value         = valeurNumerique,
                            onValueChange = { valeurNumerique = it },
                            label         = { Text("Nombre") },
                            modifier      = Modifier.weight(1.2f),
                            shape         = RoundedCornerShape(12.dp),
                            colors        = fieldColors,
                            singleLine    = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction    = ImeAction.Next
                            )
                        )
                        OutlinedTextField(
                            value         = uniteNumerique,
                            onValueChange = { uniteNumerique = it },
                            label         = { Text("Unité") },
                            placeholder   = { Text("km, €, pts…", color = NovaWhiteAlpha60) },
                            modifier      = Modifier.weight(1f),
                            shape         = RoundedCornerShape(12.dp),
                            colors        = fieldColors,
                            singleLine    = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            )
                        )
                    }
                }

                // ── TÂCHE — Checklist obligatoire + Photos ────────────────────
                CreateLevel.TACHE -> {
                    SectionLabel("Cases à cocher *")
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(
                                width = 1.dp,
                                color = if (checklistItems.isNotEmpty()) NovaPurple.copy(alpha = 0.5f)
                                else Color(0xFFFF4757).copy(alpha = 0.3f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (checklistItems.isEmpty()) {
                            Text(
                                "⚠ Au moins un item requis",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFF4757).copy(alpha = 0.7f),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        } else {
                            checklistItems.forEachIndexed { index, libelle ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.04f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.CheckBoxOutlineBlank,
                                        null,
                                        tint     = NovaPurple.copy(alpha = 0.7f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text     = libelle,
                                        style    = MaterialTheme.typography.bodySmall,
                                        color    = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick  = {
                                            checklistItems = checklistItems
                                                .toMutableList()
                                                .also { it.removeAt(index) }
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            null,
                                            tint     = NovaWhiteAlpha60,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 6.dp),
                                color    = Color.White.copy(alpha = 0.08f)
                            )
                        }

                        // Champ ajout item
                        Row(
                            modifier          = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BasicTextField(
                                value         = newItemText,
                                onValueChange = { newItemText = it },
                                modifier      = Modifier.weight(1f),
                                textStyle     = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = {
                                    if (newItemText.isNotBlank()) {
                                        checklistItems = checklistItems + newItemText.trim()
                                        newItemText = ""
                                    }
                                }),
                                decorationBox = { inner ->
                                    Box {
                                        if (newItemText.isEmpty()) {
                                            Text(
                                                "Ajouter une action…",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = NovaWhiteAlpha60.copy(alpha = 0.5f)
                                            )
                                        }
                                        inner()
                                    }
                                }
                            )
                            IconButton(
                                onClick = {
                                    if (newItemText.isNotBlank()) {
                                        checklistItems = checklistItems + newItemText.trim()
                                        newItemText = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (newItemText.isNotBlank()) NovaPurple
                                        else NovaPurple.copy(alpha = 0.3f)
                                    )
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    null,
                                    tint     = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    SectionLabel("Photos (optionnel)")
                    PhotoPickerRow(
                        photoUris = photoUris,
                        onLaunch  = { photoLauncher.launch("image/*") }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Échéance ──────────────────────────────────────────────────────
            SectionLabel("Échéance (optionnel)")
            AssistChip(
                onClick = { showDatePicker = true },
                label   = {
                    Text(
                        if (dateEcheance != null)
                            "📅 ${SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH).format(Date(dateEcheance!!))}"
                        else "📅 Choisir une date",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (dateEcheance != null) NovaPurple else NovaWhiteAlpha60
                    )
                },
                colors = AssistChipDefaults.assistChipColors(containerColor = NovaWhiteAlpha15),
                border = AssistChipDefaults.assistChipBorder(
                    enabled     = true,
                    borderColor = if (dateEcheance != null) NovaPurple.copy(0.5f)
                    else Color.Transparent
                )
            )

            Spacer(Modifier.height(24.dp))

            // ── Bouton Créer ──────────────────────────────────────────────────
            Button(
                onClick = {
                    if (isValid) {
                        onCreate(
                            CreateNoteParams(
                                titre           = titre.trim(),
                                description     = description.trim(),
                                urgence         = urgence.name,
                                statut          = statut.name,
                                categorieId     = lockedCategorie?.id ?: selectedCatId,
                                dateEcheance    = dateEcheance,
                                couleurIndex    = (0 until 8).random(),
                                listeChoixItems = checklistItems,
                                valeurNumerique = valeurNumerique.toDoubleOrNull(),
                               // uniteNumerique  = uniteNumerique.trim().ifBlank { null }
                            ),
                            photoUris
                        )
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled  = isValid,
                colors   = ButtonDefaults.buttonColors(
                    containerColor         = NovaPurple,
                    disabledContainerColor = NovaPurple.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (level == CreateLevel.TACHE && checklistItems.isEmpty())
                        "Ajoute au moins un item"
                    else "Créer le $levelLabel",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }

    // ── DatePicker ────────────────────────────────────────────────────────────
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateEcheance ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateEcheance = datePickerState.selectedDateMillis
                    showDatePicker = false
                }) { Text("OK", color = NovaPurple) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Annuler", color = NovaWhiteAlpha60)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = NovaSurface)
        ) {
            DatePicker(
                state  = datePickerState,
                colors = DatePickerDefaults.colors(containerColor = NovaSurface)
            )
        }
    }
}

// ── Composable photo picker réutilisable ──────────────────────────────────────

@Composable
private fun PhotoPickerRow(
    photoUris: List<Uri>,
    onLaunch : () -> Unit
) {
    AssistChip(
        onClick = onLaunch,
        label   = {
            Text(
                if (photoUris.isEmpty()) "📷 Ajouter des photos"
                else "📷 ${photoUris.size} photo${if (photoUris.size > 1) "s" else ""} sélectionnée${if (photoUris.size > 1) "s" else ""}",
                style = MaterialTheme.typography.labelSmall,
                color = if (photoUris.isNotEmpty()) Color(0xFF43E97B) else NovaWhiteAlpha60
            )
        },
        colors = AssistChipDefaults.assistChipColors(containerColor = NovaWhiteAlpha15),
        border = AssistChipDefaults.assistChipBorder(
            enabled     = true,
            borderColor = if (photoUris.isNotEmpty()) Color(0xFF43E97B).copy(0.5f)
            else Color.Transparent
        )
    )
}

// ── SectionLabel ──────────────────────────────────────────────────────────────

@Composable
fun SectionLabel(text: String) {
    Text(
        text       = text.uppercase(),
        style      = MaterialTheme.typography.labelSmall,
        color      = NovaWhiteAlpha60,
        fontWeight = FontWeight.Bold,
        modifier   = Modifier.padding(bottom = 6.dp)
    )
}