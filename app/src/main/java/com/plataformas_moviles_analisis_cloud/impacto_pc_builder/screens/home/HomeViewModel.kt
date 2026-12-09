package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.EnsambleRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val ensambleRepository: EnsambleRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()
    val moneda = sessionManager.monedaActual

    init {
        viewModelScope.launch {
            sessionManager.usuarioActual.collect { user ->
                if (user != null && user.nombre.isNotBlank()) {
                    _uiState.update { it.copy(nombreUsuario = user.nombre.substringBefore(" ")) }
                }
            }
        }
        cargarEnsambles()
    }

    fun onBusquedaChange(value: String) = _uiState.update { it.copy(busqueda = value) }

    fun cargarEnsambles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            ensambleRepository.getEnsambles()
                .onSuccess { lista ->
                    val userId = sessionManager.usuarioActual.value?.id
                    val propios = if (userId != null) lista.filter { it.idUsuario == userId } else lista.take(2)
                    val publicos = lista.filter { it.publicado }
                    _uiState.update {
                        it.copy(
                            misEnsambles = propios,
                            ensamblesComunidad = publicos,
                            isLoading = false
                        )
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoading = false) }
                }
        }
    }
}