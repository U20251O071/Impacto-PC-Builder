package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.ensamble

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Ensamble
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.EnsambleRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.BuilderStateManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.CategoriaSlot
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
class EnsambleViewModel @Inject constructor(
    private val builderStateManager: BuilderStateManager,
    private val ensambleRepository: EnsambleRepository,
    private val sessionManager: SessionManager,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(EnsambleUiState())
    val uiState = _uiState.asStateFlow()
    val moneda = sessionManager.monedaActual

    init {
        viewModelScope.launch {
            builderStateManager.slots.collect { mapa ->
                val alertas = builderStateManager.evaluarCompatibilidad(mapa)
                _uiState.update {
                    it.copy(
                        slots = mapa,
                        precioTotal = mapa.values.sumOf { comp -> comp.precio },
                        consumoTotalWatts = mapa.values.sumOf { comp -> comp.consumoWatts },
                        tieneConflictos = alertas.any { a -> !a.esCompatible }
                    )
                }
            }
        }
    }

    fun onNombreChange(value: String) = _uiState.update { it.copy(nombreEnsamble = value) }

    fun irACatalogoPorCategoria(categoria: String, onNavigate: () -> Unit) {
        builderStateManager.seleccionarCategoriaFiltro(categoria)
        onNavigate()
    }

    fun quitarPieza(slot: CategoriaSlot) = builderStateManager.quitarComponente(slot)

    fun guardarEnsambleEnNube() {
        val state = _uiState.value
        if (state.slots.isEmpty()) {
            viewModelScope.launch {
                eventBus.sendEvent(UiEvent.MostrarMensaje("Agrega al menos una pieza para guardar"))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val user = sessionManager.usuarioActual.value
            val nuevoEnsamble = Ensamble(
                idUsuario = user?.id ?: "USR-DEMO",
                autorNombre = user?.nombre ?: "Builder",
                nombre = state.nombreEnsamble.ifBlank { "Ensamble sin nombre" },
                descripcion = "${state.slots.size} de 8 piezas • ${state.consumoTotalWatts}W",
                piezas = state.slots.values.map { it.nombre },
                cantidadPiezas = state.slots.size,
                total = state.precioTotal,
                publicado = false
            )
            ensambleRepository.insertarEnsamble(nuevoEnsamble)
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Ensamble guardado en AWS DynamoDB"))
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isSaving = false) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje(error.message ?: "Error al guardar ensamble"))
                }
        }
    }

    fun enviarTodoAlCarrito(onNavigateToCarrito: () -> Unit) {
        if (_uiState.value.slots.isEmpty()) {
            viewModelScope.launch {
                eventBus.sendEvent(UiEvent.MostrarMensaje("Tu ensamble aún está vacío"))
            }
            return
        }
        builderStateManager.agregarEnsambleAlCarrito()
        viewModelScope.launch {
            eventBus.sendEvent(UiEvent.MostrarMensaje("Piezas enviadas al carrito"))
        }
        onNavigateToCarrito()
    }
}