package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.carrito

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.BuilderStateManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.SessionManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.home.MenuInferior
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CarritoViewModel @Inject constructor(
    val builderStateManager: BuilderStateManager,
    sessionManager: SessionManager
) : ViewModel() {
    val moneda = sessionManager.monedaActual
}

@Composable
fun CarritoScreen(
    viewModel: CarritoViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit = {},
    onNavigateToCatalogo: () -> Unit = {},
    onNavigateToEnsamble: () -> Unit = {},
    onNavigateToCheckout: () -> Unit = {}
) {
    val itemsCarrito: List<Componente> by viewModel.builderStateManager.carrito.collectAsState()
    val moneda = LocalMoneda.current
    val subtotal = itemsCarrito.sumOf { it.precio }

    Scaffold(
        containerColor = Fondo,
        bottomBar = {
            MenuInferior(
                rutaActual = "carrito",
                onInicioClick = onNavigateToHome,
                onCatalogoClick = onNavigateToCatalogo,
                onArmarClick = onNavigateToEnsamble,
                onCarritoClick = {}
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Mi Carrito", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Negro)
            Spacer(modifier = Modifier.height(12.dp))

            if (itemsCarrito.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.ShoppingBag, contentDescription = null, modifier = Modifier.size(56.dp), tint = Gris)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Tu carrito está vacío", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Negro)
                        Text("Agrega piezas desde el catálogo o tu ensamble.", fontSize = 13.sp, color = Gris)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(itemsCarrito) { index, comp ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Blanco)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(comp.categoria, fontSize = 11.sp, color = Gris, fontWeight = FontWeight.Bold)
                                    Text(comp.nombre, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Negro)
                                    Text(comp.precio.formatearMoneda(moneda), fontSize = 14.sp, color = Negro)
                                }
                                IconButton(onClick = { viewModel.builderStateManager.quitarDelCarrito(index) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar", tint = Gris)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Blanco)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal (${itemsCarrito.size} productos)", color = Gris)
                            Text(subtotal.formatearMoneda(moneda), fontWeight = FontWeight.Black, fontSize = 18.sp, color = Negro)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        BotonPrincipal(texto = "Continuar compra", onClick = onNavigateToCheckout)
                    }
                }
            }
        }
    }
}