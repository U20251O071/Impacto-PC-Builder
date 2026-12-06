package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.ComponenteRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.BuilderStateManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.CategoriaSlot
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEvent
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CatalogoViewModel @Inject constructor(
    private val componenteRepository: ComponenteRepository,
    private val builderStateManager: BuilderStateManager,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogoUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            builderStateManager.categoriaSeleccionada.collect { cat ->
                _uiState.update { it.copy(categoriaActiva = cat) }
            }
        }
        cargarComponentes()
    }

    fun cargarComponentes() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            componenteRepository.getComponentes()
                .onSuccess { lista ->
                    val data = lista.ifEmpty { componentesDemo() }
                    _uiState.update { it.copy(componentes = data, isLoading = false) }
                }
                .onFailure {
                    _uiState.update { it.copy(componentes = componentesDemo(), isLoading = false) }
                }
        }
    }

    fun onBusquedaChange(value: String) = _uiState.update { it.copy(busqueda = value) }
    fun onCategoriaChange(cat: String) = builderStateManager.seleccionarCategoriaFiltro(cat)
    fun onSoloCompatiblesChange(value: Boolean) = _uiState.update { it.copy(soloCompatibles = value) }

    fun seleccionarParaEnsamble(componente: Componente, onDone: () -> Unit) {
        builderStateManager.asignarComponente(componente)
        viewModelScope.launch {
            eventBus.sendEvent(UiEvent.MostrarMensaje("${componente.nombre} añadido al ensamble"))
        }
        onDone()
    }

    fun agregarAlCarrito(componente: Componente) {
        builderStateManager.agregarAlCarrito(componente)
        viewModelScope.launch {
            eventBus.sendEvent(UiEvent.MostrarMensaje("Agregado al carrito"))
        }
    }

    fun esCompatibleConEnsamble(comp: Componente): Boolean {
        val slots = builderStateManager.slots.value
        val cpu = slots[CategoriaSlot.CPU]
        val mobo = slots[CategoriaSlot.MOTHERBOARD]
        return when (comp.categoria.uppercase()) {
            "MOTHERBOARD" -> cpu == null || cpu.socket.isBlank() || comp.socket.equals(cpu.socket, true)
            "CPU" -> mobo == null || mobo.socket.isBlank() || comp.socket.equals(mobo.socket, true)
            "RAM" -> mobo == null || mobo.tipoRam.isBlank() || comp.tipoRam.equals(mobo.tipoRam, true)
            else -> true
        }
    }

    private fun componentesDemo(): List<Componente> = listOf(
        Componente("CMP-01", "AMD Ryzen 7 7800X3D", "CPU", "AMD", "8 Núcleos, 5.0 GHz, AM5", 389.0, 12, socket = "AM5", consumoWatts = 120),
        Componente("CMP-02", "Intel Core i5-14600K", "CPU", "Intel", "14 Núcleos, 5.3 GHz, LGA1700", 315.0, 8, socket = "LGA1700", consumoWatts = 181),
        Componente("CMP-03", "ASUS ROG Strix B650E-F", "MOTHERBOARD", "ASUS", "ATX, AM5, DDR5, PCIe 5.0", 265.0, 6, socket = "AM5", tipoRam = "DDR5", formato = "ATX", consumoWatts = 45),
        Componente("CMP-04", "MSI PRO B760M-A WiFi", "MOTHERBOARD", "MSI", "Micro-ATX, LGA1700, DDR5", 169.0, 10, socket = "LGA1700", tipoRam = "DDR5", formato = "mATX", consumoWatts = 40),
        Componente("CMP-05", "Corsair Vengeance 32GB DDR5", "RAM", "Corsair", "2x16GB 6000MHz CL30", 118.0, 15, tipoRam = "DDR5", consumoWatts = 10),
        Componente("CMP-06", "ASUS TUF RTX 4070 Ti Super", "GPU", "ASUS", "16GB GDDR6X, Triple Fan", 829.0, 5, consumoWatts = 285, largoMm = 305),
        Componente("CMP-07", "Samsung 990 PRO 2TB", "STORAGE", "Samsung", "NVMe M.2 PCIe 4.0 7450MB/s", 165.0, 20, consumoWatts = 8),
        Componente("CMP-08", "Corsair RM850e 850W", "PSU", "Corsair", "80+ Gold Full Modular ATX 3.0", 129.0, 9, potenciaWatts = 850),
        Componente("CMP-09", "NZXT H5 Flow RGB", "CASE", "NZXT", "Mid-Tower ATX, Vidrio Templado", 99.0, 7, formato = "ATX", largoMm = 365),
        Componente("CMP-10", "DeepCool AK620 Digital", "COOLER", "DeepCool", "Doble Torre Aire, Display LED", 69.0, 11, consumoWatts = 15)
    )
}