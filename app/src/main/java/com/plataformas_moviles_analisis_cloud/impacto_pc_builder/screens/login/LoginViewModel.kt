package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
class LoginViewModel @Inject constructor(
    private val usuarioRepository: UsuarioRepository,
    private val sessionManager: SessionManager,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun onCorreoChange(value: String) = _uiState.update { it.copy(correo = value) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value) }

    fun iniciarSesion(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.correo.isBlank() || state.password.isBlank()) {
            viewModelScope.launch {
                eventBus.sendEvent(UiEvent.MostrarMensaje("Ingresa tu correo y contraseña"))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            usuarioRepository.getUsuarios()
                .onSuccess { usuarios ->
                    val encontrado = usuarios.find {
                        it.correo.equals(state.correo.trim(), ignoreCase = true) &&
                                it.password == state.password
                    }
                    _uiState.update { it.copy(isLoading = false) }
                    if (encontrado != null) {
                        sessionManager.iniciarSesion(encontrado)
                        onSuccess()
                    } else {
                        eventBus.sendEvent(UiEvent.MostrarMensaje("Correo o contraseña incorrectos"))
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje(error.message ?: "Error de conexión con AWS"))
                }
        }
    }
}