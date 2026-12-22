package com.ailo.langile.ui.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import com.ailo.langile.ui.icons.AiloIcons

enum class AppTab(val label: String, val icon: ImageVector) {
    Home("Hasiera", AiloIcons.Home),
    Schedule("Ordutegia", AiloIcons.Schedule),
    Hr("RRHH", AiloIcons.People),
    Requests("Eskaerak", AiloIcons.Document),
}
