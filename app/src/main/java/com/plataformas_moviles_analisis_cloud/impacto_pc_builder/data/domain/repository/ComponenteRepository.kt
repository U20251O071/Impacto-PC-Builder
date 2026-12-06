package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente

interface ComponenteRepository {
    suspend fun getComponentes(): Result<List<Componente>>
    suspend fun crearComponente(componente: Componente): Result<Componente>
    suspend fun actualizarComponente(id: String, componente: Componente): Result<Componente>
    suspend fun eliminarComponente(id: String): Result<Unit>
}