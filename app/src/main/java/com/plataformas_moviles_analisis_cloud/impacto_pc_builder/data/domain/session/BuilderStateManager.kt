package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

enum class CategoriaSlot(val clave: String, val titulo: String) {
    CPU("CPU", "Procesador (CPU)"),
    MOTHERBOARD("MOTHERBOARD", "Placa Madre"),
    RAM("RAM", "Memoria RAM"),
    GPU("GPU", "Tarjeta Gráfica (GPU)"),
    STORAGE("STORAGE", "Almacenamiento SSD"),
    PSU("PSU", "Fuente de Poder (PSU)"),
    CASE("CASE", "Gabinete (Case)"),
    COOLER("COOLER", "Refrigeración")
}

data class AlertaCompatibilidad(
    val esCompatible: Boolean,
    val titulo: String,
    val detalle: String
)

typealias MapaSlots = Map<CategoriaSlot, Componente>
typealias ListaComponentes = List<Componente>

@Singleton
class BuilderStateManager @Inject constructor() {

    private val _slots = MutableStateFlow(emptyMap<CategoriaSlot, Componente>())
    val slots: StateFlow<MapaSlots> = _slots.asStateFlow()

    private val _carrito = MutableStateFlow(emptyList<Componente>())
    val carrito: StateFlow<ListaComponentes> = _carrito.asStateFlow()

    private val _categoriaSeleccionada = MutableStateFlow("TODAS")
    val categoriaSeleccionada: StateFlow<String> = _categoriaSeleccionada.asStateFlow()

    fun seleccionarCategoriaFiltro(categoria: String) {
        _categoriaSeleccionada.value = categoria
    }

    fun asignarComponente(componente: Componente) {
        val slot = CategoriaSlot.entries.find {
            it.clave.equals(componente.categoria, ignoreCase = true)
        } ?: return
        _slots.update { it + (slot to componente) }
    }

    fun quitarComponente(slot: CategoriaSlot) {
        _slots.update { it - slot }
    }

    fun limpiarEnsamble() {
        _slots.value = emptyMap()
    }

    fun agregarAlCarrito(componente: Componente) {
        _carrito.update { it + componente }
    }

    fun agregarEnsambleAlCarrito() {
        val piezas = _slots.value.values.toList()
        _carrito.update { it + piezas }
    }

    fun quitarDelCarrito(index: Int) {
        _carrito.update { lista ->
            lista.filterIndexed { i, _ -> i != index }
        }
    }

    fun vaciarCarrito() {
        _carrito.value = emptyList()
    }

    fun evaluarCompatibilidad(
        slotsActuales: MapaSlots = _slots.value
    ): List<AlertaCompatibilidad> {
        val alertas = mutableListOf<AlertaCompatibilidad>()
        val cpu = slotsActuales[CategoriaSlot.CPU]
        val mobo = slotsActuales[CategoriaSlot.MOTHERBOARD]
        val ram = slotsActuales[CategoriaSlot.RAM]
        val gpu = slotsActuales[CategoriaSlot.GPU]
        val psu = slotsActuales[CategoriaSlot.PSU]
        val gabinete = slotsActuales[CategoriaSlot.CASE]

        if (cpu != null && mobo != null) {
            val ok = cpu.socket.equals(mobo.socket, ignoreCase = true) || cpu.socket.isBlank() || mobo.socket.isBlank()
            alertas.add(
                AlertaCompatibilidad(
                    esCompatible = ok,
                    titulo = if (ok) "Socket CPU / Placa compatible" else "Incompatibilidad de Socket",
                    detalle = if (ok) "Ambos utilizan socket ${cpu.socket}" else "${cpu.nombre} (${cpu.socket}) no encaja en ${mobo.nombre} (${mobo.socket})"
                )
            )
        }

        if (ram != null && mobo != null) {
            val ok = ram.tipoRam.equals(mobo.tipoRam, ignoreCase = true) || ram.tipoRam.isBlank() || mobo.tipoRam.isBlank()
            alertas.add(
                AlertaCompatibilidad(
                    esCompatible = ok,
                    titulo = if (ok) "Memoria RAM compatible" else "Tipo de RAM incompatible",
                    detalle = if (ok) "Soporte confirmado para memoria ${ram.tipoRam}" else "La placa soporta ${mobo.tipoRam}, pero elegiste ${ram.tipoRam}"
                )
            )
        }

        val consumoTotal = slotsActuales.values.sumOf { it.consumoWatts }
        if (psu != null) {
            val margenRecomendado = (consumoTotal * 1.2).toInt()
            val ok = psu.potenciaWatts >= margenRecomendado
            alertas.add(
                AlertaCompatibilidad(
                    esCompatible = ok,
                    titulo = if (ok) "Potencia de fuente adecuada" else "Fuente de poder insuficiente",
                    detalle = if (ok) "Consumo estimado: ${consumoTotal}W / Fuente: ${psu.potenciaWatts}W" else "El equipo requiere ~${margenRecomendado}W con margen y tu PSU es de ${psu.potenciaWatts}W"
                )
            )
        }

        if (gpu != null && gabinete != null && gpu.largoMm > 0 && gabinete.largoMm > 0) {
            val ok = gpu.largoMm <= gabinete.largoMm
            alertas.add(
                AlertaCompatibilidad(
                    esCompatible = ok,
                    titulo = if (ok) "Espacio en gabinete correcto" else "La GPU no cabe en el gabinete",
                    detalle = if (ok) "GPU de ${gpu.largoMm}mm dentro de límite de ${gabinete.largoMm}mm" else "${gpu.nombre} mide ${gpu.largoMm}mm y el gabinete admite máximo ${gabinete.largoMm}mm"
                )
            )
        }

        if (alertas.isEmpty()) {
            alertas.add(
                AlertaCompatibilidad(
                    esCompatible = true,
                    titulo = "Sin conflictos detectados",
                    detalle = "Selecciona más piezas en tu ensamble para validar socket, RAM, voltaje y dimensiones."
                )
            )
        }
        return alertas
    }
}