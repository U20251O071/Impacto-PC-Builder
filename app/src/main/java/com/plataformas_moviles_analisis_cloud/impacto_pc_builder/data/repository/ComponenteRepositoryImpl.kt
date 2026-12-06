package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.repository

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.ComponenteRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api.ComponenteApiService
import javax.inject.Inject

class ComponenteRepositoryImpl @Inject constructor(
    private val api: ComponenteApiService
) : ComponenteRepository {

    override suspend fun getComponentes(): Result<List<Componente>> = runCatching {
        val response = api.getComponentes()
        if (response.success) {
            response.data.items.map { it.toDomain() }
        } else {
            throw Exception("Error al obtener componentes del servidor")
        }
    }

    override suspend fun getComponenteById(id: String): Result<Componente> = runCatching {
        val response = api.getComponenteById(id)
        if (response.success) {
            response.data.toDomain()
        } else {
            throw Exception("Componente no encontrado")
        }
    }
}