package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Ensamble

interface EnsambleRepository {
    suspend fun getEnsambles(): Result<List<Ensamble>>
    suspend fun getEnsambleById(id: String): Result<Ensamble>
    suspend fun insertarEnsamble(ensamble: Ensamble): Result<Ensamble>
    suspend fun actualizarEnsamble(id: String, ensamble: Ensamble): Result<Ensamble>
    suspend fun eliminarEnsamble(id: String): Result<Unit>
}