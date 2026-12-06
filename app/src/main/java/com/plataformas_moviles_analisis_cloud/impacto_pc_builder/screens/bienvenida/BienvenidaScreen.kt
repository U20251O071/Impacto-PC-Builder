package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.bienvenida

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*

private data class SlideBienvenida(
    val icono: ImageVector,
    val titulo: String,
    val subtitulo: String
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BienvenidaScreen(
    onComenzar: () -> Unit
) {
    val slides = listOf(
        SlideBienvenida(
            icono = Icons.Outlined.Memory,
            titulo = "Arma tu PC a medida",
            subtitulo = "Explora el catálogo actualizado de Importaciones Impacto y selecciona cada pieza según tu presupuesto."
        ),
        SlideBienvenida(
            icono = Icons.Outlined.CheckCircle,
            titulo = "Compatibilidad garantizada",
            subtitulo = "Nuestro asistente verifica socket, memoria RAM, consumo eléctrico y espacio del gabinete en tiempo real."
        ),
        SlideBienvenida(
            icono = Icons.Outlined.Build,
            titulo = "Guarda, comparte y compra",
            subtitulo = "Publica tus configuraciones en la comunidad o finaliza tu pedido directamente desde la app."
        )
    )

    val pagerState = rememberPagerState(pageCount = { slides.size })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onComenzar) {
                Text("Omitir", color = Gris, fontWeight = FontWeight.SemiBold)
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            val slide = slides[page]
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .background(Blanco, RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = slide.icono,
                        contentDescription = slide.titulo,
                        modifier = Modifier.size(54.dp),
                        tint = Negro
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = slide.titulo,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Negro,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = slide.subtitulo,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = Gris,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(slides.size) { index ->
                val seleccionado = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .width(if (seleccionado) 24.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (seleccionado) Negro else Color(0xFF9FA5AE))
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        BotonPrincipal(
            texto = "Comenzar",
            onClick = onComenzar
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}