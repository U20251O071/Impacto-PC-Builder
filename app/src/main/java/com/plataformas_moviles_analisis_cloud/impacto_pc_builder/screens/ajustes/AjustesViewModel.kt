package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.ajustes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.TIPO_CAMBIO_USD_PEN
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.UsuarioRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.SessionManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEvent
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AjustesViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val usuarioRepository: UsuarioRepository,
    private val eventBus: UiEventBus
) : ViewModel() {

    val monedaActual = sessionManager.monedaActual
    val temaActual = sessionManager.temaActual
    val usuarioActual = sessionManager.usuarioActual

    fun cambiarMoneda(nuevaMoneda: String) {
        sessionManager.actualizarMonedaYTema(nuevaMoneda = nuevaMoneda)
        val usuario = sessionManager.usuarioActual.value

        viewModelScope.launch {
            if (usuario != null && usuario.id != "USR-ADMIN" && !usuario.id.startsWith("USR-LOCAL")) {
                usuarioRepository.actualizarUsuario(usuario.id, usuario)
            }
            val etiqueta = if (nuevaMoneda == "PEN") {
                "Soles (S/ • TC $TIPO_CAMBIO_USD_PEN)"
            } else {
                "Dólares ($ USD)"
            }
            eventBus.sendEvent(UiEvent.MostrarMensaje("Moneda cambiada a $etiqueta"))
        }
    }

    fun cambiarTema(nuevoTema: String) {
        sessionManager.actualizarMonedaYTema(nuevoTema = nuevoTema)
        val usuario = sessionManager.usuarioActual.value

        viewModelScope.launch {
            if (usuario != null && usuario.id != "USR-ADMIN" && !usuario.id.startsWith("USR-LOCAL")) {
                usuarioRepository.actualizarUsuario(usuario.id, usuario)
            }
            eventBus.sendEvent(UiEvent.MostrarMensaje("Tema actualizado a $nuevoTema"))
        }
    }
}