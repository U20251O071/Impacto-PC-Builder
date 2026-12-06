package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Usuario
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.UsuarioRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.SessionManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEvent
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val usuarioRepository: UsuarioRepository,
    private val sessionManager: SessionManager,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState = _uiState.asStateFlow()

    fun onNombreChange(value: String) = _uiState.update { it.copy(nombre = value) }
    fun onCorreoChange(value: String) = _uiState.update { it.copy(correo = value) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value) }
    fun onAceptoChange(value: Boolean) = _uiState.update { it.copy(aceptoTerminos = value) }

    fun registrarUsuario(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.nombre.isBlank() || state.correo.isBlank() || state.password.isBlank()) {
            viewModelScope.launch {
                eventBus.sendEvent(UiEvent.MostrarMensaje("Completa todos los campos"))
            }
            return
        }
        if (state.password.length < 8) {
            viewModelScope.launch {
                eventBus.sendEvent(UiEvent.MostrarMensaje("La contraseña debe tener al menos 8 caracteres"))
            }
            return
        }
        if (!state.aceptoTerminos) {
            viewModelScope.launch {
                eventBus.sendEvent(UiEvent.MostrarMensaje("Debes aceptar los términos de uso"))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val nuevoUsuario = Usuario(
                nombre = state.nombre.trim(),
                correo = state.correo.trim(),
                password = state.password
            )
            usuarioRepository.registrarUsuario(nuevoUsuario)
                .onSuccess { creado ->
                    _uiState.update { it.copy(isLoading = false) }
                    sessionManager.iniciarSesion(creado)
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Cuenta creada con éxito"))
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje(error.message ?: "Error al registrar cuenta"))
                }
        }
    }
}