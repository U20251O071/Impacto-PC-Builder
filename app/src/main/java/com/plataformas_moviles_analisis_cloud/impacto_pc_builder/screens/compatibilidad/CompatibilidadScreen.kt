package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.compatibilidad

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.BuilderStateManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.CategoriaSlot
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CompatibilidadViewModel @Inject constructor(
    val builderStateManager: BuilderStateManager
) : ViewModel()

@Composable
fun CompatibilidadScreen(
    viewModel: CompatibilidadViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val slots: Map<CategoriaSlot, Componente> by viewModel.builderStateManager.slots.collectAsState()
    val alertas = remember(slots) { viewModel.builderStateManager.evaluarCompatibilidad(slots) }
    val consumoTotal = slots.values.sumOf { it.consumoWatts }
    val potenciaFuente = slots.values.sumOf { it.potenciaWatts }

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
            Text(
                text = "Compatibilidad técnica",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Negro
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Balance energético estimado", fontSize = 13.sp, color = Gris)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$consumoTotal W / ${if (potenciaFuente > 0) "$potenciaFuente W PSU" else "Sin PSU"}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Negro
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        alertas.forEach { alerta ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Blanco)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (alerta.esCompatible) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (alerta.esCompatible) Color(0xFF1E7E34) else Color(0xFFD93025),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = alerta.titulo,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Negro
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = alerta.detalle,
                            fontSize = 13.sp,
                            color = Gris
                        )
                    }
                }
            }
        }
    }
}