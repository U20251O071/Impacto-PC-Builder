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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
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
    val uiState by viewModel.uiState.collectAsState()
    val categorias = listOf("TODAS", "CPU", "MOTHERBOARD", "RAM", "GPU", "STORAGE", "PSU", "CASE", "COOLER")

    val listaFiltrada = uiState.componentes.filter { comp ->
        val matchCat = uiState.categoriaActiva == "TODAS" || comp.categoria.equals(uiState.categoriaActiva, true)
        val matchText = uiState.busqueda.isBlank() ||
                comp.nombre.contains(uiState.busqueda, ignoreCase = true) ||
                comp.marca.contains(uiState.busqueda, ignoreCase = true)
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
            Text(
                text = "Catálogo de piezas",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = Negro
            )

            Spacer(modifier = Modifier.height(12.dp))

            TextField(
                value = uiState.busqueda,
                onValueChange = viewModel::onBusquedaChange,
                placeholder = { Text("Buscar procesador, gráfica, RAM...", color = Gris) },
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
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mostrar solo compatibles con mi ensamble",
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
private fun ComponenteCatalogoCard(
    componente: Componente,
    compatible: Boolean,
    onAgregarEnsamble: () -> Unit,
    onAgregarCarrito: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${componente.categoria} • ${componente.marca}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gris
                )
                if (compatible) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Compatible",
                            tint = Color(0xFF1E7E34),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Compatible", fontSize = 11.sp, color = Color(0xFF1E7E34), fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = componente.nombre,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Negro
            )

            Text(
                text = componente.especificacion,
                fontSize = 13.sp,
                color = Gris
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$${String.format("%.2f", componente.precio)}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Negro
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onAgregarCarrito,
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Outlined.ShoppingBag, contentDescription = "Carrito", modifier = Modifier.size(16.dp), tint = Negro)
                    }

                    Button(
                        onClick = onAgregarEnsamble,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Negro),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Armar", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Añadir", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}