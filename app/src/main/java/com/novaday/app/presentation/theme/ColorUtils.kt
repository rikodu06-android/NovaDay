package com.novaday.app.presentation.theme

import androidx.compose.ui.graphics.Color

/**
 * Parse une couleur hexadécimale (#RRGGBB ou #AARRGGBB) en Color Compose.
 * Fichier unique — importé depuis tous les modules qui en ont besoin.
 */
fun parseColor(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (e: Exception) {
    NovaPurple
}