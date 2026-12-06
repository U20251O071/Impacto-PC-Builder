package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente

data class ComponenteDto(
    @SerializedName("id_componente") val idComponente: String?,
    val nombre: String?,
    val categoria: String?,
    val marca: String?,
    val especificacion: String?,
    val precio: Double?,
    val stock: Int?,
    @SerializedName("imagen_url") val imagenUrl: String?,
    val socket: String?,
    @SerializedName("tipo_ram") val tipoRam: String?,
    val formato: String?,
    @SerializedName("consumo_watts") val consumoWatts: Int?,
    @SerializedName("potencia_watts") val potenciaWatts: Int?,
    @SerializedName("largo_mm") val largoMm: Int?
) {
    fun toDomain(): Componente {
        return Componente(
            id = idComponente.orEmpty(),
            nombre = nombre.orEmpty(),
            categoria = categoria.orEmpty(),
            marca = marca.orEmpty(),
            especificacion = especificacion.orEmpty(),
            precio = precio ?: 0.0,
            stock = stock ?: 0,
            imagenUrl = imagenUrl.orEmpty(),
            socket = socket.orEmpty(),
            tipoRam = tipoRam.orEmpty(),
            formato = formato.orEmpty(),
            consumoWatts = consumoWatts ?: 0,
            potenciaWatts = potenciaWatts ?: 0,
            largoMm = largoMm ?: 0
        )
    }
}

fun Componente.toDto() = ComponenteDto(
    idComponente = id,
    nombre = nombre,
    categoria = categoria,
    marca = marca,
    especificacion = especificacion,
    precio = precio,
    stock = stock,
    imagenUrl = imagenUrl,
    socket = socket,
    tipoRam = tipoRam,
    formato = formato,
    consumoWatts = consumoWatts,
    potenciaWatts = potenciaWatts,
    largoMm = largoMm
)

data class InsertarComponenteDto(
    val nombre: String,
    val categoria: String,
    val marca: String,
    val especificacion: String,
    val precio: Double,
    val stock: Int,
    @SerializedName("imagen_url") val imagenUrl: String = "",
    val socket: String = "",
    @SerializedName("tipo_ram") val tipoRam: String = "",
    val formato: String = "",
    @SerializedName("consumo_watts") val consumoWatts: Int = 0,
    @SerializedName("potencia_watts") val potenciaWatts: Int = 0,
    @SerializedName("largo_mm") val largoMm: Int = 0
)