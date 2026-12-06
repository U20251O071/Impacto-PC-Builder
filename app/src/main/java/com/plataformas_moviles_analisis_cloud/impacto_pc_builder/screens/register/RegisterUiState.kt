package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.register

data class RegisterUiState(
    val nombre: String = "",
    val correo: String = "",
    val password: String = "",
    val aceptoTerminos: Boolean = false,
    val isLoading: Boolean = false
)