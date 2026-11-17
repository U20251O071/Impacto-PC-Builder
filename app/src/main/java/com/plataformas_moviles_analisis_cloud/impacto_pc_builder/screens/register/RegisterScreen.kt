package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.register


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*

@Composable
fun RegisterScreen(
    onRegister: () -> Unit = {},
    onLogin: () -> Unit = {}
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var acepto by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .safeDrawingPadding()
    ) {
        val altura = maxHeight

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = altura)
                .padding(20.dp)
        ) {
            CabeceraRegistro()

            Spacer(modifier = Modifier.height(24.dp))

            CampoTexto(
                titulo = "Nombre",
                placeholder = "Cómo quieres que te llamemos",
                valor = nombre,
                onValueChange = { nombre = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            CampoTexto(
                titulo = "Correo electrónico",
                placeholder = "nombre@correo.com",
                valor = correo,
                onValueChange = { correo = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            CampoTexto(
                titulo = "Contraseña",
                placeholder = "Crea una contraseña",
                valor = password,
                onValueChange = { password = it },
                esPassword = true
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Mínimo 8 caracteres, con una letra y un número.",
                fontSize = 12.sp,
                color = Gris
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = acepto,
                    onCheckedChange = { acepto = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = Negro,
                        checkmarkColor = Color.White
                    )
                )

                Text(
                    text = "Acepto los términos de uso y la política de privacidad.",
                    fontSize = 14.sp,
                    color = Gris
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            BotonPrincipal(
                texto = "Crear cuenta",
                onClick = onRegister
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¿Ya tienes cuenta?",
                    color = Gris,
                    fontSize = 14.sp
                )

                TextButton(onClick = onLogin) {
                    Text(
                        text = "Inicia sesión",
                        color = Negro,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CabeceraRegistro() {
    Text(
        text = "Crea tu cuenta",
        fontSize = 32.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Negro
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "Guarda tus ensambles y compáralos desde cualquier dispositivo.",
        fontSize = 16.sp,
        color = Gris
    )
}

@Preview(showBackground = true)
@Composable
fun RegisterPreview() {
    RegisterScreen()
}