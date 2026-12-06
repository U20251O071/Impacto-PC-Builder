package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Pedido
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Usuario
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.PedidoRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PerfilViewModel @Inject constructor(
    val sessionManager: SessionManager,
    private val pedidoRepository: PedidoRepository
) : ViewModel() {

    var pedidos by mutableStateOf<List<Pedido>>(emptyList())

    init {
        viewModelScope.launch {
            pedidoRepository.getPedidos().onSuccess { lista ->
                val userId = sessionManager.usuarioActual.value?.id
                pedidos = if (userId != null) lista.filter { it.idUsuario == userId } else lista
            }
        }
    }
}

@Composable
fun PerfilScreen(
    viewModel: PerfilViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onNavigateToAjustes: () -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    val usuario: Usuario? by viewModel.sessionManager.usuarioActual.collectAsState()
    val nombre = usuario?.nombre?.ifBlank { "Usuario Impacto" } ?: "Usuario Impacto"
    val correo = usuario?.correo?.ifBlank { "usuario@impacto.com.pe" } ?: "usuario@impacto.com.pe"
    val inicial = nombre.firstOrNull()?.uppercase() ?: "U"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Negro)
            }
            Text("Mi Perfil", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Negro)
            IconButton(onClick = onNavigateToAjustes) {
                Icon(Icons.Outlined.Settings, contentDescription = "Ajustes", tint = Negro)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(80.dp).background(Negro, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(inicial, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(nombre, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Negro)
            Text(correo, fontSize = 14.sp, color = Gris)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Historial de pedidos", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Negro)
        Spacer(modifier = Modifier.height(8.dp))

        if (viewModel.pedidos.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Blanco)
            ) {
                Text(
                    text = "Aún no tienes pedidos registrados en AWS.",
                    modifier = Modifier.padding(16.dp),
                    color = Gris,
                    fontSize = 13.sp
                )
            }
        } else {
            viewModel.pedidos.forEach { pedido ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Blanco)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(pedido.id.ifBlank { "PEDIDO" }, fontWeight = FontWeight.Bold, color = Negro)
                            Text(pedido.estado, color = Color(0xFF1E7E34), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                        Text("${pedido.items.size} productos • ${pedido.metodoPago}", fontSize = 13.sp, color = Gris)
                        Text("Total: $${String.format("%.2f", pedido.total)}", fontWeight = FontWeight.Black, color = Negro)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        OutlinedButton(
            onClick = {
                viewModel.sessionManager.cerrarSesion()
                onCerrarSesion()
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(30.dp)
        ) {
            Text("Cerrar sesión", color = Color(0xFFD93025), fontWeight = FontWeight.Bold)
        }
    }
}