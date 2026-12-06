package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.repository

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Pedido
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.PedidoRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api.PedidoApiService
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.PedidoDto
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.extraerListaAws
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.toDto
import javax.inject.Inject

class PedidoRepositoryImpl @Inject constructor(
    private val api: PedidoApiService
) : PedidoRepository {

    override suspend fun getPedidos(): Result<List<Pedido>> = runCatching {
        val resp = api.getPedidos()
        if (!resp.success) throw Exception(resp.message ?: "Error al obtener pedidos")
        resp.data.extraerListaAws<PedidoDto>().map { it.toDomain() }
    }

    override suspend fun insertarPedido(pedido: Pedido): Result<Pedido> = runCatching {
        val resp = api.insertarPedido(pedido.toDto())
        if (!resp.success) throw Exception(resp.message ?: "Error al registrar pedido")
        resp.data?.toDomain() ?: pedido
    }

    override suspend fun actualizarPedido(id: String, pedido: Pedido): Result<Pedido> = runCatching {
        val resp = api.actualizarPedido(id, pedido.toDto())
        if (!resp.success) throw Exception(resp.message ?: "Error al actualizar pedido")
        resp.data?.toDomain() ?: pedido
    }
}