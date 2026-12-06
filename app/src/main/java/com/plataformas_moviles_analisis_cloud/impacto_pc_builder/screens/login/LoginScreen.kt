package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.PhoneIphone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.R
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*

private enum class ProveedorDialogo {
    NINGUNO, GOOGLE, APPLE, PASSKEY
}

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onLogin: (Boolean) -> Unit = {},
    onRegister: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var modoTelefono by remember { mutableStateOf(false) }
    var mostrarRecuperar by remember { mutableStateOf(false) }
    var dialogoProveedor by remember { mutableStateOf(ProveedorDialogo.NINGUNO) }

    if (mostrarRecuperar) {
        DialogoRecuperarPassword(
            onDismiss = { mostrarRecuperar = false },
            onConfirmar = { identificador, nuevaPass ->
                viewModel.recuperarPassword(identificador, nuevaPass) {
                    mostrarRecuperar = false
                }
            }
        )
    }

    if (dialogoProveedor != ProveedorDialogo.NINGUNO) {
        DialogoAutenticacionExterna(
            proveedor = dialogoProveedor,
            onDismiss = { dialogoProveedor = ProveedorDialogo.NINGUNO },
            onConfirmar = { nombreProveedor, identificador ->
                dialogoProveedor = ProveedorDialogo.NINGUNO
                viewModel.accesoRapidoProveedor(nombreProveedor, identificador) {
                    onLogin(false)
                }
            }
        )
    }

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
                titulo = if (modoTelefono) "Número de teléfono" else "Correo o teléfono",
                placeholder = if (modoTelefono) "+51 987 654 321" else "nombre@correo.com o +51...",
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
                onClick = { mostrarRecuperar = true },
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

            AccesosAlternativos(
                modoTelefono = modoTelefono,
                onGoogleClick = { dialogoProveedor = ProveedorDialogo.GOOGLE },
                onAppleClick = { dialogoProveedor = ProveedorDialogo.APPLE },
                onTelefonoClick = {
                    modoTelefono = !modoTelefono
                    viewModel.onCorreoChange("")
                },
                onPasskeyClick = { dialogoProveedor = ProveedorDialogo.PASSKEY }
            )
        }

        PieLogin(onRegister)
    }
}

