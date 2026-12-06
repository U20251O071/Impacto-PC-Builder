package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.compartir

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Ensamble
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.EnsambleRepository
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.BuilderStateManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.CategoriaSlot
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.SessionManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEvent
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompartirBuildViewModel @Inject constructor(
    val builderStateManager: BuilderStateManager,
    private val ensambleRepository: EnsambleRepository,
    private val sessionManager: SessionManager,
    private val eventBus: UiEventBus
) : ViewModel() {

    fun publicarEnComunidad(nombre: String, descripcion: String, onSuccess: () -> Unit) {
        val slots = builderStateManager.slots.value
        if (slots.isEmpty()) {
            viewModelScope.launch {
                eventBus.sendEvent(UiEvent.MostrarMensaje("Agrega piezas a tu ensamble antes de publicar"))
            }
            return
        }
        viewModelScope.launch {
            val user = sessionManager.usuarioActual.value
            val nuevo = Ensamble(
                idUsuario = user?.id ?: "USR-001",
                autorNombre = user?.nombre ?: "Builder",
                nombre = nombre.ifBlank { "Build Custom" },
                descripcion = descripcion.ifBlank { "${slots.size} piezas seleccionadas" },
                piezas = slots.values.map { it.nombre },
                cantidadPiezas = slots.size,
                total = slots.values.sumOf { it.precio },
                publicado = true,
                votos = 1
            )
            ensambleRepository.insertarEnsamble(nuevo)
                .onSuccess {
                    eventBus.sendEvent(UiEvent.MostrarMensaje("¡Publicado en la comunidad!"))
                    onSuccess()
                }
                .onFailure {
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Error al publicar ensamble"))
                }
        }
    }
}

@Composable
fun CompartirBuildScreen(
    viewModel: CompartirBuildViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val slots: Map<CategoriaSlot, Componente> by viewModel.builderStateManager.slots.collectAsState()
    var titulo by remember { mutableStateOf("Mi Setup Gamer 2026") }
    var notas by remember { mutableStateOf("Configuración optimizada en Importaciones Impacto.") }
    val total = slots.values.sumOf { it.precio }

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
            Text("Compartir Build", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Negro)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Resumen de configuración", fontSize = 12.sp, color = Gris)
                Text(titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Negro)
                Spacer(modifier = Modifier.height(8.dp))
                if (slots.isEmpty()) {
                    Text("Aún no has seleccionado piezas en el Armador.", fontSize = 13.sp, color = Gris)
                } else {
                    slots.forEach { (slot, comp) ->
                        Text("• ${slot.clave}: ${comp.nombre}", fontSize = 13.sp, color = Negro)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Total estimado: $${String.format("%.2f", total)}", fontWeight = FontWeight.Black, color = Negro)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        CampoTexto(titulo = "Nombre del ensamble", placeholder = "Ej. Beast 4K", valor = titulo, onValueChange = { titulo = it })
        Spacer(modifier = Modifier.height(12.dp))
        CampoTexto(titulo = "Descripción", placeholder = "Comenta el uso principal", valor = notas, onValueChange = { notas = it })

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { viewModel.publicarEnComunidad(titulo, notas, onSuccess = onBack) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Negro)
        ) {
            Icon(Icons.Outlined.Public, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Publicar en la comunidad", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                val resumen = buildString {
                    appendLine("🖥️ $titulo - Importaciones Impacto")
                    slots.forEach { (s, c) -> appendLine("- ${s.clave}: ${c.nombre} ($${c.precio})") }
                    append("Total: $${String.format("%.2f", total)}")
                }
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, resumen)
                }
                context.startActivity(Intent.createChooser(intent, "Compartir build"))
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(30.dp)
        ) {
            Icon(Icons.Outlined.Share, contentDescription = null, tint = Negro)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Compartir enlace / texto", color = Negro, fontWeight = FontWeight.Bold)
        }
    }
}