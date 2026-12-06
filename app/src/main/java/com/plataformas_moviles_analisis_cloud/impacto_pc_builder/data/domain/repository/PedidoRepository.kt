package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Pedido

interface PedidoRepository {
    suspend fun getPedidos(): Result<List<Pedido>>
    suspend fun insertarPedido(pedido: Pedido): Result<Pedido>
    suspend fun actualizarPedido(id: String, pedido: Pedido): Result<Pedido>
}