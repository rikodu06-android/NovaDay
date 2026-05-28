package com.novaday.app.presentation.edit

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.novaday.app.domain.model.Statut
import com.novaday.app.domain.model.Urgence
import com.novaday.app.presentation.theme.*

// ─── Couleurs sémantiques ────────────────────────────────────────────────────

private val statutColors = mapOf(
    Statut.DEBUT     to Color(0xFF7C6AF7),
    Statut.EN_COURS  to Color(0xFF4EAAF0),
    Statut.COINCE    to Color(0xFFF0A84E),
    Statut.FIN       to Color(0xFF4EF0A0)
)

private val urgenceColors = mapOf(
    Urgence.FAIBLE    to Color(0xFF4EF0A0),
    Urgence.IMPORTANT to Color(0xFFF0D44E),
    Urgence.CRITIQUE  to Color(0xFFF04E4E)
)

// ─── Entry Point ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalEditSheet(
    itemLevel: ItemLevel,
    itemId: Long,
    onDismiss: () -> Unit,
    onCreateSubItem: (parentId: Long) -> Unit,
    viewModel: EditSheetViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(itemId) {
        viewModel.loadItem(itemLevel, itemId)
    }

    // Dismiss si sauvegardé / supprimé / archivé
    LaunchedEffect(state.isDismissed) {
        if (state.isDismissed) onDismiss()
    }

    // Événement navigation vers création sous-élément
    LaunchedEffect(Unit) {
        viewModel.createSubItemEvent.collect { parentId ->
            onCreateSubItem(parentId)
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1A1A2E),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
            )
        }
    ) {
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF7C6AF7))
            }
        } else {
            EditSheetContent(
                state = state,
                onEvent = viewModel::onEvent
            )
        }

        // Dialog confirmation suppression
        if (state.showDeleteConfirm) {
            DeleteConfirmDialog(
                itemLevel = state.itemLevel,
                onConfirm = { viewModel.onEvent(EditSheetEvent.ConfirmDelete) },
                onCancel = { viewModel.onEvent(EditSheetEvent.CancelDelete) }
            )
        }
    }
}

// ─── Contenu principal ───────────────────────────────────────────────────────

@Composable
private fun EditSheetContent(
    state: EditSheetState,
    onEvent: (EditSheetEvent) -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // En-tête niveau
        SheetHeader(level = state.itemLevel)

        // Titre
        TitreField(
            value = state.titre,
            onChange = { onEvent(EditSheetEvent.TitreChanged(it)) }
        )

        // Statut
        StatutSelector(
            current = state.statut,
            onSelect = { onEvent(EditSheetEvent.StatutChanged(it)) }
        )

        // Urgence
        UrgenceSelector(
            current = state.urgence,
            onSelect = { onEvent(EditSheetEvent.UrgenceChanged(it)) }
        )

        // Toggle type de contenu
        ContentTypeToggle(
            current = state.contentType,
            onSelect = { onEvent(EditSheetEvent.ContentTypeChanged(it)) }
        )

        // Section contenu dynamique
        AnimatedContent(
            targetState = state.contentType,
            transitionSpec = {
                fadeIn() + slideInHorizontally() togetherWith
                        fadeOut() + slideOutHorizontally()
            },
            label = "content_section"
        ) { type ->
            when (type) {
                ContentType.TEXT -> TextSection(
                    value = state.texte,
                    onChange = { onEvent(EditSheetEvent.TexteChanged(it)) }
                )
                ContentType.PHOTOS -> PhotoSection(
                    photos = state.photos,
                    onAdd = { onEvent(EditSheetEvent.PhotoAdded(it)) },
                    onRemove = { onEvent(EditSheetEvent.PhotoRemoved(it)) }
                )
                ContentType.CHECKLIST -> ChecklistSection(
                    items = state.checklist,
                    newItemText = state.newChecklistText,
                    onNewTextChange = { onEvent(EditSheetEvent.NewChecklistTextChanged(it)) },
                    onAdd = { onEvent(EditSheetEvent.ChecklistItemAdded(it)) },
                    onToggle = { onEvent(EditSheetEvent.ChecklistItemToggled(it)) },
                    onRemove = { onEvent(EditSheetEvent.ChecklistItemRemoved(it)) }
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // Bouton créer sous-élément (seulement Projet et Objectif)
        if (state.itemLevel != ItemLevel.TACHE) {
            CreateSubItemButton(
                parentLevel = state.itemLevel,
                onClick = { onEvent(EditSheetEvent.CreateSubItem) }
            )
        }

        // Actions finales
        ActionRow(
            onSave = { onEvent(EditSheetEvent.Save) },
            onArchive = { onEvent(EditSheetEvent.Archive) },
            onDelete = { onEvent(EditSheetEvent.RequestDelete) }
        )
    }
}

// ─── En-tête ─────────────────────────────────────────────────────────────────

@Composable
private fun SheetHeader(level: ItemLevel) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(level.emoji, fontSize = 20.sp)
        Text(
            text = "Modifier ${level.label}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.weight(1f))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF7C6AF7).copy(alpha = 0.2f)
        ) {
            Text(
                text = level.label,
                color = Color(0xFF7C6AF7),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

// ─── Titre ───────────────────────────────────────────────────────────────────

@Composable
private fun TitreField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text("Titre", color = Color.White.copy(alpha = 0.5f)) },
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF7C6AF7),
            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = Color(0xFF7C6AF7)
        ),
        shape = RoundedCornerShape(12.dp),
        singleLine = true
    )
}

