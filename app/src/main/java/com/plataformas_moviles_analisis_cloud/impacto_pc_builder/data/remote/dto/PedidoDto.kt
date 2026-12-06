package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Pedido

data class PedidoDto(
    @SerializedName("id_pedido") val idPedido: String?,
    @SerializedName("id_usuario") val idUsuario: String?,
    val direccion: String?,
    @SerializedName("metodo_entrega") val metodoEntrega: String?,
    @SerializedName("metodo_pago") val metodoPago: String?,
    val items: List<String>?,
    val subtotal: Double?,
    @SerializedName("costo_envio") val costoEnvio: Double?,
    val total: Double?,
    val estado: String?,
    val fecha: String?
) {
    fun toDomain(): Pedido {
        return Pedido(
            id = idPedido.orEmpty(),
            idUsuario = idUsuario.orEmpty(),
            direccion = direccion.orEmpty(),
            metodoEntrega = metodoEntrega.orEmpty(),
            metodoPago = metodoPago.orEmpty(),
            items = items ?: emptyList(),
            subtotal = subtotal ?: 0.0,
            costoEnvio = costoEnvio ?: 0.0,
            total = total ?: 0.0,
            estado = estado.orEmpty(),
            fecha = fecha.orEmpty()
        )
    }
}

fun Pedido.toDto() = PedidoDto(
    idPedido = id,
    idUsuario = idUsuario,
    items = items,
    subtotal = subtotal,
    costoEnvio = costoEnvio,
    total = total,
    metodoEntrega = metodoEntrega,
    direccion = direccion,
    metodoPago = metodoPago,
    estado = estado,
    fecha = fecha
)

data class InsertarPedidoDto(
    @SerializedName("id_usuario") val idUsuario: String,
    val direccion: String,
    @SerializedName("metodo_entrega") val metodoEntrega: String,
    @SerializedName("metodo_pago") val metodoPago: String,
    val items: List<String>,
    val subtotal: Double,
    @SerializedName("costo_envio") val costoEnvio: Double,
    val total: Double,
    val estado: String = "Confirmado"
)

