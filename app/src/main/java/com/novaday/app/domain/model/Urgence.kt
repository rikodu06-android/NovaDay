package com.novaday.app.domain.model

import androidx.compose.ui.graphics.Color

enum class Urgence(val label: String, val color: Color) {
    FAIBLE(    "Faible",    Color(0xFF43E97B)),
    IMPORTANT( "Important", Color(0xFFFFB347)),
    CRITIQUE(  "Critique",  Color(0xFFFF4757))
}

fun String.toUrgence(): Urgence = try {
    Urgence.valueOf(this)
} catch (e: IllegalArgumentException) {
    Urgence.FAIBLE
}