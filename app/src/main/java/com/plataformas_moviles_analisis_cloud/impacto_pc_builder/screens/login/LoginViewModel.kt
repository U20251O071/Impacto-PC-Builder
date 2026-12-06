package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.login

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
class LoginViewModel @Inject constructor(
    private val usuarioRepository: UsuarioRepository,
    private val sessionManager: SessionManager,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun onCorreoChange(value: String) = _uiState.update { it.copy(correo = value) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value) }

    fun iniciarSesion(onSuccess: (esAdmin: Boolean) -> Unit) {
        val state = _uiState.value
        val correoLimpio = state.correo.trim()

        if (correoLimpio.isBlank() || state.password.isBlank()) {
            viewModelScope.launch {
                eventBus.sendEvent(UiEvent.MostrarMensaje("Ingresa tu correo/teléfono y contraseña"))
            }
            return
        }

        // 1. Verificación directa de cuenta Administrador
        if (correoLimpio.equals("admin@impacto.com.pe", ignoreCase = true) &&
            state.password == "admin1234"
        ) {
            val adminUser = Usuario(
                id = "USR-ADMIN",
                nombre = "Administrador Impacto",
                correo = "admin@impacto.com.pe",
                password = state.password
            )
            sessionManager.iniciarSesion(adminUser)
            onSuccess(true)
            return
        }

        // 2. Inicio de sesión normal contra AWS DynamoDB
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            usuarioRepository.getUsuarios()
                .onSuccess { usuarios ->
                    val encontrado = usuarios.find {
                        it.correo.equals(correoLimpio, ignoreCase = true) &&
                                it.password == state.password
                    }
                    _uiState.update { it.copy(isLoading = false) }
                    if (encontrado != null) {
                        sessionManager.iniciarSesion(encontrado)
                        val esAdmin = encontrado.correo.equals("admin@impacto.com.pe", ignoreCase = true)
                        onSuccess(esAdmin)
                    } else {
                        eventBus.sendEvent(UiEvent.MostrarMensaje("Credenciales incorrectas"))
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje(error.message ?: "Error de conexión con AWS"))
                }
        }
    }

    fun accesoRapidoProveedor(proveedor: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val correoProveedor = "usuario.${proveedor.lowercase()}@impacto.com.pe"
            usuarioRepository.getUsuarios()
                .onSuccess { usuarios ->
                    val existente = usuarios.find { it.correo.equals(correoProveedor, true) }
                    if (existente != null) {
                        _uiState.update { it.copy(isLoading = false) }
                        sessionManager.iniciarSesion(existente)
                        eventBus.sendEvent(UiEvent.MostrarMensaje("Sesión iniciada con $proveedor"))
                        onSuccess()
                    } else {
                        val nuevo = Usuario(
                            nombre = "Usuario $proveedor",
                            correo = correoProveedor,
                            password = "Auth${proveedor}2026"
                        )
                        usuarioRepository.registrarUsuario(nuevo)
                            .onSuccess { creado ->
                                _uiState.update { it.copy(isLoading = false) }
                                sessionManager.iniciarSesion(creado)
                                eventBus.sendEvent(UiEvent.MostrarMensaje("Conectado con $proveedor"))
                                onSuccess()
                            }
                            .onFailure {
                                _uiState.update { it.copy(isLoading = false) }
                                sessionManager.iniciarSesion(nuevo.copy(id = "USR-LOCAL"))
                                onSuccess()
                            }
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoading = false) }
                    sessionManager.iniciarSesion(
                        Usuario(id = "USR-LOCAL", nombre = "Usuario $proveedor", correo = correoProveedor)
                    )
                    onSuccess()
                }
        }
    }

    fun recuperarPassword(identificador: String, nuevaPassword: String, onSuccess: () -> Unit) {
        if (identificador.isBlank() || nuevaPassword.length < 8) {
            viewModelScope.launch {
                eventBus.sendEvent(UiEvent.MostrarMensaje("Ingresa tu cuenta y una contraseña de mínimo 8 caracteres"))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            usuarioRepository.getUsuarios()
                .onSuccess { usuarios ->
                    val usuario = usuarios.find { it.correo.equals(identificador.trim(), ignoreCase = true) }
                    if (usuario == null) {
                        _uiState.update { it.copy(isLoading = false) }
                        eventBus.sendEvent(UiEvent.MostrarMensaje("No existe una cuenta con ese correo o teléfono"))
                    } else {
                        val actualizado = usuario.copy(password = nuevaPassword)
                        usuarioRepository.actualizarUsuario(usuario.id, actualizado)
                            .onSuccess {
                                _uiState.update { it.copy(isLoading = false, password = "") }
                                eventBus.sendEvent(UiEvent.MostrarMensaje("Contraseña actualizada en AWS"))
                                onSuccess()
                            }
                            .onFailure {
                                _uiState.update { it.copy(isLoading = false) }
                                eventBus.sendEvent(UiEvent.MostrarMensaje("No se pudo actualizar la contraseña"))
                            }
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Error de red al verificar cuenta"))
                }
        }
    }
    fun accesoRapidoProveedor(
        proveedor: String,
        identificadorIngresado: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val correoFinal = identificadorIngresado.trim()
            val nombreMostrar = correoFinal.substringBefore("@")
                .replaceFirstChar { it.uppercase() }
                .ifBlank { "Usuario $proveedor" }

            usuarioRepository.getUsuarios()
                .onSuccess { usuarios ->
                    val existente = usuarios.find { it.correo.equals(correoFinal, true) }
                    if (existente != null) {
                        _uiState.update { it.copy(isLoading = false) }
                        sessionManager.iniciarSesion(existente)
                        eventBus.sendEvent(UiEvent.MostrarMensaje("Bienvenido de nuevo ($proveedor)"))
                        onSuccess()
                    } else {
                        val nuevo = Usuario(
                            nombre = nombreMostrar,
                            correo = correoFinal,
                            password = "Auth${proveedor}2026"
                        )
                        usuarioRepository.registrarUsuario(nuevo)
                            .onSuccess { creado ->
                                _uiState.update { it.copy(isLoading = false) }
                                sessionManager.iniciarSesion(creado)
                                eventBus.sendEvent(UiEvent.MostrarMensaje("Sesión iniciada con $proveedor"))
                                onSuccess()
                            }
                            .onFailure {
                                _uiState.update { it.copy(isLoading = false) }
                                sessionManager.iniciarSesion(nuevo.copy(id = "USR-LOCAL"))
                                onSuccess()
                            }
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoading = false) }
                    sessionManager.iniciarSesion(
                        Usuario(id = "USR-LOCAL", nombre = nombreMostrar, correo = correoFinal)
                    )
                    onSuccess()
                }
        }
    }
}