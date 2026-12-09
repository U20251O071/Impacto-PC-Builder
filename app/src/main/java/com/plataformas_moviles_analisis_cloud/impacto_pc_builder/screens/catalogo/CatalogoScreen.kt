package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.catalogo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.home.MenuInferior

@Composable

fun CatalogoScreen(
    viewModel: CatalogoViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit = {},
    onNavigateToEnsamble: () -> Unit = {},
    onNavigateToCarrito: () -> Unit = {}
) {
    val moneda by viewModel.moneda.collectAsState()
    var componenteDetalle by remember { mutableStateOf<Componente?>(null) }

    LaunchedEffect(Unit) {
        viewModel.cargarComponentes()
    }

    if (componenteDetalle != null) {
        DetalleComponenteBottomSheet(
            componente = componenteDetalle!!,
            moneda = moneda,
            onDismiss = { componenteDetalle = null },
            onAgregarEnsamble = {
                viewModel.seleccionarParaEnsamble(componenteDetalle!!) {
                    componenteDetalle = null
                    onNavigateToEnsamble()
                }
            },
            onAgregarCarrito = {
                viewModel.agregarAlCarrito(componenteDetalle!!)
                componenteDetalle = null
            }
        )
    }
    val uiState by viewModel.uiState.collectAsState()
    val categorias = listOf("TODAS", "CPU", "MOTHERBOARD", "RAM", "GPU", "STORAGE", "PSU", "CASE", "COOLER")

    val listaFiltrada = uiState.componentes.filter { comp ->
        val matchCat = uiState.categoriaActiva == "TODAS" || comp.categoria.equals(uiState.categoriaActiva, true)
        val matchText = uiState.busqueda.isBlank() ||
                comp.nombre.contains(uiState.busqueda, ignoreCase = true) ||
                comp.marca.contains(uiState.busqueda, ignoreCase = true) ||
                comp.especificacion.contains(uiState.busqueda, ignoreCase = true)
        val matchCompat = !uiState.soloCompatibles || viewModel.esCompatibleConEnsamble(comp)
        matchCat && matchText && matchCompat
    }

    Scaffold(
        containerColor = Fondo,
        bottomBar = {
            MenuInferior(
                rutaActual = "catalogo",
                onInicioClick = onNavigateToHome,
                onCatalogoClick = {},
                onArmarClick = onNavigateToEnsamble,
                onCarritoClick = onNavigateToCarrito
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "Catálogo",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Negro
                )
                Text(
                    text = "${listaFiltrada.size} piezas",
                    fontSize = 13.sp,
                    color = Gris,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            TextField(
                value = uiState.busqueda,
                onValueChange = viewModel::onBusquedaChange,
                placeholder = { Text("Buscar DDR4, DDR5, RTX, Ryzen...", color = Gris) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar", tint = Gris) },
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

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categorias.forEach { cat ->
                    val activo = uiState.categoriaActiva == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (activo) Negro else Blanco)
                            .clickable { viewModel.onCategoriaChange(cat) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (activo) Color.White else Negro,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Solo compatibles con mi ensamble",
                    fontSize = 13.sp,
                    color = Gris
                )
                Switch(
                    checked = uiState.soloCompatibles,
                    onCheckedChange = viewModel::onSoloCompatiblesChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Negro
                    )
                )
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Negro)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(listaFiltrada) { comp ->
                        ComponenteCatalogoCard(
                            componente = comp,
                            compatible = viewModel.esCompatibleConEnsamble(comp),
                            onAgregarEnsamble = {
                                viewModel.seleccionarParaEnsamble(comp, onDone = onNavigateToEnsamble)
                            },
                            onAgregarCarrito = {
                                viewModel.agregarAlCarrito(comp)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ComponenteCatalogoCard(
    componente: Componente,
    moneda: String = LocalMoneda.current,
    compatible: Boolean = true,
    onVerDetalle: (Componente) -> Unit = {},
    onAgregarEnsamble: () -> Unit,
    onAgregarCarrito: () -> Unit
) {
    val agotado = componente.stock <= 0
    val fallbackDrawable = when (componente.categoria.uppercase()) {
        "MOTHERBOARD" -> R.drawable.placa_madre
        "GPU" -> R.drawable.tarjeta_grafica
        else -> R.drawable.pc_gamer
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onVerDetalle(componente) },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = componente.imagenUrl,
                contentDescription = componente.nombre,
                placeholder = painterResource(fallbackDrawable),
                error = painterResource(fallbackDrawable),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .padding(6.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${componente.categoria} • ${componente.marca}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gris
                    )
                    Text(
                        text = if (agotado) "AGOTADO" else "Stock: ${componente.stock}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (agotado) Color(0xFFD93025) else Color(0xFF1E7E34),
                        modifier = Modifier
                            .background(
                                if (agotado) Color(0xFFFDECEA) else Color(0xFFE6F4EA),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = componente.nombre,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Negro
                )

                Text(
                    text = componente.especificacion,
                    fontSize = 12.sp,
                    color = Gris,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = componente.precio.formatearMoneda(moneda),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = if (agotado) Gris else Negro
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onAgregarEnsamble,
                        enabled = !agotado,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Negro),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(if (agotado) "Sin stock" else "Armar", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = onAgregarCarrito,
                        enabled = !agotado,
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Carrito", fontSize = 12.sp, color = if (agotado) Gris else Negro)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleComponenteBottomSheet(
    componente: Componente,
    moneda: String,
    onDismiss: () -> Unit,
    onAgregarEnsamble: () -> Unit,
    onAgregarCarrito: () -> Unit
) {
    val agotado = componente.stock <= 0
    val fallbackDrawable = when (componente.categoria.uppercase()) {
        "MOTHERBOARD" -> R.drawable.placa_madre
        "GPU" -> R.drawable.tarjeta_grafica
        else -> R.drawable.pc_gamer
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Blanco
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = componente.imagenUrl,
                    contentDescription = componente.nombre,
                    placeholder = painterResource(fallbackDrawable),
                    error = painterResource(fallbackDrawable),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${componente.categoria} • ${componente.marca}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gris
                )
                Text(
                    text = if (agotado) "AGOTADO" else "Disponible: ${componente.stock} uds.",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (agotado) Color(0xFFD93025) else Color(0xFF1E7E34)
                )
            }

            Text(
                text = componente.nombre,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Negro
            )

            Text(
                text = componente.especificacion,
                fontSize = 13.sp,
                color = Gris
            )

            // Ficha técnica estructurada
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Fondo)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Especificaciones técnicas", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Negro)
                    if (componente.socket.isNotBlank()) FilaSpec("Socket", componente.socket)
                    if (componente.tipoRam.isNotBlank()) FilaSpec("Tipo de Memoria", componente.tipoRam)
                    if (componente.formato.isNotBlank()) FilaSpec("Formato", componente.formato)
                    if (componente.consumoWatts > 0) FilaSpec("Consumo estimado", "${componente.consumoWatts} W")
                    if (componente.potenciaWatts > 0) FilaSpec("Potencia nominal", "${componente.potenciaWatts} W")
                    if (componente.largoMm > 0) FilaSpec("Longitud / Espacio", "${componente.largoMm} mm")
                }
            }

            Text(
                text = componente.precio.formatearMoneda(moneda),
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = Negro
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAgregarEnsamble,
                    enabled = !agotado,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Negro)
                ) {
                    Text(if (agotado) "Agotado" else "Añadir al ensamble", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onAgregarCarrito,
                    enabled = !agotado,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("Al carrito", color = if (agotado) Gris else Negro, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FilaSpec(etiqueta: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, fontSize = 12.sp, color = Gris)
        Text(valor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Negro)
    }
}