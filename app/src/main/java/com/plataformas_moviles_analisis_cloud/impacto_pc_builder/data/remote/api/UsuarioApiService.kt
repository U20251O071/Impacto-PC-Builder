package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api

import com.google.gson.JsonElement
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.ApiResponseDto
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.UsuarioDto
import retrofit2.Response
import retrofit2.http.*

interface UsuarioApiService {
    @GET("usuarios")
    suspend fun getUsuarios(): ApiResponseDto<JsonElement>

    @POST("usuarios")
    suspend fun registrarUsuario(@Body usuario: UsuarioDto): ApiResponseDto<UsuarioDto>

    @PUT("usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: String,
        @Body usuario: UsuarioDto
    ): ApiResponseDto<UsuarioDto>

    @DELETE("usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: String): Response<Unit>
}