// ─── Statut ──────────────────────────────────────────────────────────────────

@Composable
private fun StatutSelector(current: Statut, onSelect: (Statut) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel("Statut")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Statut.entries.forEach { statut ->
                val isSelected = statut == current
                val color = statutColors[statut] ?: Color.Gray
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(statut) },
                    label = {
                        Text(
                            text = statut.displayName,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = color.copy(alpha = 0.25f),
                        selectedLabelColor = color,
                        containerColor = Color.White.copy(alpha = 0.06f),
                        labelColor = Color.White.copy(alpha = 0.6f)
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        selectedBorderColor = color.copy(alpha = 0.6f),
                        borderColor = Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ─── Urgence ─────────────────────────────────────────────────────────────────

@Composable
private fun UrgenceSelector(current: Urgence, onSelect: (Urgence) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel("Urgence")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Urgence.entries.forEach { urgence ->
                val isSelected = urgence == current
                val color = urgenceColors[urgence] ?: Color.Gray
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(urgence) },
                    label = {
                        Text(
                            text = urgence.displayName,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = color.copy(alpha = 0.2f),
                        selectedLabelColor = color,
                        containerColor = Color.White.copy(alpha = 0.06f),
                        labelColor = Color.White.copy(alpha = 0.6f)
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        selectedBorderColor = color.copy(alpha = 0.6f),
                        borderColor = Color.Transparent
                    )
                )
            }
        }
    }
}

// ─── Toggle type contenu ─────────────────────────────────────────────────────

@Composable
private fun ContentTypeToggle(
    current: ContentType,
    onSelect: (ContentType) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ContentType.entries.forEach { type ->
            val isSelected = type == current
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) Color(0xFF7C6AF7).copy(alpha = 0.3f)
                        else Color.Transparent
                    )
                    .clickable { onSelect(type) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(type.icon, fontSize = 14.sp)
                    Text(
                        text = type.label,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.5f),
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// ─── Section Texte ───────────────────────────────────────────────────────────

@Composable
private fun TextSection(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text("Note", color = Color.White.copy(alpha = 0.5f)) },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF7C6AF7),
            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = Color(0xFF7C6AF7)
        ),
        shape = RoundedCornerShape(12.dp),
        maxLines = 8
    )
}

// ─── Section Photos ──────────────────────────────────────────────────────────

