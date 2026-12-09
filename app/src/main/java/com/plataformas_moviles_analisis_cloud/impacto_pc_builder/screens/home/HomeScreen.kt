package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.R
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*

private data class PiezaEnsambleDestacado(
    val id: String,
    val categoria: String,
    val nombre: String,
    val detalle: String,
    val precioUsd: Double,
    val imagenUrl: String,
    val imagenRes: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToPerfil: () -> Unit = {},
    onNavigateToCatalogo: () -> Unit = {},
    onNavigateToEnsamble: () -> Unit = {},
    onNavigateToCarrito: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val moneda = LocalMoneda.current
    var mostrarDetalleDestacado by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.cargarEnsambles()
    }

    if (mostrarDetalleDestacado) {
        ModalDetalleEnsambleDestacado(
            moneda = moneda,
            onDismiss = { mostrarDetalleDestacado = false },
            onIrAlArmador = {
                mostrarDetalleDestacado = false
                onNavigateToEnsamble()
            }
        )
    }

    Scaffold(
        containerColor = Fondo,
        bottomBar = {
            MenuInferior(
                rutaActual = "home",
                onInicioClick = {},
                onCatalogoClick = onNavigateToCatalogo,
                onArmarClick = onNavigateToEnsamble,
                onCarritoClick = onNavigateToCarrito
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            CabeceraInicio(
                nombre = uiState.nombreUsuario,
                onPerfilClick = onNavigateToPerfil
            )

            Spacer(modifier = Modifier.height(12.dp))

            BuscadorInicio(
                valor = uiState.busqueda,
                onValueChange = viewModel::onBusquedaChange
            )

            Spacer(modifier = Modifier.height(16.dp))

            EnsambleDestacado(
                moneda = moneda,
                onVerEnsamble = { mostrarDetalleDestacado = true }
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Mis ensambles",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Negro
            )

            if (uiState.misEnsambles.isEmpty()) {
                EnsambleItem(
                    imagen = R.drawable.placa_madre,
                    titulo = "Ensamble sin nombre",
                    descripcion = "5 de 8 piezas, ${1901.0.formatearMoneda(moneda)}",
                    onClick = onNavigateToEnsamble
                )

                HorizontalDivider(color = Gris.copy(alpha = 0.25f))

                EnsambleItem(
                    imagen = R.drawable.pc_oficina,
                    titulo = "Compacto para oficina",
                    descripcion = "Completo, ${1240.0.formatearMoneda(moneda)}",
                    onClick = onNavigateToEnsamble
                )
            } else {
                uiState.misEnsambles.forEachIndexed { index, ensamble ->
                    EnsambleItem(
                        imagen = R.drawable.placa_madre,
                        titulo = ensamble.nombre,
                        descripcion = "${ensamble.cantidadPiezas} de 8 piezas, ${ensamble.total.formatearMoneda(moneda)}",
                        onClick = onNavigateToEnsamble
                    )
                    if (index < uiState.misEnsambles.lastIndex) {
                        HorizontalDivider(color = Gris.copy(alpha = 0.25f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "De la comunidad",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Negro
            )

            if (uiState.ensamblesComunidad.isEmpty()) {
                EnsambleItem(
                    imagen = R.drawable.tarjeta_grafica,
                    titulo = "Frostbyte Protocol v3",
                    descripcion = "@KaelenMod, 1,284 votos",
                    precio = 2410.0.formatearMoneda(moneda),
                    onClick = onNavigateToEnsamble
                )

                HorizontalDivider(color = Gris.copy(alpha = 0.25f))

                EnsambleItem(
                    imagen = R.drawable.pc_oficina,
                    titulo = "Viper SFF",
                    descripcion = "@Rhea, 849 votos",
                    precio = 1980.0.formatearMoneda(moneda),
                    onClick = onNavigateToEnsamble
                )
            } else {
                uiState.ensamblesComunidad.forEachIndexed { index, ensamble ->
                    EnsambleItem(
                        imagen = R.drawable.tarjeta_grafica,
                        titulo = ensamble.nombre,
                        descripcion = "@${ensamble.autorNombre}, ${ensamble.votos} votos",
                        precio = ensamble.total.formatearMoneda(moneda),
                        onClick = onNavigateToEnsamble
                    )
                    if (index < uiState.ensamblesComunidad.lastIndex) {
                        HorizontalDivider(color = Gris.copy(alpha = 0.25f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModalDetalleEnsambleDestacado(
    moneda: String,
    onDismiss: () -> Unit,
    onIrAlArmador: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val imagenBannerUrl = "https://magitech.pe/media/catalog/product/cache/a95cd6208f6f304d3ecd6458151997d3/p/c/pc-asus-rog-2_2_1.jpg"

    val piezas = remember {
        listOf(
            PiezaEnsambleDestacado(
                id = "1",
                categoria = "Procesador",
                nombre = "AMD Ryzen 9 9950X",
                detalle = "16 núcleos • 5.7 GHz Boost • AM5",
                precioUsd = 649.0,
                imagenUrl = "https://www.amd.com/content/dam/amd/en/images/products/processors/ryzen/2613900-ryzen-9-9950x.jpg",
                imagenRes = R.drawable.placa_madre
            ),
            PiezaEnsambleDestacado(
                id = "2",
                categoria = "Tarjeta Gráfica",
                nombre = "NVIDIA GeForce RTX 5090",
                detalle = "32 GB GDDR7 • Ray Tracing 4K",
                precioUsd = 1999.0,
                imagenUrl = "https://computershopperu.com/4903-large_default/tarjeta-de-video-asus-geforce-rtx-5090-32gb-gddr7-512bits-rog-astral-oc-pn90yv0lw0-m0aa00.jpg",
                imagenRes = R.drawable.tarjeta_grafica
            ),
            PiezaEnsambleDestacado(
                id = "3",
                categoria = "Memoria RAM",
                nombre = "64 GB DDR5 6000MHz RGB",
                detalle = "Kit Dual Channel (2x32 GB) CL30",
                precioUsd = 249.0,
                imagenUrl = "https://rimage.ripley.com.pe/home.ripley/Attachment/MKP/1736/PMP20001789237/thumbnail-1.jpeg",
                imagenRes = R.drawable.placa_madre
            ),
            PiezaEnsambleDestacado(
                id = "4",
                categoria = "Placa Madre",
                nombre = "ASUS ROG Crosshair X870E Hero",
                detalle = "Socket AM5 • WiFi 7 • PCIe 5.0",
                precioUsd = 389.0,
                imagenUrl = "https://http2.mlstatic.com/D_NQ_NP_687370-MPE97554583822_112025-O.webp",
                imagenRes = R.drawable.placa_madre
            ),
            PiezaEnsambleDestacado(
                id = "5",
                categoria = "Almacenamiento",
                nombre = "SSD NVMe 2TB PCIe 4.0",
                detalle = "Lectura hasta 7,450 MB/s",
                precioUsd = 169.0,
                imagenUrl = "https://compuvisionperu.pe/public/img/productos/CI341s8L3lhZNkPd47BToXXhxgnKhgbkoVefDcr7EOWRymvtjxDOKaw87ZIe5kEj5jF9Bw6FBTXz5Jif.jpg",
                imagenRes = R.drawable.pc_oficina
            ),
            PiezaEnsambleDestacado(
                id = "6",
                categoria = "Refrigeración",
                nombre = "Líquida AIO 360mm ARGB",
                detalle = "Radiador triple • Display LCD",
                precioUsd = 145.0,
                imagenUrl = "https://http2.mlstatic.com/D_NQ_NP_972238-MLA93918549140_102025-O.webp",
                imagenRes = R.drawable.pc_gamer
            ),
            PiezaEnsambleDestacado(
                id = "7",
                categoria = "Fuente de Poder",
                nombre = "1000W 80+ Platinum",
                detalle = "ATX 3.1 • Cable nativo 12V-2x6",
                precioUsd = 140.0,
                imagenUrl = "https://cppstore.pe/storage/uploads/items/fuente-de-poder-asus-20260508185043.jpg",
                imagenRes = R.drawable.pc_oficina
            ),
            PiezaEnsambleDestacado(
                id = "8",
                categoria = "Gabinete",
                nombre = "Torre Media Cristal Templado",
                detalle = "Flujo alto • 4 ventiladores ARGB",
                precioUsd = 110.0,
                imagenUrl = "https://m.media-amazon.com/images/I/71yCJ4X5XgL._AC_UF350,350_QL80_.jpg",
                imagenRes = R.drawable.pc_gamer
            )
        )
    }

    val totalBuild = piezas.sumOf { it.precioUsd }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Fondo
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            // Imagen principal del ensamble (proporcional sin zoom)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = imagenBannerUrl.ifBlank { R.drawable.pc_gamer },
                    contentDescription = "Neon Overkill",
                    placeholder = painterResource(R.drawable.pc_gamer),
                    error = painterResource(R.drawable.pc_gamer),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ENSAMBLE DEL MES • 240 FPS EN 4K",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gris,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Neon Overkill",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Negro
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Total ref.",
                        fontSize = 11.sp,
                        color = Gris
                    )
                    Text(
                        text = totalBuild.formatearMoneda(moneda),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Negro
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Componentes incluidos en esta configuración de alto rendimiento:",
                fontSize = 12.sp,
                color = Gris,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Lista tipo catálogo de los 8 componentes
            piezas.forEach { pieza ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Blanco)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = pieza.imagenUrl.ifBlank { pieza.imagenRes },
                                contentDescription = pieza.nombre,
                                placeholder = painterResource(pieza.imagenRes),
                                error = painterResource(pieza.imagenRes),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pieza.categoria.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Gris,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = pieza.nombre,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Negro,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = pieza.detalle,
                                fontSize = 11.sp,
                                color = Gris,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = pieza.precioUsd.formatearMoneda(moneda),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Negro
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            BotonPrincipal(
                texto = "Armar una PC similar",
                onClick = onIrAlArmador
            )
        }
    }
}

@Composable
fun CabeceraInicio(
    nombre: String,
    onPerfilClick: () -> Unit
) {
    val inicial = nombre.firstOrNull()?.uppercase() ?: "V"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Hola, $nombre",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Negro
        )

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Negro)
                .clickable { onPerfilClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = inicial,
                color = Fondo,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun BuscadorInicio(
    valor: String,
    onValueChange: (String) -> Unit
) {
    TextField(
        value = valor,
        onValueChange = onValueChange,
        placeholder = {
            Text("Buscar piezas o ensambles", color = Gris)
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Buscar",
                tint = Gris
            )
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Blanco,
            unfocusedContainerColor = Blanco,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = Negro,
            unfocusedTextColor = Negro
        )
    )
}

@Composable
fun EnsambleDestacado(
    moneda: String = "USD",
    onVerEnsamble: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        )
    ) {
        Image(
            painter = painterResource(R.drawable.pc_gamer),
            contentDescription = "Computadora gamer",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Ensamble del mes",
                color = Gris,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Neon Overkill",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Negro
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Ryzen 9 9950X, RTX 5090 y 64 GB DDR5. 240 FPS en 4K.",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = Gris
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = 3850.0.formatearMoneda(moneda),
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Negro
            )

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onVerEnsamble,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Negro,
                    contentColor = Fondo
                )
            ) {
                Text(
                    text = "Ver ensamble",
                    color = Fondo,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun EnsambleItem(
    imagen: Int,
    titulo: String,
    descripcion: String,
    precio: String = "",
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(imagen),
            contentDescription = titulo,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = titulo,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Negro
            )

            Text(
                text = descripcion,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = Gris
            )
        }

        if (precio.isNotEmpty()) {
            Text(
                text = precio,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Negro
            )
        } else {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Ver detalle",
                modifier = Modifier.size(20.dp),
                tint = Gris
            )
        }
    }
}

@Composable
fun MenuInferior(
    rutaActual: String = "home",
    onInicioClick: () -> Unit = {},
    onCatalogoClick: () -> Unit = {},
    onArmarClick: () -> Unit = {},
    onCarritoClick: () -> Unit = {}
) {
    val esOscuro = LocalTemaOscuro.current
    NavigationBar(
        containerColor = if (esOscuro) Color(0xFF161920) else Color(0xFFEBEDF0),
        tonalElevation = 0.dp
    ) {
        MenuItem(
            icono = Icons.Outlined.Home,
            titulo = "Inicio",
            seleccionado = rutaActual == "home",
            onClick = onInicioClick
        )

        MenuItem(
            icono = Icons.Outlined.GridView,
            titulo = "Catálogo",
            seleccionado = rutaActual == "catalogo",
            onClick = onCatalogoClick
        )

        MenuItem(
            icono = Icons.Outlined.Layers,
            titulo = "Armar",
            seleccionado = rutaActual == "ensamble",
            onClick = onArmarClick
        )

        MenuItem(
            icono = Icons.Outlined.ShoppingBag,
            titulo = "Carrito",
            seleccionado = rutaActual == "carrito",
            onClick = onCarritoClick
        )
    }
}

@Composable
fun RowScope.MenuItem(
    icono: ImageVector,
    titulo: String,
    seleccionado: Boolean = false,
    onClick: () -> Unit = {}
) {
    val esOscuro = LocalTemaOscuro.current
    NavigationBarItem(
        selected = seleccionado,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = icono,
                contentDescription = titulo
            )
        },
        label = {
            Text(text = titulo, fontSize = 12.sp)
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Negro,
            selectedTextColor = Negro,
            unselectedIconColor = Gris,
            unselectedTextColor = Gris,
            indicatorColor = if (esOscuro) Color(0xFF2A2F3A) else Color(0xFFD2D6DD)
        )
    )
}