package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.repository

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Usuario
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.UsuarioRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api.UsuarioApiService
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.InsertarUsuarioDto
import javax.inject.Inject

class UsuarioRepositoryImpl @Inject constructor(
    private val api: UsuarioApiService
) : UsuarioRepository {

    override suspend fun getUsuarios(): Result<List<Usuario>> = runCatching {
        val response = api.getUsuarios()
        if (response.success) {
            response.data.items.map { it.toDomain() }
        } else {
            throw Exception("Error al consultar usuarios")
        }
    }

    override suspend fun registrarUsuario(usuario: Usuario): Result<Usuario> = runCatching {
        val dto = InsertarUsuarioDto(
            nombre = usuario.nombre,
            correo = usuario.correo,
            password = usuario.password,
            direccion = usuario.direccion.ifBlank { "Av. Primavera 2390, Lima" },
            moneda = usuario.moneda,
            tema = usuario.tema
        )
        val response = api.insertarUsuario(dto)
        if (response.success) response.data.toDomain() else throw Exception("No se pudo registrar el usuario")
    }

    override suspend fun actualizarUsuario(id: String, usuario: Usuario): Result<Usuario> = runCatching {
        val dto = InsertarUsuarioDto(
            nombre = usuario.nombre,
            correo = usuario.correo,
            password = usuario.password,
            direccion = usuario.direccion,
            moneda = usuario.moneda,
            tema = usuario.tema
        )
        val response = api.actualizarUsuario(id, dto)
        if (response.success) response.data.toDomain() else throw Exception("No se pudo actualizar el usuario")
    }
}