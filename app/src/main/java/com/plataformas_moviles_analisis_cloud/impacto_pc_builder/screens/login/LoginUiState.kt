package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.login

data class LoginUiState(
    val correo: String = "",
    val password: String = "",
    val isLoading: Boolean = false
)