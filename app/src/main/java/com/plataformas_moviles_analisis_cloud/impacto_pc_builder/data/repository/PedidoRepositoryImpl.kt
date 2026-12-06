package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.repository

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Pedido
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.PedidoRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api.PedidoApiService
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.InsertarPedidoDto
import javax.inject.Inject

class PedidoRepositoryImpl @Inject constructor(
    private val api: PedidoApiService
) : PedidoRepository {

    override suspend fun getPedidos(): Result<List<Pedido>> = runCatching {
        val response = api.getPedidos()
        if (response.success) {
            response.data.items.map { it.toDomain() }
        } else {
            throw Exception("Error al obtener pedidos")
        }
    }

    override suspend fun insertarPedido(pedido: Pedido): Result<Pedido> = runCatching {
        val dto = InsertarPedidoDto(
            idUsuario = pedido.idUsuario,
            direccion = pedido.direccion,
            metodoEntrega = pedido.metodoEntrega,
            metodoPago = pedido.metodoPago,
            items = pedido.items,
            subtotal = pedido.subtotal,
            costoEnvio = pedido.costoEnvio,
            total = pedido.total,
            estado = pedido.estado
        )
        val response = api.insertarPedido(dto)
        if (response.success) response.data.toDomain() else throw Exception("No se pudo registrar el pedido")
    }
}