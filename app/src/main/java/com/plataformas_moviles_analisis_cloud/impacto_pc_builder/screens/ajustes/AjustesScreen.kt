package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.ajustes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesScreen(
    viewModel: AjustesViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val moneda by viewModel.monedaActual.collectAsState()
    val temaActual by viewModel.temaActual.collectAsState()
    var notificacionesActivas by remember { mutableStateOf(true) }

    Scaffold(
        containerColor = Fondo,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Ajustes",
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
            // --- MONEDA FAVORITA ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Blanco)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Moneda favorita",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Negro
                    )
                    Text(
                        text = "Elige cómo visualizar los precios en el catálogo, ensamble y carrito.",
                        fontSize = 12.sp,
                        color = Gris
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val esUsd = !moneda.esMonedaSoles()
                        FilterChip(
                            selected = esUsd,
                            onClick = { viewModel.cambiarMoneda("USD") },
                            label = {
                                Text(
                                    text = "Dólares ($ USD)",
                                    fontWeight = if (esUsd) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            leadingIcon = if (esUsd) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = Negro,
                                selectedContainerColor = Negro,
                                selectedLabelColor = Fondo,
                                selectedLeadingIconColor = Fondo
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        FilterChip(
                            selected = !esUsd,
                            onClick = { viewModel.cambiarMoneda("PEN") },
                            label = {
                                Text(
                                    text = "Soles (S/ PEN)",
                                    fontWeight = if (!esUsd) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            leadingIcon = if (!esUsd) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = Negro,
                                selectedContainerColor = Negro,
                                selectedLabelColor = Fondo,
                                selectedLeadingIconColor = Fondo
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Tipo de cambio aplicado: 1 USD = S/ ${String.format("%.2f", TIPO_CAMBIO_USD_PEN)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Gris
                    )
                }
            }

            // --- APARIENCIA ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Blanco)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Apariencia",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Negro
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("Claro", "Oscuro").forEach { opcion ->
                            val seleccionado = temaActual.equals(opcion, ignoreCase = true)
                            FilterChip(
                                selected = seleccionado,
                                onClick = { viewModel.cambiarTema(opcion) },
                                label = {
                                    Text(
                                        text = "Modo $opcion",
                                        fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                leadingIcon = if (seleccionado) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    labelColor = Negro,
                                    selectedContainerColor = Negro,
                                    selectedLabelColor = Fondo,
                                    selectedLeadingIconColor = Fondo
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // --- NOTIFICACIONES ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Blanco)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Alertas de stock y pedidos",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Negro
                        )
                        Text(
                            text = "Recibir avisos cuando cambie el estado de tus compras",
                            fontSize = 12.sp,
                            color = Gris
                        )
                    }
                    Switch(
                        checked = notificacionesActivas,
                        onCheckedChange = { notificacionesActivas = it },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = Negro,
                            checkedThumbColor = Fondo
                        )
                    )
                }
            }

            // --- INFORMACIÓN ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Blanco)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Importaciones Impacto PC Builder",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Negro
                    )
                    Text(
                        text = "Versión 1.0 • Conectado a AWS DynamoDB",
                        fontSize = 12.sp,
                        color = Gris
                    )
                }
            }
        }
    }
}