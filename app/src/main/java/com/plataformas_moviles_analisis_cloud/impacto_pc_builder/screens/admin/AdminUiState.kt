package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.admin

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Pedido
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Usuario

data class AdminUiState(
    val tabSeleccionado: Int = 0,
    val isLoading: Boolean = false,
    val busqueda: String = "",
    val componentes: List<Componente> = emptyList(),
    val usuarios: List<Usuario> = emptyList(),
    val pedidos: List<Pedido> = emptyList()
)