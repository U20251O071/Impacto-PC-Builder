package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Fondo: Color
    @Composable get() = if (LocalTemaOscuro.current) Color(0xFF0F1115) else Color(0xFFF4F5F7)

val Blanco: Color
    @Composable get() = if (LocalTemaOscuro.current) Color(0xFF1C1F26) else Color(0xFFFFFFFF)

val Negro: Color
    @Composable get() = if (LocalTemaOscuro.current) Color(0xFFF3F4F6) else Color(0xFF111315)

val Gris: Color
    @Composable get() = if (LocalTemaOscuro.current) Color(0xFF9CA3AF) else Color(0xFF6B7280)