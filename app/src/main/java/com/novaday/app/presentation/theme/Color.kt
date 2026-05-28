package com.novaday.app.presentation.theme

import androidx.compose.ui.graphics.Color

// ── Palette des gradients de fond selon la progression ──────────────────────

/**
 * Renvoie 3 couleurs pour le dégradé vertical du fond, selon la progression.
 * 0%   → Espace profond (bleu nuit / indigo / violet)
 * 25%  → Transition violet / mauve
 * 50%  → Coucher de soleil (bordeaux / orange)
 * 75%+ → Succès (vert émeraude vivant)
 */
fun progressGradientColors(progress: Float): List<Color> = when {
    progress < 0.25f -> listOf(
        Color(0xFF050514),
        Color(0xFF0E0B2E),
        Color(0xFF1E1056)
    )
    progress < 0.5f -> listOf(
        Color(0xFF0E0B2E),
        Color(0xFF3B1470),
        Color(0xFF6A2FBD)
    )
    progress < 0.75f -> listOf(
        Color(0xFF2D0E50),
        Color(0xFF8B2A1A),
        Color(0xFFD4521A)
    )
    else -> listOf(
        Color(0xFF062018),
        Color(0xFF0D5E32),
        Color(0xFF1AB858)
    )
}

/** Couleur d'accent principale selon la progression */
fun progressAccentColor(progress: Float): Color = when {
    progress < 0.25f -> Color(0xFF7B61FF)
    progress < 0.5f  -> Color(0xFFBB6BD9)
    progress < 0.75f -> Color(0xFFFF7A35)
    else             -> Color(0xFF3DCC5A)
}

/** Texte de statut selon progression */
fun progressLabel(progress: Float): String = when {
    progress == 0f   -> "Pas encore commencé"
    progress < 0.25f -> "Les étoiles s'alignent…"
    progress < 0.5f  -> "La constellation se forme"
    progress < 0.75f -> "L'univers prend vie"
    progress < 1f    -> "Presque là !"
    else             -> "Constellation complète ✦"
}

// ── Gradients des cartes projets (8 palettes) ───────────────────────────────

val projectCardGradients: List<List<Color>> = listOf(
    listOf(Color(0xFF667EEA), Color(0xFF764BA2)),   // 0 Violet cosmique
    listOf(Color(0xFFF093FB), Color(0xFFF5576C)),   // 1 Nébuleuse rose
    listOf(Color(0xFF4FACFE), Color(0xFF00F2FE)),   // 2 Océan céleste
    listOf(Color(0xFF43E97B), Color(0xFF38F9D7)),   // 3 Aurora boréale
    listOf(Color(0xFFFDA085), Color(0xFFF6D365)),   // 4 Soleil couchant
    listOf(Color(0xFF30CFD0), Color(0xFF330867)),   // 5 Éclipse turquoise
    listOf(Color(0xFFA18CD1), Color(0xFFFBC2EB)),   // 6 Galaxie lavande
    listOf(Color(0xFF0BA360), Color(0xFF3CBA92))    // 7 Forêt d'émeraude
)

// ── Couleurs sémantiques ─────────────────────────────────────────────────────

val NovaPurple       = Color(0xFF7B61FF)
val NovaWhite        = Color(0xFFFFFFFF)
val NovaWhiteAlpha60 = Color(0x99FFFFFF)
val NovaWhiteAlpha30 = Color(0x4DFFFFFF)
val NovaWhiteAlpha15 = Color(0x26FFFFFF)
val NovaSurface      = Color(0xFF1A1A3E)
val NovaSurfaceAlt   = Color(0xFF12122A)