package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.repository

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.ComponenteRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api.ComponenteApiService
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.ComponenteDto
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.extraerListaAws
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.toDto
import javax.inject.Inject

class ComponenteRepositoryImpl @Inject constructor(
    private val api: ComponenteApiService
) : ComponenteRepository {

    override suspend fun getComponentes(): Result<List<Componente>> = runCatching {
        val resp = api.getComponentes()
        if (!resp.success) throw Exception(resp.message ?: "Error al obtener componentes")
        resp.data.extraerListaAws<ComponenteDto>().map { it.toDomain() }
    }

    override suspend fun crearComponente(componente: Componente): Result<Componente> = runCatching {
        val resp = api.crearComponente(componente.toDto())
        if (!resp.success) throw Exception(resp.message ?: "Error al crear componente")
        resp.data?.toDomain() ?: componente
    }

    override suspend fun actualizarComponente(id: String, componente: Componente): Result<Componente> = runCatching {
        val resp = api.actualizarComponente(id, componente.toDto())
        if (!resp.success) throw Exception(resp.message ?: "Error al actualizar componente")
        resp.data?.toDomain() ?: componente
    }

    override suspend fun eliminarComponente(id: String): Result<Unit> = runCatching {
        val resp = api.eliminarComponente(id)
        if (!resp.isSuccessful) throw Exception("Error HTTP ${resp.code()} al eliminar componente")
    }
}