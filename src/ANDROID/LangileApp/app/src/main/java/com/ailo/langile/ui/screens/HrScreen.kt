package com.ailo.langile.ui.screens

import androidx.compose.runtime.Composable
import com.ailo.langile.ui.components.PlaceholderPage
import com.ailo.langile.ui.icons.AiloIcons

/**
 * Giza Baliabideak / Langilearen gunea pantaila (HR Screen - Placeholder).
 * Dokumentuak, nominak eta enpresako berriak kontsultatzeko atala.
 *
 * @param onBackHome Hasierako pantailara itzultzeko nabigazio-ekintza.
 */
@Composable
fun HrScreen(onBackHome: () -> Unit) {
    PlaceholderPage(
        eyebrow = "GIZA BALIABIDEAK",
        title = "Langilearen gunea",
        description = "Zure dokumentuak, nominak eta enpresako berriak leku berean.",
        icon = AiloIcons.People,
        action = "Itzuli hasierara",
        onAction = onBackHome,
    )
}
