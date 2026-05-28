package com.novaday.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.novaday.app.domain.model.Statut
import com.novaday.app.domain.model.toProgression
import com.novaday.app.presentation.theme.NovaWhiteAlpha15
import com.novaday.app.presentation.theme.NovaWhiteAlpha60

/**
 * Composant inline pour changer le statut d'une note directement depuis
 * n'importe quel écran (Projet / Objectif / Tâche).
 * Le changement déclenche immédiatement la mise à jour du % en cascade.
 */
@Composable
fun StatutSelector(
    currentStatut: Statut,
    onStatutChange: (Statut) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        // Bouton d'affichage du statut actuel
        OutlinedButton(
            onClick = { expanded = true },
            shape   = RoundedCornerShape(10.dp),
            colors  = ButtonDefaults.outlinedButtonColors(
                containerColor = currentStatut.color.copy(alpha = 0.15f),
                contentColor   = currentStatut.color
            ),
            border  = ButtonDefaults.outlinedButtonBorder.copy(
                // pas de bord visible — la couleur de fond suffit
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                "${currentStatut.emoji} ${currentStatut.label}",
                style      = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color      = currentStatut.color
            )
            Spacer(Modifier.width(4.dp))
            Text("▾", color = currentStatut.color.copy(alpha = 0.7f))
        }

        // Dropdown des statuts disponibles
        DropdownMenu(
            expanded        = expanded,
            onDismissRequest = { expanded = false },
            modifier        = Modifier.background(
                color = androidx.compose.ui.graphics.Color(0xFF1A1A3E)
            )
        ) {
            Text(
                "Changer l'état",
                style    = MaterialTheme.typography.labelSmall,
                color    = NovaWhiteAlpha60,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            HorizontalDivider(color = NovaWhiteAlpha15)

            Statut.entries.forEach { statut ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment   = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(statut.emoji)
                            Column {
                                Text(
                                    statut.label,
                                    style      = MaterialTheme.typography.bodyMedium,
                                    color      = if (statut == currentStatut) statut.color else Color.White,
                                    fontWeight = if (statut == currentStatut) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    "${(statut.toProgression() * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statut.color
                                )
                            }
                        }
                    },
                    onClick = {
                        onStatutChange(statut)
                        expanded = false
                    },
                    modifier = Modifier.background(
                        if (statut == currentStatut) statut.color.copy(alpha = 0.1f)
                        else Color.Transparent
                    )
                )
            }
        }
    }
}

// Import nécessaire pour le background dans DropdownMenu

/*@Composable
private fun Modifier.background(color: androidx.compose.ui.graphics.Color) =
    this.then(androidx.compose.ui.Modifier.background(color))
 */