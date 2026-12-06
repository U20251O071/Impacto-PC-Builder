package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event

sealed class UiEvent {
    data class MostrarMensaje(val mensaje: String) : UiEvent()
}