package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.compartir

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.BuilderStateManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.SessionManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEvent
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompartirBuildViewModel @Inject constructor(
    val builderStateManager: BuilderStateManager,
    sessionManager: SessionManager,
    private val eventBus: UiEventBus
) : ViewModel() {

    val moneda = sessionManager.monedaActual
    val usuarioActual = sessionManager.usuarioActual

    fun notificarCopiado() {
        viewModelScope.launch {
            eventBus.sendEvent(UiEvent.MostrarMensaje("Cotización copiada al portapapeles"))
        }
    }

    fun generarTextoProforma(
        nombreBuild: String,
        piezas: List<Componente>,
        moneda: String,
        nombreCliente: String?
    ): String {
        val total = piezas.sumOf { it.precio }
        val consumoTotal = piezas.sumOf { it.consumoWatts }
        val titulo = nombreBuild.trim().ifBlank { "Mi Ensamble PC" }

        return buildString {
            appendLine("🖥️ *COTIZACIÓN PC — IMPORTACIONES IMPACTO*")
            appendLine("📋 *Proyecto:* $titulo")
            if (!nombreCliente.isNullOrBlank()) {
                appendLine("👤 *Cliente:* $nombreCliente")
            }
            appendLine("────────────────────────")
            if (piezas.isEmpty()) {
                appendLine("• Aún no hay componentes seleccionados.")
            } else {
                piezas.forEach { comp ->
                    appendLine("• *[${comp.categoria}]* ${comp.nombre}")
                    appendLine("   ${comp.precio.formatearMoneda(moneda)}")
                }
            }
            appendLine("────────────────────────")
            appendLine("⚡ *Consumo estimado:* $consumoTotal W")
            appendLine("💰 *TOTAL ESTIMADO:* ${total.formatearMoneda(moneda)}")
            if (moneda.esMonedaSoles()) {
                appendLine("_(Tipo de cambio referencial: 1 USD = S/ ${String.format("%.2f", TIPO_CAMBIO_USD_PEN)})_")
            }
            append("Generado desde Impacto PC Builder App")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompartirBuildScreen(
    viewModel: CompartirBuildViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val slots by viewModel.builderStateManager.slots.collectAsState()
    val moneda by viewModel.moneda.collectAsState()
    val usuario by viewModel.usuarioActual.collectAsState()

    val piezasSeleccionadas = remember(slots) { slots.values.filterNotNull() }
    val total = piezasSeleccionadas.sumOf { it.precio }
    val consumoTotal = piezasSeleccionadas.sumOf { it.consumoWatts }

    var nombreBuild by remember { mutableStateOf("Mi PC Gamer 2026") }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val textoProforma = remember(nombreBuild, piezasSeleccionadas, moneda, usuario) {
        viewModel.generarTextoProforma(
            nombreBuild = nombreBuild,
            piezas = piezasSeleccionadas,
            moneda = moneda,
            nombreCliente = usuario?.nombre
        )
    }

    Scaffold(
        containerColor = Fondo,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Compartir cotización",
                        fontWeight = FontWeight.Black,
                        color = Negro
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Negro
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Fondo)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CampoTexto(
                titulo = "Nombre del ensamble",
                placeholder = "Ej. Workstation Edición 4K",
                valor = nombreBuild,
                onValueChange = { nombreBuild = it }
            )

            // Tarjeta resumen estilo proforma
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Blanco)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PROFORMA OFICIAL",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                color = Gris
                            )
                            Text(
                                text = nombreBuild.ifBlank { "Mi Ensamble PC" },
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black,
                                color = Negro
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Fondo
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = Negro,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "$consumoTotal W",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Negro
                                )
                            }
                        }
                    }

                    HorizontalDivider()

                    if (piezasSeleccionadas.isEmpty()) {
                        Text(
                            text = "No has asignado componentes todavía. Ve a la pestaña Armar para elegir tus piezas.",
                            fontSize = 13.sp,
                            color = Gris
                        )
                    } else {
                        piezasSeleccionadas.forEach { comp ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = comp.categoria,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Gris
                                    )
                                    Text(
                                        text = comp.nombre,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Negro
                                    )
                                }
                                Text(
                                    text = comp.precio.formatearMoneda(moneda),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Negro
                                )
                            }
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Total estimado",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Gris
                            )
                            if (moneda.esMonedaSoles()) {
                                Text(
                                    text = "TC: S/ ${String.format("%.2f", TIPO_CAMBIO_USD_PEN)}",
                                    fontSize = 11.sp,
                                    color = Gris
                                )
                            }
                        }
                        Text(
                            text = total.formatearMoneda(moneda),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Negro
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Cotización PC - $nombreBuild")
                        putExtra(Intent.EXTRA_TEXT, textoProforma)
                    }
                    val shareIntent = Intent.createChooser(sendIntent, "Compartir cotización vía...")
                    context.startActivity(shareIntent)
                },
                enabled = piezasSeleccionadas.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Negro)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Compartir por WhatsApp / Apps",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            OutlinedButton(
                onClick = {
                    clipboardManager.setText(AnnotatedString(textoProforma))
                    viewModel.notificarCopiado()
                },
                enabled = piezasSeleccionadas.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(26.dp)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Negro)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Copiar texto de cotización",
                    color = Negro,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}