package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api

import com.google.gson.JsonElement
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.ApiResponseDto
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.ComponenteDto
import retrofit2.Response
import retrofit2.http.*

interface ComponenteApiService {
    @GET("componentes")
    suspend fun getComponentes(): ApiResponseDto<JsonElement>

    @POST("componentes")
    suspend fun crearComponente(@Body componente: ComponenteDto): ApiResponseDto<ComponenteDto>

    @PUT("componentes/{id}")
    suspend fun actualizarComponente(
        @Path("id") id: String,
        @Body componente: ComponenteDto
    ): ApiResponseDto<ComponenteDto>

    @DELETE("componentes/{id}")
    suspend fun eliminarComponente(@Path("id") id: String): Response<Unit>
}