package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.catalogo

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente

data class CatalogoUiState(
    val componentes: List<Componente> = emptyList(),
    val busqueda: String = "",
    val categoriaActiva: String = "TODAS",
    val soloCompatibles: Boolean = false,
    val isLoading: Boolean = false
)