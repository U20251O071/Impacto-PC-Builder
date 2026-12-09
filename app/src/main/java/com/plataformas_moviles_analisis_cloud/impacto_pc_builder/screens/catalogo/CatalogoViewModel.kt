package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.ComponenteRepository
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
class CatalogoViewModel @Inject constructor(
    private val componenteRepository: ComponenteRepository,
    private val builderStateManager: BuilderStateManager,
    sessionManager: SessionManager,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogoUiState())
    val uiState = _uiState.asStateFlow()
    val moneda = sessionManager.monedaActual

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
                    val combinados = if (lista.isEmpty()) {
                        componentesCatalogoCompleto()
                    } else {
                        val remotosConFoto = lista.mapIndexed { idx, comp ->
                            if (comp.imagenUrl.isBlank()) {
                                comp.copy(imagenUrl = imagenUnicaPorModelo(comp, idx))
                            } else comp
                        }
                        val nombresRemotos = remotosConFoto.map { it.nombre.trim().lowercase() }.toSet()
                        remotosConFoto + componentesCatalogoCompleto().filterNot {
                            it.nombre.trim().lowercase() in nombresRemotos
                        }
                    }
                    _uiState.update { it.copy(componentes = combinados, isLoading = false) }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            componentes = componentesCatalogoCompleto(),
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun onBusquedaChange(value: String) = _uiState.update { it.copy(busqueda = value) }
    fun onCategoriaChange(cat: String) = builderStateManager.seleccionarCategoriaFiltro(cat)
    fun onSoloCompatiblesChange(value: Boolean) =
        _uiState.update { it.copy(soloCompatibles = value) }

    fun seleccionarParaEnsamble(componente: Componente, onDone: () -> Unit) {
        if (componente.stock <= 0) {
            viewModelScope.launch {
                eventBus.sendEvent(UiEvent.MostrarMensaje("Producto agotado sin stock disponible"))
            }
            return
        }
        builderStateManager.asignarComponente(componente)
        viewModelScope.launch {
            eventBus.sendEvent(UiEvent.MostrarMensaje("${componente.nombre} añadido al ensamble"))
        }
        onDone()
    }

    fun agregarAlCarrito(componente: Componente) {
        if (componente.stock <= 0) {
            viewModelScope.launch {
                eventBus.sendEvent(UiEvent.MostrarMensaje("Producto agotado sin stock disponible"))
            }
            return
        }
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

    private fun imagenUnicaPorModelo(comp: Componente, index: Int): String {
        val pool = componentesCatalogoCompleto()
            .filter { it.categoria.equals(comp.categoria, ignoreCase = true) }
        return if (pool.isNotEmpty()) {
            pool[index % pool.size].imagenUrl
        } else {
            "https://images.unsplash.com/photo-1555617981-dac3880eac6e?w=400&q=80"
        }
    }
    private fun componentesCatalogoCompleto(): List<Componente> = listOf(
        // --- PROCESADORES (CPU) ---
        Componente(
            "CMP-CPU-01",
            "AMD Ryzen 5 5600X",
            "CPU",
            "AMD",
            "6 Núcleos, 4.6 GHz, Socket AM4, 65W",
            149.0,
            18,
            "https://compuvisionperu.pe/public/img/productos/qTsrobQJeiB1aAxcPXfE98oJ5MEBHIDjyUTgAab3neqWa5iQAdIpWwprYpgOSXhbdpnhV7hRAJZDyq2d.jpg",
            socket = "AM4",
            consumoWatts = 65
        ),
        Componente(
            "CMP-CPU-02",
            "AMD Ryzen 7 7800X3D",
            "CPU",
            "AMD",
            "8 Núcleos, 5.0 GHz, 3D V-Cache, AM5",
            389.0,
            12,
            "https://cdn.memorykings.pe/files/2023/05/08/347048-MK034421A.jpg",
            socket = "AM5",
            consumoWatts = 120
        ),
        Componente(
            "CMP-CPU-03",
            "AMD Ryzen 9 9950X",
            "CPU",
            "AMD",
            "16 Núcleos, 5.7 GHz, Arquitectura Zen 5, AM5",
            649.0,
            5,
            "https://promart.vteximg.com.br/arquivos/ids/10384400/Image-1.jpg?v=639093293701000000",
            socket = "AM5",
            consumoWatts = 170
        ),
        Componente(
            "CMP-CPU-04",
            "Intel Core i5-12400F",
            "CPU",
            "Intel",
            "6 Núcleos, 4.4 GHz, Socket LGA1700, 65W",
            135.0,
            20,
            "https://storage.googleapis.com/imagenesimpactoperu6/products/BX8071512400F/image_1_20261110_123106_2186.webp",
            socket = "LGA1700",
            consumoWatts = 65
        ),
        Componente(
            "CMP-CPU-05",
            "Intel Core i5-14600K",
            "CPU",
            "Intel",
            "14 Núcleos, 5.3 GHz, Desbloqueado, LGA1700",
            315.0,
            10,
            "https://storage.googleapis.com/imagenesimpactoperu6/products/BX8071514600K/image_1_20261124_131417_7530.webp",
            socket = "LGA1700",
            consumoWatts = 181
        ),
        Componente(
            "CMP-CPU-06",
            "Intel Core i9-14900K",
            "CPU",
            "Intel",
            "24 Núcleos, 6.0 GHz, Tope de gama LGA1700",
            569.0,
            4,
            "https://cdn.memorykings.pe/files/2023/10/18/348852-MK035695A.jpg",
            socket = "LGA1700",
            consumoWatts = 253
        ),

        // --- PLACAS MADRE (MOTHERBOARD) ---
        Componente(
            "CMP-MB-01",
            "ASUS TUF Gaming B550M-Plus",
            "MOTHERBOARD",
            "ASUS",
            "Micro-ATX, Socket AM4, DDR4, PCIe 4.0",
            139.0,
            14,
            "https://http2.mlstatic.com/D_NQ_NP_819893-MLA99579114464_122025-O.webp",
            socket = "AM4",
            tipoRam = "DDR4",
            formato = "mATX",
            consumoWatts = 35
        ),
        Componente(
            "CMP-MB-02",
            "MSI PRO B660M-G DDR4",
            "MOTHERBOARD",
            "MSI",
            "Micro-ATX, LGA1700, Soporte DDR4 hasta 4600MHz",
            119.0,
            16,
            "https://extremetechcr.com/wp-content/uploads/2024/11/19861.jpg",
            socket = "LGA1700",
            tipoRam = "DDR4",
            formato = "mATX",
            consumoWatts = 35
        ),
        Componente(
            "CMP-MB-03",
            "ASUS ROG Strix B650E-F WiFi",
            "MOTHERBOARD",
            "ASUS",
            "ATX, Socket AM5, DDR5, PCIe 5.0",
            265.0,
            8,
            "https://computershopperu.com/864-large_default/placa-asus-rog-strix-b650e-f-gaming-wifi-atx-ddr5-amd-am5-pn90mb1bq0-m0eay0.jpg",
            socket = "AM5",
            tipoRam = "DDR5",
            formato = "ATX",
            consumoWatts = 45
        ),
        Componente(
            "CMP-MB-04",
            "MSI MAG Z790 Tomahawk WiFi",
            "MOTHERBOARD",
            "MSI",
            "ATX, LGA1700, DDR5, 4x M.2 NVMe",
            259.0,
            7,
            "https://m.media-amazon.com/images/S/aplus-media-library-service-media/087ddd5f-6148-4f30-8c0e-a69cd9f0c7f7.__CR0,0,600,800_PT0_SX300_V1___.jpeg",
            socket = "LGA1700",
            tipoRam = "DDR5",
            formato = "ATX",
            consumoWatts = 50
        ),

        // --- MEMORIAS RAM (DDR4 y DDR5 con disipador real) ---
        Componente(
            "CMP-RAM-01",
            "Kingston Fury Beast 16GB DDR4",
            "RAM",
            "Kingston",
            "Kit 2x8GB, 3200MHz CL16, Disipador Negro",
            45.0,
            25,
            "https://storage.googleapis.com/imagenesimpactoperu6/products/KF552C40BB-16/image_1_20251213_171232_4847.webp",
            tipoRam = "DDR4",
            consumoWatts = 6
        ),
        Componente(
            "CMP-RAM-02",
            "Corsair Vengeance RGB Pro 32GB DDR4",
            "RAM",
            "Corsair",
            "Kit 2x16GB, 3600MHz CL18, Iluminación RGB",
            89.0,
            18,
            "https://http2.mlstatic.com/D_NQ_NP_821931-MLA80667432325_112024-O-memoria-ram-corsair-vengeance-rgb-pro-32gb-2x16-3600mhz.webp",
            tipoRam = "DDR4",
            consumoWatts = 8
        ),
        Componente(
            "CMP-RAM-03",
            "G.Skill Ripjaws V 64GB DDR4",
            "RAM",
            "G.Skill",
            "Kit 2x32GB, 3600MHz CL18, Alto rendimiento",
            159.0,
            9,
            "https://m.media-amazon.com/images/I/71Krg0lCOyL.jpg",
            tipoRam = "DDR4",
            consumoWatts = 12
        ),
        Componente(
            "CMP-RAM-04",
            "Kingston Fury Beast 16GB DDR5",
            "RAM",
            "Kingston",
            "Kit 2x8GB, 5600MHz CL36, Intel XMP / EXPO",
            69.0,
            20,
            "https://storage.googleapis.com/imagenesimpactoperu6/products/KF552C40BB-16/image_1_20251213_171232_4847.webp",
            tipoRam = "DDR5",
            consumoWatts = 8
        ),
        Componente(
            "CMP-RAM-05",
            "Corsair Vengeance 32GB DDR5",
            "RAM",
            "Corsair",
            "Kit 2x16GB, 6000MHz CL30, Perfil Bajo",
            118.0,
            15,
            "https://rimage.ripley.com.pe/home.ripley/Attachment/MKP/1736/PMP20001789237/thumbnail-1.jpeg",
            tipoRam = "DDR5",
            consumoWatts = 10
        ),
        Componente(
            "CMP-RAM-06",
            "G.Skill Trident Z5 RGB 64GB DDR5",
            "RAM",
            "G.Skill",
            "Kit 2x32GB, 6400MHz CL32, Edición Entusiasta",
            229.0,
            6,
            "https://http2.mlstatic.com/D_NQ_NP_987281-MPE117329052174_102026-O.webp",
            tipoRam = "DDR5",
            consumoWatts = 14
        ),

        // --- TARJETAS GRÁFICAS (GPU) ---
        Componente(
            "CMP-GPU-01",
            "MSI GeForce RTX 4060 Ventus 2X",
            "GPU",
            "MSI",
            "8GB GDDR6, DLSS 3, Compacta Dual Fan",
            309.0,
            14,
            "https://storage-asset.msi.com/global/picture/product/product_1689728820bee4166c12b53c656c39ab1b81888843.webp",
            consumoWatts = 115,
            largoMm = 199
        ),
        Componente(
            "CMP-GPU-02",
            "AMD Radeon RX 7800 XT Sapphire",
            "GPU",
            "Sapphire",
            "16GB GDDR6, 256-bit, Ideal 1440p Ultra",
            519.0,
            8,
            "https://http2.mlstatic.com/D_NQ_NP_999216-MLU72085874942_102023-O.webp",
            consumoWatts = 263,
            largoMm = 320
        ),
        Componente(
            "CMP-GPU-03",
            "ASUS TUF Gaming RTX 4070 Ti Super",
            "GPU",
            "ASUS",
            "16GB GDDR6X, Triple Fan, Ray Tracing",
            829.0,
            6,
            "https://m.media-amazon.com/images/I/81e4GuQvgPL.jpg",
            consumoWatts = 285,
            largoMm = 305
        ),
        Componente(
            "CMP-GPU-04",
            "ASUS ROG Strix RTX 5070 Ti OC",
            "GPU",
            "ASUS",
            "16GB GDDR7, Arquitectura Blackwell, OC",
            949.0,
            4,
            "https://http2.mlstatic.com/D_NQ_NP_663344-MLA86057710181_062025-O.webp",
            consumoWatts = 300,
            largoMm = 336
        ),

        // --- ALMACENAMIENTO (STORAGE) ---
        Componente(
            "CMP-SSD-01",
            "Kingston NV2 1TB NVMe M.2",
            "STORAGE",
            "Kingston",
            "PCIe 4.0 x4, Lectura hasta 3500 MB/s",
            64.0,
            30,
            "https://http2.mlstatic.com/D_Q_NP_2X_817892-MLA99498241148_112025-P.webp",
            consumoWatts = 5
        ),
        Componente(
            "CMP-SSD-02",
            "Samsung 990 PRO 2TB NVMe",
            "STORAGE",
            "Samsung",
            "PCIe 4.0 x4, Lectura 7450 MB/s, V-NAND",
            165.0,
            15,
            "https://http2.mlstatic.com/D_Q_NP_2X_918528-MLA109948071744_042026-P.webp",
            consumoWatts = 8
        ),

        // --- FUENTES DE PODER (PSU) ---
        Componente(
            "CMP-PSU-01",
            "Antec NeoEco Gold 700W",
            "PSU",
            "Antec",
            "700W reales, Certificación 80 Plus Gold",
            89.0,
            12,
            "https://tecnology-grupolim.com/imagenes/fuente-de-poder-antec-neo-eco-zen-gold-700w-gb-80-plus-0-761345-11689-3.jpg",
            potenciaWatts = 700
        ),
        Componente(
            "CMP-PSU-02",
            "Corsair RM850e 850W ATX 3.0",
            "PSU",
            "Corsair",
            "850W 80+ Gold Full Modular, Cable 12VHPWR",
            129.0,
            10,
            "https://hca.pe/storage/media/large_zgwcUg1Kehp4yF6B0kA6g7iWQs30xDEwFJyGnpcV.png",
            potenciaWatts = 850
        ),

        // --- GABINETES (CASE) ---
        Componente(
            "CMP-CASE-01",
            "DeepCool CC560 ARGB V2",
            "CASE",
            "DeepCool",
            "Mid-Tower ATX, 4 Ventiladores ARGB incluidos",
            69.0,
            14,
            "https://infotec.com.pe/84057-large_default/case-deep-cool-cc560-argb-v2-r-cc560-bktaa4-g-2-sfuente-vidrio-templado-led-argb.jpg",
            formato = "ATX",
            largoMm = 370
        ),
        Componente(
            "CMP-CASE-02",
            "NZXT H5 Flow RGB",
            "CASE",
            "NZXT",
            "Mid-Tower ATX, Panel Frontal Perforado",
            99.0,
            9,
            "https://http2.mlstatic.com/D_NQ_NP_712129-MLU71242377220_082023-O.webp",
            formato = "ATX",
            largoMm = 365
        ),

        // --- REFRIGERACIÓN (COOLER) ---
        Componente(
            "CMP-CLR-01",
            "DeepCool AK620 Digital",
            "COOLER",
            "DeepCool",
            "Disipador Aire Doble Torre, Pantalla Temperatura",
            69.0,
            11,
            "https://http2.mlstatic.com/D_NQ_NP_809887-MLA96426878664_102025-O.webp",
            consumoWatts = 15
        ),
        Componente(
            "CMP-CLR-02",
            "Cooler Master MasterLiquid 240L",
            "COOLER",
            "Cooler Master",
            "Refrigeración Líquida AIO 240mm ARGB",
            95.0,
            8,
            "https://http2.mlstatic.com/D_NQ_NP_630811-MLU74460401697_022024-O.webp",
            consumoWatts = 20
        )
    )
}
