package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Usuario

interface UsuarioRepository {
    suspend fun getUsuarios(): Result<List<Usuario>>
    suspend fun registrarUsuario(usuario: Usuario): Result<Usuario>
    suspend fun actualizarUsuario(id: String, usuario: Usuario): Result<Usuario>
    suspend fun eliminarUsuario(id: String): Result<Unit>
}