package com.betososah.gastos.ui.common

import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val currency: NumberFormat = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
private val dayFmt = SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("es", "MX"))

fun Double.asMoney(): String = currency.format(this)

fun Long.asDateTime(): String = dayFmt.format(Date(this))

/** Convierte un color hex (#RRGGBB) en un Color de Compose; gris si es inválido. */
fun parseHexColor(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (e: Exception) {
    Color(0xFF9E9E9E)
}