@Composable
private fun DialogoAutenticacionExterna(
    proveedor: ProveedorDialogo,
    onDismiss: () -> Unit,
    onConfirmar: (String, String) -> Unit
) {
    var campoPrincipal by remember { mutableStateOf("") }
    var pinDispositivo by remember { mutableStateOf("") }
    var errorLocal by remember { mutableStateOf<String?>(null) }

    val titulo = when (proveedor) {
        ProveedorDialogo.GOOGLE -> "Iniciar con Google"
        ProveedorDialogo.APPLE -> "Iniciar con Apple ID"
        ProveedorDialogo.PASSKEY -> "Verificación Passkey"
        ProveedorDialogo.NINGUNO -> ""
    }

    val subtitulo = when (proveedor) {
        ProveedorDialogo.GOOGLE -> "Ingresa tu cuenta de Google (@gmail.com) para vincular tus ensambles."
        ProveedorDialogo.APPLE -> "Ingresa tu Apple ID de prueba (ej. usuario@icloud.com)."
        ProveedorDialogo.PASSKEY -> "Ingresa tu usuario o correo y el PIN de desbloqueo de tu teléfono."
        ProveedorDialogo.NINGUNO -> ""
    }

    val etiquetaCampo = when (proveedor) {
        ProveedorDialogo.GOOGLE -> "Cuenta Gmail"
        ProveedorDialogo.APPLE -> "Apple ID"
        ProveedorDialogo.PASSKEY -> "Usuario o correo del dispositivo"
        ProveedorDialogo.NINGUNO -> ""
    }

    val placeholderCampo = when (proveedor) {
        ProveedorDialogo.GOOGLE -> "ejemplo@gmail.com"
        ProveedorDialogo.APPLE -> "usuario@icloud.com"
        ProveedorDialogo.PASSKEY -> "marcelo@impacto.pe"
        ProveedorDialogo.NINGUNO -> ""
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Blanco,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                when (proveedor) {
                    ProveedorDialogo.GOOGLE -> Icon(
                        painter = painterResource(R.drawable.logo_google),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp)
                    )
                    ProveedorDialogo.APPLE -> Icon(
                        painter = painterResource(R.drawable.logo_apple),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp)
                    )
                    ProveedorDialogo.PASSKEY -> Icon(
                        imageVector = Icons.Outlined.Key,
                        contentDescription = null,
                        tint = Negro,
                        modifier = Modifier.size(22.dp)
                    )
                    ProveedorDialogo.NINGUNO -> {}
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(titulo, fontWeight = FontWeight.Black, color = Negro, fontSize = 20.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(subtitulo, fontSize = 13.sp, color = Gris)

                OutlinedTextField(
                    value = campoPrincipal,
                    onValueChange = { campoPrincipal = it; errorLocal = null },
                    label = { Text(etiquetaCampo) },
                    placeholder = { Text(placeholderCampo) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (proveedor == ProveedorDialogo.PASSKEY) {
                    OutlinedTextField(
                        value = pinDispositivo,
                        onValueChange = {
                            if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                                pinDispositivo = it
                                errorLocal = null
                            }
                        },
                        label = { Text("PIN del celular (4 a 6 dígitos)") },
                        placeholder = { Text("••••") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorLocal != null) {
                    Text(errorLocal!!, color = Color(0xFFD93025), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val valor = campoPrincipal.trim()
                    when (proveedor) {
                        ProveedorDialogo.GOOGLE -> {
                            if (!valor.endsWith("@gmail.com", ignoreCase = true) || valor.length <= 10) {
                                errorLocal = "Debes ingresar un correo válido @gmail.com"
                            } else {
                                onConfirmar("Google", valor)
                            }
                        }
                        ProveedorDialogo.APPLE -> {
                            if (!valor.contains("@") || !valor.contains(".")) {
                                errorLocal = "Ingresa un Apple ID válido (ej. nombre@icloud.com)"
                            } else {
                                onConfirmar("Apple", valor)
                            }
                        }
                        ProveedorDialogo.PASSKEY -> {
                            when {
                                valor.isBlank() -> errorLocal = "Ingresa tu usuario o correo"
                                pinDispositivo.length < 4 -> errorLocal = "Ingresa el PIN de 4 a 6 dígitos de tu teléfono"
                                else -> onConfirmar("Passkey", valor)
                            }
                        }
                        ProveedorDialogo.NINGUNO -> {}
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Negro)
            ) {
                Text("Continuar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Gris)
            }
        }
    )
}

@Composable
private fun DialogoRecuperarPassword(
    onDismiss: () -> Unit,
    onConfirmar: (String, String) -> Unit
) {
    var identificador by remember { mutableStateOf("") }
    var nuevaPass by remember { mutableStateOf("") }
    var confirmarPass by remember { mutableStateOf("") }
    var errorLocal by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Blanco,
        title = {
            Text("Recuperar contraseña", fontWeight = FontWeight.Black, color = Negro)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Ingresa el correo o teléfono de tu cuenta y establece una nueva contraseña.",
                    fontSize = 13.sp,
                    color = Gris
                )
                OutlinedTextField(
                    value = identificador,
                    onValueChange = { identificador = it; errorLocal = null },
                    label = { Text("Correo o teléfono") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nuevaPass,
                    onValueChange = { nuevaPass = it; errorLocal = null },
                    label = { Text("Nueva contraseña (mín. 8)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmarPass,
                    onValueChange = { confirmarPass = it; errorLocal = null },
                    label = { Text("Confirmar contraseña") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorLocal != null) {
                    Text(errorLocal!!, color = Color(0xFFD93025), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        identificador.isBlank() -> errorLocal = "Ingresa tu correo o teléfono"
                        nuevaPass.length < 8 -> errorLocal = "Mínimo 8 caracteres"
                        nuevaPass != confirmarPass -> errorLocal = "Las contraseñas no coinciden"
                        else -> onConfirmar(identificador, nuevaPass)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Negro)
            ) {
                Text("Actualizar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Gris)
            }
        }
    )
}

@Composable
fun CabeceraLogin() {
    Text(
        text = "Inicia sesión",
        fontSize = 36.sp,
        fontWeight = FontWeight.Black,
        color = Negro
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "Accede a tus ensambles guardados y cotizaciones.",
        fontSize = 15.sp,
        color = Gris
    )
}

@Composable
fun AccesosAlternativos(
    modoTelefono: Boolean = false,
    onGoogleClick: () -> Unit = {},
    onAppleClick: () -> Unit = {},
    onTelefonoClick: () -> Unit = {},
    onPasskeyClick: () -> Unit = {}
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray)
        Text("  o continúa con  ", color = Gris, fontSize = 13.sp)
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray)
    }

    Spacer(modifier = Modifier.height(16.dp))

    BotonAlternativo(
        texto = "Continuar con Google",
        iconoRes = R.drawable.logo_google,
        onClick = onGoogleClick
    )

    Spacer(modifier = Modifier.height(10.dp))

    BotonAlternativo(
        texto = "Continuar con Apple",
        iconoRes = R.drawable.logo_apple,
        onClick = onAppleClick
    )

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedButton(
        onClick = onTelefonoClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, Color.LightGray),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Blanco)
    ) {
        Icon(Icons.Outlined.PhoneIphone, contentDescription = null, tint = Negro, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = if (modoTelefono) "Usar correo electrónico" else "Continuar con teléfono",
            color = Negro,
            fontWeight = FontWeight.SemiBold
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedButton(
        onClick = onPasskeyClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, Color.LightGray),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Blanco)
    ) {
        Icon(Icons.Outlined.Key, contentDescription = null, tint = Negro, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text("Iniciar con Passkey", color = Negro, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BotonAlternativo(
    texto: String,
    iconoRes: Int,
    onClick: () -> Unit = {}
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, Color.LightGray),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Blanco)
    ) {
        Icon(
            painter = painterResource(iconoRes),
            contentDescription = texto,
            tint = Color.Unspecified,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = texto, color = Negro, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun PieLogin(onRegister: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("¿No tienes cuenta?", color = Gris, fontSize = 14.sp)
        TextButton(onClick = onRegister) {
            Text("Regístrate", color = Negro, fontWeight = FontWeight.Bold)
        }
    }
}