package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.repository

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Ensamble
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.EnsambleRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api.EnsambleApiService
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.InsertarEnsambleDto
import javax.inject.Inject

class EnsambleRepositoryImpl @Inject constructor(
    private val api: EnsambleApiService
) : EnsambleRepository {

    override suspend fun getEnsambles(): Result<List<Ensamble>> = runCatching {
        val response = api.getEnsambles()
        if (response.success) {
            response.data.items.map { it.toDomain() }
        } else {
            throw Exception("Error al cargar ensambles")
        }
    }

    override suspend fun getEnsambleById(id: String): Result<Ensamble> = runCatching {
        val response = api.getEnsambleById(id)
        if (response.success) {
            response.data.toDomain()
        } else {
            throw Exception("Ensamble no encontrado")
        }
    }

    override suspend fun insertarEnsamble(ensamble: Ensamble): Result<Ensamble> = runCatching {
        val dto = InsertarEnsambleDto(
            idUsuario = ensamble.idUsuario,
            autorNombre = ensamble.autorNombre,
            nombre = ensamble.nombre,
            descripcion = ensamble.descripcion,
            piezas = ensamble.piezas,
            cantidadPiezas = ensamble.cantidadPiezas,
            total = ensamble.total,
            publicado = ensamble.publicado,
            votos = ensamble.votos
        )
        val response = api.insertarEnsamble(dto)
        if (response.success) response.data.toDomain() else throw Exception("No se pudo guardar el ensamble")
    }

    override suspend fun actualizarEnsamble(id: String, ensamble: Ensamble): Result<Ensamble> = runCatching {
        val dto = InsertarEnsambleDto(
            idUsuario = ensamble.idUsuario,
            autorNombre = ensamble.autorNombre,
            nombre = ensamble.nombre,
            descripcion = ensamble.descripcion,
            piezas = ensamble.piezas,
            cantidadPiezas = ensamble.cantidadPiezas,
            total = ensamble.total,
            publicado = ensamble.publicado,
            votos = ensamble.votos
        )
        val response = api.actualizarEnsamble(id, dto)
        if (response.success) response.data.toDomain() else throw Exception("No se pudo actualizar el ensamble")
    }

    override suspend fun eliminarEnsamble(id: String): Result<Unit> = runCatching {
        val response = api.eliminarEnsamble(id)
        if (!response.isSuccessful) throw Exception("Error al eliminar ensamble")
    }
}