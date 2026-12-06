package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente

interface ComponenteRepository {
    suspend fun getComponentes(): Result<List<Componente>>
    suspend fun getComponenteById(id: String): Result<Componente>
}