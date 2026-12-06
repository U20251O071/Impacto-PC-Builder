package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model

data class Usuario(
    val id: String = "",
    val nombre: String = "",
    val correo: String = "",
    val password: String = "",
    val direccion: String = "",
    val moneda: String = "USD",
    val tema: String = "Sistema"
)