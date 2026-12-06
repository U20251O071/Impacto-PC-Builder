package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.dto

data class ApiResponseDto<T>(
    val success: Boolean,
    val data: T,
    val message: String? = null,
    val timestamp: String? = null
)

data class PaginatedDataDto<T>(
    val items: List<T> = emptyList()
)