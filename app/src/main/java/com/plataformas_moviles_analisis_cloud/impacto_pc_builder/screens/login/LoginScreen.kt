package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.R

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onLogin: () -> Unit = {},
    onRegister: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            CabeceraLogin()
            Spacer(modifier = Modifier.height(20.dp))

            CampoTexto(
                titulo = "Correo electrónico",
                placeholder = "nombre@correo.com",
                valor = uiState.correo,
                onValueChange = viewModel::onCorreoChange
            )

            Spacer(modifier = Modifier.height(20.dp))

            CampoTexto(
                titulo = "Contraseña",
                placeholder = "Tu contraseña",
                valor = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                esPassword = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = {},
                modifier = Modifier.align(Alignment.End),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "¿Olvidaste tu contraseña?",
                    color = Negro,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textDecoration = TextDecoration.Underline
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Negro)
                }
            } else {
                BotonPrincipal("Iniciar sesión") {
                    viewModel.iniciarSesion(onSuccess = onLogin)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            AccesosAlternativos()
        }

        PieLogin(onRegister)
    }
}

@Composable
fun CabeceraLogin() {

    Text(
        text = "Inicia sesión",
        fontSize = 34.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.8).sp,
        color = Negro
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "Accede para guardar tus ensambles y seguir tus pedidos.",
        fontSize = 16.sp,
        lineHeight = 21.sp,
        color = Gris
    )
}

@Composable
fun AccesosAlternativos() {

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color(0xFF9298A1)
        )

        Text(
            text = "o continúa con",
            modifier = Modifier.padding(horizontal = 12.dp),
            fontSize = 14.sp,
            color = Gris
        )

        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color(0xFF9298A1)
        )
    }

    Spacer(modifier = Modifier.height(20.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BotonAlternativo(
            texto = "Google",
            imagen = R.drawable.logo_google,
            modifier = Modifier.weight(1f)
        )

        BotonAlternativo(
            texto = "Apple",
            imagen = R.drawable.logo_apple,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(18.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BotonAlternativo(
            texto = "Facebook",
            imagen = R.drawable.logo_facebook,
            modifier = Modifier.weight(1f)
        )

        BotonAlternativo(
            texto = "Microsoft",
            imagen = R.drawable.logo_microsoft,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(18.dp))

    BotonAlternativo(
        texto = "Continuar con tu número",
        icono = Icons.Outlined.PhoneAndroid
    )

    Spacer(modifier = Modifier.height(18.dp))

    BotonAlternativo(
        texto = "Entrar con passkey",
        icono = Icons.Outlined.Lock
    )
}

@Composable
fun BotonAlternativo(
    texto: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    imagen: Int? = null,
    icono: ImageVector? = null
) {

    OutlinedButton(
        onClick = {},
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(
            1.dp,
            Color(0xFF9298A1)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Blanco,
            contentColor = Negro
        ),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {

        if (imagen != null) {

            Image(
                painter = painterResource(imagen),
                contentDescription = texto,
                modifier = Modifier.size(20.dp),
                contentScale = ContentScale.Fit
            )
        }

        if (icono != null) {

            Icon(
                imageVector = icono,
                contentDescription = texto,
                modifier = Modifier.size(20.dp),
                tint = Negro
            )
        }

        if (imagen != null || icono != null) {
            Spacer(modifier = Modifier.width(10.dp))
        }

        Text(
            text = texto,
            fontSize = 17.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
            maxLines = 1
        )
    }
}

@Composable
fun PieLogin(onRegister: () -> Unit) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "¿Aún no tienes cuenta?",
            color = Gris,
            fontSize = 14.sp
        )

        TextButton(
            onClick = onRegister,
            contentPadding = PaddingValues(horizontal = 6.dp)
        ) {
            Text(
                text = "Crear cuenta",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Negro
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    LoginScreen()
}