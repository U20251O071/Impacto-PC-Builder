package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Ensamble

data class EnsambleDto(
    @SerializedName("id_ensamble") val idEnsamble: String?,
    @SerializedName("id_usuario") val idUsuario: String?,
    @SerializedName("autor_nombre") val autorNombre: String?,
    val nombre: String?,
    val descripcion: String?,
    val piezas: List<String>?,
    @SerializedName("cantidad_piezas") val cantidadPiezas: Int?,
    val total: Double?,
    val publicado: Boolean?,
    val votos: Int?
) {
    fun toDomain(): Ensamble {
        return Ensamble(
            id = idEnsamble.orEmpty(),
            idUsuario = idUsuario.orEmpty(),
            autorNombre = autorNombre.orEmpty(),
            nombre = nombre.orEmpty(),
            descripcion = descripcion.orEmpty(),
            piezas = piezas ?: emptyList(),
            cantidadPiezas = cantidadPiezas ?: 0,
            total = total ?: 0.0,
            publicado = publicado ?: false,
            votos = votos ?: 0
        )
    }
}

data class InsertarEnsambleDto(
    @SerializedName("id_usuario") val idUsuario: String,
    @SerializedName("autor_nombre") val autorNombre: String,
    val nombre: String,
    val descripcion: String,
    val piezas: List<String>,
    @SerializedName("cantidad_piezas") val cantidadPiezas: Int,
    val total: Double,
    val publicado: Boolean,
    val votos: Int = 0
)