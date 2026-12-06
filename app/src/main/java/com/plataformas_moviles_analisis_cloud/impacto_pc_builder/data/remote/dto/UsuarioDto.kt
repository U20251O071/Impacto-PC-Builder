package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Usuario

data class UsuarioDto(
    @SerializedName("id_usuario") val idUsuario: String?,
    val nombre: String?,
    val correo: String?,
    val password: String?,
    val direccion: String?,
    val moneda: String?,
    val tema: String?
) {
    fun toDomain(): Usuario {
        return Usuario(
            id = idUsuario.orEmpty(),
            nombre = nombre.orEmpty(),
            correo = correo.orEmpty(),
            password = password.orEmpty(),
            direccion = direccion.orEmpty(),
            moneda = moneda ?: "USD",
            tema = tema ?: "Sistema"
        )
    }
}

data class InsertarUsuarioDto(
    val nombre: String,
    val correo: String,
    val password: String,
    val direccion: String = "Av. Primavera 2390, Lima",
    val moneda: String = "USD",
    val tema: String = "Sistema"
)

fun Usuario.toDto() = UsuarioDto(
    idUsuario = id,
    nombre = nombre,
    correo = correo,
    password = password,
    direccion = direccion,
    moneda = moneda,
    tema = tema
)