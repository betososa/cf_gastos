package com.betososah.gastos.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Label
import androidx.compose.ui.graphics.vector.ImageVector

object Routes {
    const val DASHBOARD = "dashboard"
    const val HISTORY = "history"
    const val LABELS = "labels"
    const val ENTRY = "entry"
    const val STATS = "stats"
}

/** Pantallas base 1, 2 y 5: navegadas por el Bottom Navigation Bar. */
enum class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    DASHBOARD(Routes.DASHBOARD, "Tablero", Icons.Filled.Dashboard),
    HISTORY(Routes.HISTORY, "Historial", Icons.Filled.History),
    LABELS(Routes.LABELS, "Etiquetas", Icons.Filled.Label)
}
