package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import java.util.Locale

const val TIPO_CAMBIO_USD_PEN = 3.60

val LocalMoneda = compositionLocalOf { "USD" }
val LocalTemaOscuro = compositionLocalOf { false }

fun String?.esMonedaSoles(): Boolean {
    if (this.isNullOrBlank()) return false
    return equals("PEN", ignoreCase = true) ||
            contains("Sol", ignoreCase = true) ||
            this == "S/"
}

fun Double.convertirPrecio(moneda: String?): Double {
    return if (moneda.esMonedaSoles()) this * TIPO_CAMBIO_USD_PEN else this
}

fun Double.formatearMoneda(moneda: String?): String {
    val monto = convertirPrecio(moneda)
    val simbolo = if (moneda.esMonedaSoles()) "S/ " else "$"
    return "$simbolo${String.format(Locale.US, "%.2f", monto)}"
}

@Composable
fun Double.enMonedaActual(): String {
    return formatearMoneda(LocalMoneda.current)
}