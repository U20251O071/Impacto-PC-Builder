package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ComponenteApiService {
    @GET("componentes")
    suspend fun getComponentes(): ApiResponseDto<PaginatedDataDto<ComponenteDto>>

    @GET("componentes/{id}")
    suspend fun getComponenteById(@Path("id") id: String): ApiResponseDto<ComponenteDto>

    @POST("componentes")
    suspend fun insertarComponente(@Body body: InsertarComponenteDto): ApiResponseDto<ComponenteDto>

    @PUT("componentes/{id}")
    suspend fun actualizarComponente(@Path("id") id: String, @Body body: InsertarComponenteDto): ApiResponseDto<ComponenteDto>

    @DELETE("componentes/{id}")
    suspend fun eliminarComponente(@Path("id") id: String): Response<Unit>
}