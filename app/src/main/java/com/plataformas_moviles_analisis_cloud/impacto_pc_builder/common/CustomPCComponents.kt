package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Fondo = Color(0xFFE5E6EA)
val Negro = Color(0xFF181C20)
val Gris = Color(0xFF626873)
val Blanco = Color(0xFFF5F6F8)

@Composable
fun CampoTexto(
    titulo: String,
    placeholder: String,
    valor: String,
    onValueChange: (String) -> Unit,
    esPassword: Boolean = false
) {
    var visible by remember { mutableStateOf(false) }

    Column {
        Text(
            text = titulo,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Negro
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = valor,
            onValueChange = onValueChange,
            placeholder = {
                Text(placeholder, color = Gris)
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(4.dp),
            visualTransformation =
                if (esPassword && !visible)
                    PasswordVisualTransformation()
                else
                    VisualTransformation.None,
            trailingIcon = {
                if (esPassword) {
                    IconButton(onClick = { visible = !visible }) {
                        Icon(
                            imageVector = if (visible)
                                Icons.Default.VisibilityOff
                            else
                                Icons.Default.Visibility,
                            contentDescription = "Mostrar contraseña",
                            tint = Gris
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Negro,
                unfocusedBorderColor = Color(0xFF8C929B),
                focusedContainerColor = Blanco,
                unfocusedContainerColor = Blanco,
                focusedTextColor = Negro,
                unfocusedTextColor = Negro
            )
        )
    }
}

@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(30.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Negro,
            contentColor = Color.White
        )
    ) {
        Text(
            text = texto,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp
        )
    }
}