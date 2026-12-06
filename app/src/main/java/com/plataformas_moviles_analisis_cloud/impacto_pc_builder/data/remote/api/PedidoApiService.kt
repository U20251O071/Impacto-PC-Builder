package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface PedidoApiService {
    @GET("pedidos")
    suspend fun getPedidos(): ApiResponseDto<PaginatedDataDto<PedidoDto>>

    @GET("pedidos/{id}")
    suspend fun getPedidoById(@Path("id") id: String): ApiResponseDto<PedidoDto>

    @POST("pedidos")
    suspend fun insertarPedido(@Body body: InsertarPedidoDto): ApiResponseDto<PedidoDto>

    @PUT("pedidos/{id}")
    suspend fun actualizarPedido(@Path("id") id: String, @Body body: InsertarPedidoDto): ApiResponseDto<PedidoDto>

    @DELETE("pedidos/{id}")
    suspend fun eliminarPedido(@Path("id") id: String): Response<Unit>
}