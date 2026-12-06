package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model

data class Componente(
    val id: String = "",
    val nombre: String = "",
    val categoria: String = "",
    val marca: String = "",
    val especificacion: String = "",
    val precio: Double = 0.0,
    val stock: Int = 0,
    val imagenUrl: String = "",
    val socket: String = "",
    val tipoRam: String = "",
    val formato: String = "",
    val consumoWatts: Int = 0,
    val potenciaWatts: Int = 0,
    val largoMm: Int = 0
)