@Composable
private fun PhotoSection(
    photos: List<Uri>,
    onAdd: (Uri) -> Unit,
    onRemove: (Uri) -> Unit
) {
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { onAdd(it) } }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel("Photos")

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            // Bouton ajout
            item {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(
                            1.dp,
                            Color(0xFF7C6AF7).copy(alpha = 0.4f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { galleryLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            tint = Color(0xFF7C6AF7),
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            "Ajouter",
                            fontSize = 10.sp,
                            color = Color(0xFF7C6AF7)
                        )
                    }
                }
            }

            items(photos) { uri ->
                Box(modifier = Modifier.size(90.dp)) {
                    AsyncImage(
                        model = uri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                    )
                    // Bouton suppression
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                            .clickable { onRemove(uri) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Supprimer",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

// ─── Section Checklist ───────────────────────────────────────────────────────

@Composable
private fun ChecklistSection(
    items: List<ChecklistItemUi>,
    newItemText: String,
    onNewTextChange: (String) -> Unit,
    onAdd: (String) -> Unit,
    onToggle: (Long) -> Unit,
    onRemove: (Long) -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel("Liste de choix")

        // Items existants
        items.forEach { item ->
            ChecklistRow(
                item = item,
                onToggle = { onToggle(item.id) },
                onRemove = { onRemove(item.id) }
            )
        }

        // Champ ajout nouveau
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = newItemText,
                onValueChange = onNewTextChange,
                placeholder = {
                    Text("Nouvel élément…", color = Color.White.copy(alpha = 0.3f))
                },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF7C6AF7),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color(0xFF7C6AF7)
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    onAdd(newItemText)
                    focusManager.clearFocus()
                })
            )
            IconButton(
                onClick = { onAdd(newItemText) },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF7C6AF7).copy(alpha = 0.2f))
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter", tint = Color(0xFF7C6AF7))
            }
        }
    }
}

@Composable
private fun ChecklistRow(
    item: ChecklistItemUi,
    onToggle: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Checkbox(
            checked = item.isChecked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFF7C6AF7),
                uncheckedColor = Color.White.copy(alpha = 0.4f),
                checkmarkColor = Color.White
            )
        )
        Text(
            text = item.text,
            color = if (item.isChecked) Color.White.copy(alpha = 0.4f) else Color.White,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp
        )
        IconButton(
            onClick = onRemove,
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.3f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// ─── Bouton sous-élément ─────────────────────────────────────────────────────

@Composable
private fun CreateSubItemButton(
    parentLevel: ItemLevel,
    onClick: () -> Unit
) {
    val childLabel = if (parentLevel == ItemLevel.PROJET) "Objectif" else "Tâche"
    val childEmoji = if (parentLevel == ItemLevel.PROJET) "⭐" else "✦"

    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, Color(0xFF7C6AF7).copy(alpha = 0.5f)),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = Color(0xFF7C6AF7)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text("$childEmoji  Ajouter un $childLabel", fontSize = 14.sp)
    }
}

// ─── Actions ─────────────────────────────────────────────────────────────────

@Composable
private fun ActionRow(
    onSave: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Archiver
        OutlinedButton(
            onClick = onArchive,
            modifier = Modifier.weight(1f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color.White.copy(alpha = 0.6f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Outlined.Archive, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Archiver", fontSize = 13.sp)
        }

        // Supprimer
        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.weight(1f),
            border = BorderStroke(1.dp, Color(0xFFF04E4E).copy(alpha = 0.4f)),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFF04E4E)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Outlined.DeleteOutline, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Supprimer", fontSize = 13.sp)
        }

        // Sauvegarder
        Button(
            onClick = onSave,
            modifier = Modifier.weight(1.5f),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF7C6AF7)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Sauver", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ─── Dialog suppression ──────────────────────────────────────────────────────

@Composable
private fun DeleteConfirmDialog(
    itemLevel: ItemLevel,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = Color(0xFF1E1E35),
        title = {
            Text(
                "Supprimer ce ${itemLevel.label} ?",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                "Cette action est irréversible. Tous les sous-éléments seront également supprimés.",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF04E4E))
            ) {
                Text("Supprimer", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Annuler", color = Color.White.copy(alpha = 0.6f))
            }
        }
    )
}

// ─── Utilitaire ──────────────────────────────────────────────────────────────

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.5f),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp
    )
}

// Extensions display names (à adapter selon tes enums existants)
private val Statut.displayName get() = when (this) {
    Statut.DEBUT    -> "Début"
    Statut.EN_COURS -> "En cours"
    Statut.COINCE   -> "Coincé"
    Statut.FIN      -> "Fin"
}

private val Urgence.displayName get() = when (this) {
    Urgence.FAIBLE    -> "Faible"
    Urgence.IMPORTANT -> "Important"
    Urgence.CRITIQUE  -> "Critique"
}