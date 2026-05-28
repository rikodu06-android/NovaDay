package com.novaday.app.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaday.app.domain.model.ListeChoixItem
import com.novaday.app.presentation.theme.NovaPurple
import com.novaday.app.presentation.theme.NovaWhiteAlpha15
import com.novaday.app.presentation.theme.NovaWhiteAlpha60

/**
 * Section liste à cocher réutilisable aux 3 niveaux.
 * Supporte : cocher/décocher, ajouter, modifier le texte, supprimer.
 */
@Composable
fun EditableChecklistSection(
    items        : List<ListeChoixItem>,
    onToggle     : (Long, Boolean) -> Unit,
    onAdd        : (String) -> Unit,
    onEdit       : (Long, String) -> Unit,
    onDelete     : (Long) -> Unit,
    modifier     : Modifier = Modifier
) {
    var newItemText  by remember { mutableStateOf("") }
    var editingId    by remember { mutableStateOf<Long?>(null) }
    var editingText  by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
        shape    = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // ── En-tête ────────────────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "☑",
                        fontSize = 16.sp,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text(
                        "LISTE À COCHER",
                        style         = MaterialTheme.typography.labelSmall,
                        color         = Color.White.copy(alpha = 0.5f),
                        fontSize      = 10.sp,
                        letterSpacing = 1.sp
                    )
                }
                val doneCount = items.count { it.coche }
                if (items.isNotEmpty()) {
                    Text(
                        "$doneCount/${items.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // ── Items existants ────────────────────────────────────────────
            items.forEach { item ->
                AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
                    if (editingId == item.id) {
                        // Mode édition d'un item
                        Row(
                            modifier          = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value         = editingText,
                                onValueChange = { editingText = it },
                                modifier      = Modifier
                                    .weight(1f)
                                    .focusRequester(focusRequester),
                                singleLine    = true,
                                shape         = RoundedCornerShape(10.dp),
                                colors        = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor     = Color.White,
                                    unfocusedTextColor   = Color.White,
                                    focusedBorderColor   = NovaPurple,
                                    unfocusedBorderColor = NovaWhiteAlpha15,
                                    cursorColor          = NovaPurple
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = {
                                    if (editingText.isNotBlank()) {
                                        onEdit(item.id, editingText)
                                    }
                                    editingId = null
                                })
                            )
                            LaunchedEffect(editingId) { focusRequester.requestFocus() }
                            IconButton(onClick = {
                                if (editingText.isNotBlank()) onEdit(item.id, editingText)
                                editingId = null
                            }) {
                                Icon(Icons.Default.Check, null, tint = NovaPurple, modifier = Modifier.size(18.dp))
                            }
                        }
                    } else {
                        // Mode affichage normal
                        Row(
                            modifier          = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked        = item.coche,
                                onCheckedChange = { onToggle(item.id, it) },
                                colors          = CheckboxDefaults.colors(
                                    checkedColor          = NovaPurple,
                                    uncheckedColor        = NovaWhiteAlpha60,
                                    checkmarkColor        = Color.White
                                ),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text  = item.libelle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (item.coche) Color.White.copy(alpha = 0.4f)
                                else Color.White.copy(alpha = 0.9f),
                                textDecoration = if (item.coche) TextDecoration.LineThrough
                                else TextDecoration.None,
                                modifier = Modifier.weight(1f)
                            )
                            // Bouton modifier
                            IconButton(
                                onClick  = { editingId = item.id; editingText = item.libelle },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    null,
                                    tint     = Color.White.copy(alpha = 0.3f),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            // Bouton supprimer
                            IconButton(
                                onClick  = { onDelete(item.id) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    null,
                                    tint     = Color.White.copy(alpha = 0.3f),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (items.isEmpty()) {
                Text(
                    "Aucun item — ajoute en dessous",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = NovaWhiteAlpha15)
            Spacer(Modifier.height(8.dp))

            // ── Ajouter un item ────────────────────────────────────────────
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value         = newItemText,
                    onValueChange = { newItemText = it },
                    placeholder   = { Text("Nouvel item…", color = Color.White.copy(alpha = 0.3f)) },
                    modifier      = Modifier.weight(1f),
                    singleLine    = true,
                    shape         = RoundedCornerShape(12.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedTextColor     = Color.White,
                        unfocusedTextColor   = Color.White,
                        focusedBorderColor   = NovaPurple,
                        unfocusedBorderColor = NovaWhiteAlpha15,
                        cursorColor          = NovaPurple
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        if (newItemText.isNotBlank()) {
                            onAdd(newItemText.trim())
                            newItemText = ""
                        }
                    })
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick  = {
                        if (newItemText.isNotBlank()) {
                            onAdd(newItemText.trim())
                            newItemText = ""
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(NovaPurple.copy(alpha = 0.8f))
                ) {
                    Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
