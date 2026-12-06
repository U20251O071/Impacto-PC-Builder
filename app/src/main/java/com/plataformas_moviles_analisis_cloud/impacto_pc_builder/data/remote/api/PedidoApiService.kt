package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api

import com.google.gson.JsonElement
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.ApiResponseDto
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.PedidoDto
import retrofit2.http.*

interface PedidoApiService {
    @GET("pedidos")
    suspend fun getPedidos(): ApiResponseDto<JsonElement>

    @POST("pedidos")
    suspend fun insertarPedido(@Body pedido: PedidoDto): ApiResponseDto<PedidoDto>

    @PUT("pedidos/{id}")
    suspend fun actualizarPedido(
        @Path("id") id: String,
        @Body pedido: PedidoDto
    ): ApiResponseDto<PedidoDto>
}