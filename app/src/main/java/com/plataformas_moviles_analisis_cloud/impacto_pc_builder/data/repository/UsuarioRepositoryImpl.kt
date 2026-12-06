package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.repository

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Usuario
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.UsuarioRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api.UsuarioApiService
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.UsuarioDto
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.extraerListaAws
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.toDto
import javax.inject.Inject

class UsuarioRepositoryImpl @Inject constructor(
    private val api: UsuarioApiService
) : UsuarioRepository {

    override suspend fun getUsuarios(): Result<List<Usuario>> = runCatching {
        val resp = api.getUsuarios()
        if (!resp.success) throw Exception(resp.message ?: "Error al obtener usuarios")
        resp.data.extraerListaAws<UsuarioDto>().map { it.toDomain() }
    }

    override suspend fun registrarUsuario(usuario: Usuario): Result<Usuario> = runCatching {
        val resp = api.registrarUsuario(usuario.toDto())
        if (!resp.success) throw Exception(resp.message ?: "Error al registrar usuario")
        resp.data?.toDomain() ?: usuario
    }

    override suspend fun actualizarUsuario(id: String, usuario: Usuario): Result<Usuario> = runCatching {
        val resp = api.actualizarUsuario(id, usuario.toDto())
        if (!resp.success) throw Exception(resp.message ?: "Error al actualizar usuario")
        resp.data?.toDomain() ?: usuario
    }

    override suspend fun eliminarUsuario(id: String): Result<Unit> = runCatching {
        val resp = api.eliminarUsuario(id)
        if (!resp.isSuccessful) throw Exception("Error HTTP ${resp.code()} al eliminar usuario")
    }
}