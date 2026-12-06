package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model

data class Pedido(
    val id: String = "",
    val idUsuario: String = "",
    val direccion: String = "",
    val metodoEntrega: String = "",
    val metodoPago: String = "",
    val items: List<String> = emptyList(),
    val subtotal: Double = 0.0,
    val costoEnvio: Double = 0.0,
    val total: Double = 0.0,
    val estado: String = "Confirmado",
    val fecha: String = ""
)