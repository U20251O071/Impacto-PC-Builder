package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model

data class Ensamble(
    val id: String = "",
    val idUsuario: String = "",
    val autorNombre: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val piezas: List<String> = emptyList(),
    val cantidadPiezas: Int = 0,
    val total: Double = 0.0,
    val publicado: Boolean = false,
    val votos: Int = 0
)