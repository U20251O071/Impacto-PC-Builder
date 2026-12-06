package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface EnsambleApiService {
    @GET("ensambles")
    suspend fun getEnsambles(): ApiResponseDto<PaginatedDataDto<EnsambleDto>>

    @GET("ensambles/{id}")
    suspend fun getEnsambleById(@Path("id") id: String): ApiResponseDto<EnsambleDto>

    @POST("ensambles")
    suspend fun insertarEnsamble(@Body body: InsertarEnsambleDto): ApiResponseDto<EnsambleDto>

    @PUT("ensambles/{id}")
    suspend fun actualizarEnsamble(@Path("id") id: String, @Body body: InsertarEnsambleDto): ApiResponseDto<EnsambleDto>

    @DELETE("ensambles/{id}")
    suspend fun eliminarEnsamble(@Path("id") id: String): Response<Unit>
}