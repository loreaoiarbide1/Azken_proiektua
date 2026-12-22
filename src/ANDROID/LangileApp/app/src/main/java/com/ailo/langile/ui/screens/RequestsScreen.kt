package com.ailo.langile.ui.screens

import androidx.compose.runtime.Composable
import com.ailo.langile.ui.components.PlaceholderPage
import com.ailo.langile.ui.icons.AiloIcons

/**
 * Eskaerak kudeatzeko pantaila (Requests Screen - Placeholder).
 * Oporrak, egun libreak edo txanda aldaketak kudeatzeko atalaren diseinua erakusten du.
 *
 * @param onBackHome Hasierako pantailara itzultzeko nabigazio-ekintza.
 */
@Composable
fun RequestsScreen(onBackHome: () -> Unit) {
    PlaceholderPage(
        eyebrow = "NIRE ESKAERAK",
        title = "Kudeatu eskaerak",
        description = "Eskatu oporrak, egun libreak edo txanda aldaketak modu errazean.",
        icon = AiloIcons.Document,
        action = "Itzuli hasierara",
        onAction = onBackHome,
    )
}
