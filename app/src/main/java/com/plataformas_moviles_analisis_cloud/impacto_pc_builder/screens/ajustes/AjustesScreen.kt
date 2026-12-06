package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.ajustes

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.UsuarioRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.SessionManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEvent
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AjustesViewModel @Inject constructor(
    val sessionManager: SessionManager,
    private val usuarioRepository: UsuarioRepository,
    private val eventBus: UiEventBus
) : ViewModel() {

    fun guardarCambios(nombre: String, direccion: String, moneda: String, onDone: () -> Unit) {
        val actual = sessionManager.usuarioActual.value ?: return
        viewModelScope.launch {
            val actualizado = actual.copy(nombre = nombre, direccion = direccion, moneda = moneda)
            usuarioRepository.actualizarUsuario(actual.id, actualizado)
                .onSuccess {
                    sessionManager.iniciarSesion(it)
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Ajustes guardados en AWS"))
                    onDone()
                }
                .onFailure {
                    eventBus.sendEvent(UiEvent.MostrarMensaje("No se pudo actualizar perfil"))
                }
        }
    }
}

@Composable
fun AjustesScreen(
    viewModel: AjustesViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val usuario by viewModel.sessionManager.usuarioActual.collectAsState()
    var nombre by remember(usuario) { mutableStateOf(usuario?.nombre ?: "") }
    var direccion by remember(usuario) { mutableStateOf(usuario?.direccion ?: "Av. Primavera 2390, Lima") }
    var moneda by remember(usuario) { mutableStateOf(usuario?.moneda ?: "USD") }
    var notifCompatibilidad by remember { mutableStateOf(true) }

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
            Text("Ajustes", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Negro)
        }

        Spacer(modifier = Modifier.height(16.dp))

        CampoTexto(titulo = "Nombre completo", placeholder = "Tu nombre", valor = nombre, onValueChange = { nombre = it })
        Spacer(modifier = Modifier.height(14.dp))
        CampoTexto(titulo = "Dirección predeterminada", placeholder = "Tu dirección", valor = direccion, onValueChange = { direccion = it })

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Alertas de compatibilidad", fontWeight = FontWeight.SemiBold, color = Negro)
                    Switch(checked = notifCompatibilidad, onCheckedChange = { notifCompatibilidad = it })
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Moneda preferida", fontWeight = FontWeight.SemiBold, color = Negro)
                    TextButton(onClick = { moneda = if (moneda == "USD") "PEN" else "USD" }) {
                        Text(moneda, fontWeight = FontWeight.Black, color = Negro)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        BotonPrincipal(texto = "Guardar cambios") {
            viewModel.guardarCambios(nombre, direccion, moneda, onDone = onBack)
        }
    }
}