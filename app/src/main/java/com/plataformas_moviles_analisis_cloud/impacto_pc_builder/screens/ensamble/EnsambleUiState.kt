package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.ensamble

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.CategoriaSlot

data class EnsambleUiState(
    val nombreEnsamble: String = "Mi PC Custom",
    val slots: Map<CategoriaSlot, Componente> = emptyMap(),
    val precioTotal: Double = 0.0,
    val consumoTotalWatts: Int = 0,
    val tieneConflictos: Boolean = false,
    val isSaving: Boolean = false
)