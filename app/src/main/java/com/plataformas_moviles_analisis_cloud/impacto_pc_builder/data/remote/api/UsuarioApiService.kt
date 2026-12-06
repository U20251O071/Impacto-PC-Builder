package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface UsuarioApiService {
    @GET("usuarios")
    suspend fun getUsuarios(): ApiResponseDto<PaginatedDataDto<UsuarioDto>>

    @GET("usuarios/{id}")
    suspend fun getUsuarioById(@Path("id") id: String): ApiResponseDto<UsuarioDto>

    @POST("usuarios")
    suspend fun insertarUsuario(@Body body: InsertarUsuarioDto): ApiResponseDto<UsuarioDto>

    @PUT("usuarios/{id}")
    suspend fun actualizarUsuario(@Path("id") id: String, @Body body: InsertarUsuarioDto): ApiResponseDto<UsuarioDto>

    @DELETE("usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: String): Response<Unit>
}