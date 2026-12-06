package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    estaLogueado: Boolean,
    onNavigateToHome: () -> Unit,
    onNavigateToBienvenida: () -> Unit
) {
    var iniciarAnimacion by remember { mutableStateOf(false) }

    val escala by animateFloatAsState(
        targetValue = if (iniciarAnimacion) 1f else 0.75f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "escalaLogo"
    )
    val opacidad by animateFloatAsState(
        targetValue = if (iniciarAnimacion) 1f else 0f,
        animationSpec = tween(durationMillis = 650),
        label = "opacidadLogo"
    )

    LaunchedEffect(Unit) {
        iniciarAnimacion = true
        delay(1600L)
        if (estaLogueado) {
            onNavigateToHome()
        } else {
            onNavigateToBienvenida()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111317))
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(escala)
                .alpha(opacidad)
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .background(Color.White, RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Memory,
                    contentDescription = "Logo Impacto PC Builder",
                    tint = Color(0xFF111317),
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "IMPACTO",
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp,
                color = Color.White
            )

            Text(
                text = "PC BUILDER",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 4.sp,
                color = Color(0xFF9AA2AE)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 3.dp,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Cargando catálogo y compatibilidad...",
                fontSize = 12.sp,
                color = Color(0xFF8C94A0)
            )
        }
    }
}