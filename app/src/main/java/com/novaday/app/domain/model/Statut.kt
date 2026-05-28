package com.novaday.app.domain.model

import androidx.compose.ui.graphics.Color

enum class Statut(val label: String, val color: Color, val emoji: String) {
    DEBUT(    "Début",    Color(0xFF7B61FF), "🚀"),
    EN_COURS( "En cours", Color(0xFF4FACFE), "⚡"),
    COINCE(   "Coincé",   Color(0xFFFF4757), "🔴"),
    FIN(      "Fin",      Color(0xFF43E97B), "✅")
}

fun String.toStatut(): Statut = try {
    Statut.valueOf(this)
} catch (e: IllegalArgumentException) {
    Statut.DEBUT
}

/**
 * Statut → valeur de progression 0.0..1.0
 * C'est cette valeur qui pilote TOUTES les jauges — les cases à cocher
 * n'influencent plus le % de progression.
 */
fun Statut.toProgression(): Float = when (this) {
    Statut.DEBUT    -> 0.00f
    Statut.EN_COURS -> 0.50f
    Statut.COINCE   -> 0.25f
    Statut.FIN      -> 1.00f
}