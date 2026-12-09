package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Pedido
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.ComponenteRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.PedidoRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.BuilderStateManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.SessionManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEvent
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FinalizarCompraViewModel @Inject constructor(
    val builderStateManager: BuilderStateManager,
    private val pedidoRepository: PedidoRepository,
    private val componenteRepository: ComponenteRepository,
    private val sessionManager: SessionManager,
    private val eventBus: UiEventBus
) : ViewModel() {

    val moneda = sessionManager.monedaActual
    var isProcessing by mutableStateOf(false)

    fun confirmarPedido(
        direccion: String,
        metodoEntrega: String,
        metodoPago: String,
        onSuccess: () -> Unit
    ) {
        val items = builderStateManager.carrito.value
        val subtotal = items.sumOf { it.precio }
        val envio = if (metodoEntrega == "Delivery") 15.0 else 0.0
        val user = sessionManager.usuarioActual.value

        viewModelScope.launch {
            isProcessing = true
            val pedido = Pedido(
                idUsuario = user?.id ?: "USR-001",
                direccion = direccion,
                metodoEntrega = metodoEntrega,
                metodoPago = metodoPago,
                items = items.map { it.nombre },
                subtotal = subtotal,
                costoEnvio = envio,
                total = subtotal + envio,
                estado = "Confirmado"
            )
            pedidoRepository.insertarPedido(pedido)
                .onSuccess {
                    val cantidadesPorId = items.groupingBy { it.id }.eachCount()
                    items.distinctBy { it.id }.forEach { comp ->
                        if (comp.id.isNotBlank()) {
                            val comprado = cantidadesPorId[comp.id] ?: 1
                            val nuevoStock = (comp.stock - comprado).coerceAtLeast(0)
                            componenteRepository.actualizarComponente(
                                comp.id,
                                comp.copy(stock = nuevoStock)
                            )
                        }
                    }

                    isProcessing = false
                    builderStateManager.vaciarCarrito()
                    eventBus.sendEvent(UiEvent.MostrarMensaje("¡Pedido confirmado y stock actualizado en AWS!"))
                    onSuccess()
                }
                .onFailure {
                    isProcessing = false
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Error al procesar pedido"))
                }
        }
    }
}

@Composable
fun FinalizarCompraScreen(
    viewModel: FinalizarCompraViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onCompraExitosa: () -> Unit = {}
) {
    val items: List<Componente> by viewModel.builderStateManager.carrito.collectAsState()
    val moneda by viewModel.moneda.collectAsState()
    var direccion by remember { mutableStateOf("Av. Primavera 2390, Santiago de Surco, Lima") }
    var metodoEntrega by remember { mutableStateOf("Delivery") }
    var metodoPago by remember { mutableStateOf("Tarjeta") }

    val subtotal = items.sumOf { it.precio }
    val envio = if (metodoEntrega == "Delivery") 15.0 else 0.0
    val total = subtotal + envio

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Negro)
            }
            Text("Finalizar compra", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Negro)
        }

        Spacer(modifier = Modifier.height(12.dp))

        CampoTexto(
            titulo = "Dirección de entrega",
            placeholder = "Ingresa tu dirección",
            valor = direccion,
            onValueChange = { direccion = it }
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text("Método de entrega", fontWeight = FontWeight.Bold, color = Negro)
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Delivery", "Recojo en tienda").forEach { opcion ->
                val sel = metodoEntrega == opcion
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (sel) Negro else Blanco)
                        .clickable { metodoEntrega = opcion }
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(opcion, color = if (sel) Color.White else Negro, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Método de pago", fontWeight = FontWeight.Bold, color = Negro)
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Tarjeta", "Yape / Plin").forEach { pago ->
                val sel = metodoPago == pago
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (sel) Negro else Blanco)
                        .clickable { metodoPago = pago }
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(pago, color = if (sel) Color.White else Negro, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Subtotal", color = Gris)
                    Text(subtotal.formatearMoneda(moneda), color = Negro)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Envío", color = Gris)
                    Text(envio.formatearMoneda(moneda), color = Negro)
                }
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total a pagar", fontWeight = FontWeight.Bold, color = Negro)
                    Text(total.formatearMoneda(moneda), fontWeight = FontWeight.Black, fontSize = 20.sp, color = Negro)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (viewModel.isProcessing) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Negro)
            }
        } else {
            BotonPrincipal(texto = "Pagar ahora") {
                viewModel.confirmarPedido(direccion, metodoEntrega, metodoPago, onSuccess = onCompraExitosa)
            }
        }
    }
}