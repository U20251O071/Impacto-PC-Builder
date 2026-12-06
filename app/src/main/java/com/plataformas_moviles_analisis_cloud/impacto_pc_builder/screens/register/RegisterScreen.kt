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
import androidx.hilt.navigation.compose.hiltViewModel
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel = hiltViewModel(),
    onRegister: () -> Unit = {},
    onLogin: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var registrarConTelefono by remember { mutableStateOf(false) }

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
                valor = uiState.nombre,
                onValueChange = viewModel::onNombreChange
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !registrarConTelefono,
                    onClick = {
                        registrarConTelefono = false
                        viewModel.onCorreoChange("")
                    },
                    label = { Text("Usar correo") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Negro,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = registrarConTelefono,
                    onClick = {
                        registrarConTelefono = true
                        viewModel.onCorreoChange("")
                    },
                    label = { Text("Usar teléfono") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Negro,
                        selectedLabelColor = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            CampoTexto(
                titulo = if (registrarConTelefono) "Número de teléfono" else "Correo electrónico",
                placeholder = if (registrarConTelefono) "+51 987 654 321" else "nombre@correo.com",
                valor = uiState.correo,
                onValueChange = viewModel::onCorreoChange
            )

            Spacer(modifier = Modifier.height(20.dp))

            CampoTexto(
                titulo = "Contraseña",
                placeholder = "Crea una contraseña",
                valor = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                esPassword = true
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Mínimo 8 caracteres, con una letra y un número.",
                fontSize = 12.sp,
                color = Gris
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = uiState.aceptoTerminos,
                    onCheckedChange = viewModel::onAceptoChange,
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

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Negro)
                }
            } else {
                BotonPrincipal(
                    texto = "Crear cuenta",
                    onClick = { viewModel.registrarUsuario(onSuccess = onRegister) }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "¿Ya tienes cuenta?", color = Gris, fontSize = 14.sp)
                TextButton(onClick = onLogin) {
                    Text(text = "Inicia sesión", color = Negro, fontWeight = FontWeight.Bold)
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