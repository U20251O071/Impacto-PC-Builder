package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.home

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Ensamble

data class HomeUiState(
    val nombreUsuario: String = "Victor",
    val busqueda: String = "",
    val misEnsambles: List<Ensamble> = emptyList(),
    val ensamblesComunidad: List<Ensamble> = emptyList(),
    val isLoading: Boolean = false
)