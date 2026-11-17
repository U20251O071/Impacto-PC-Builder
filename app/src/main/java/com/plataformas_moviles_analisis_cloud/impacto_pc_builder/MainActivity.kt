package com.plataformas_moviles_analisis_cloud.impacto_pc_builder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.login.LoginScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.register.RegisterScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.home.HomeScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.ui.theme.ImpactopcbuilderTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ImpactopcbuilderTheme(
                darkTheme = false,
                dynamicColor = false
            ) {
                CustomPCApp()
            }
        }
    }
}

@Composable
fun CustomPCApp() {

    var pantalla by remember { mutableStateOf("login") }

    when (pantalla) {

        "login" -> LoginScreen(
            onLogin = { pantalla = "home" },
            onRegister = { pantalla = "register" }
        )

        "register" -> RegisterScreen(
            onRegister = { pantalla = "home" },
            onLogin = { pantalla = "login" }
        )

        "home" -> HomeScreen()
    }
}