package com.novaday.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.novaday.app.domain.model.Media
import java.io.File

/**
 * Carousel horizontal de miniatures photo.
 * Chaque vignette affiche un bouton ✕ pour supprimer la photo.
 *
 * @param medias    Liste des médias de type PHOTO à afficher
 * @param onDelete  Callback appelé avec l'id du média à supprimer
 */
@Composable
fun PhotoCarousel(
    medias: List<Media>,
    onDelete: (mediaId: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val photos = medias.filter { it.type.name == "PHOTO" && File(it.path).exists() }
    if (photos.isEmpty()) return

    LazyRow(
        modifier            = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding      = PaddingValues(horizontal = 0.dp)
    ) {
        items(photos, key = { it.id }) { media ->
            PhotoThumbnail(
                media    = media,
                onDelete = { onDelete(media.id) }
            )
        }
    }
}

@Composable
private fun PhotoThumbnail(
    media: Media,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(RoundedCornerShape(12.dp))
    ) {
        // Miniature
        AsyncImage(
            model              = File(media.path),
            contentDescription = "Photo",
            contentScale       = ContentScale.Crop,
            modifier           = Modifier.fillMaxSize()
        )

        // Bouton suppression (croix en haut à droite)
        IconButton(
            onClick  = { showDeleteDialog = true },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.6f))
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Supprimer",
                tint     = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }
    }

    // Dialog de confirmation
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title   = { Text("Supprimer la photo ?") },
            text    = { Text("Cette action est irréversible.") },
            confirmButton = {
                TextButton(onClick = { onDelete(); showDeleteDialog = false }) {
                    Text("Supprimer", color = Color(0xFFE53935))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Annuler") }
            }
        )
    }
}