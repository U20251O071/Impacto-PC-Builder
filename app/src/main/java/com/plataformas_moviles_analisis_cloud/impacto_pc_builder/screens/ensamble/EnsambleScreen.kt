package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.ensamble

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Share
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
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.CategoriaSlot
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.home.MenuInferior

@Composable
fun EnsambleScreen(
    viewModel: EnsambleViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit = {},
    onNavigateToCatalogo: () -> Unit = {},
    onNavigateToCompatibilidad: () -> Unit = {},
    onNavigateToCompartir: () -> Unit = {},
    onNavigateToCarrito: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = Fondo,
        bottomBar = {
            MenuInferior(
                rutaActual = "ensamble",
                onInicioClick = onNavigateToHome,
                onCatalogoClick = onNavigateToCatalogo,
                onArmarClick = {},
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Armador de PC",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Negro
                )
                IconButton(onClick = onNavigateToCompartir) {
                    Icon(Icons.Outlined.Share, contentDescription = "Compartir", tint = Negro)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.nombreEnsamble,
                onValueChange = viewModel::onNombreChange,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Blanco,
                    unfocusedContainerColor = Blanco,
                    focusedBorderColor = Negro,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = Negro,
                    unfocusedTextColor = Negro
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Banner de resumen y acceso a Compatibilidad
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToCompatibilidad() },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Negro)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${uiState.slots.size} de 8 piezas • ${uiState.consumoTotalWatts}W est.",
                            color = Color(0xFFB8BEC7),
                            fontSize = 12.sp
                        )
                        Text(
                            text = "$${String.format("%.2f", uiState.precioTotal)}",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (uiState.tieneConflictos) Color(0xFFD93025) else Color(0xFF1E7E34))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (uiState.tieneConflictos) Icons.Default.Warning else Icons.Default.CheckCircle,
                            contentDescription = "Estado",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.tieneConflictos) "Revisar" else "Compatible",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Lista de los 8 Slots
            CategoriaSlot.entries.forEach { slot ->
                val componente = uiState.slots[slot]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            viewModel.irACatalogoPorCategoria(slot.clave, onNavigateToCatalogo)
                        },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Blanco)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = slot.titulo,
                                fontSize = 12.sp,
                                color = Gris,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = componente?.nombre ?: "Seleccionar componente...",
                                fontSize = 15.sp,
                                fontWeight = if (componente != null) FontWeight.Bold else FontWeight.Normal,
                                color = if (componente != null) Negro else Gris
                            )
                            if (componente != null) {
                                Text(
                                    text = "$${String.format("%.2f", componente.precio)}",
                                    fontSize = 13.sp,
                                    color = Negro,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (componente != null) {
                            IconButton(onClick = { viewModel.quitarPieza(slot) }) {
                                Icon(Icons.Default.Close, contentDescription = "Quitar", tint = Gris)
                            }
                        } else {
                            Icon(Icons.Default.Add, contentDescription = "Agregar", tint = Negro)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isSaving) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Negro)
                }
            } else {
                BotonPrincipal(
                    texto = "Guardar ensamble en AWS",
                    onClick = viewModel::guardarEnsambleEnNube
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = { viewModel.enviarTodoAlCarrito(onNavigateToCarrito) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(30.dp)
            ) {
                Text("Comprar todas las piezas", color = Negro, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}