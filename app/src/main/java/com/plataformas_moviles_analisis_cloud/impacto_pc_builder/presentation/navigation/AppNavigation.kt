package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEvent
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEventBus
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.admin.AdminScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.ajustes.AjustesScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.bienvenida.BienvenidaScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.carrito.CarritoScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.catalogo.CatalogoScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.checkout.FinalizarCompraScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.compartir.CompartirBuildScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.compatibilidad.CompatibilidadScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.ensamble.EnsambleScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.home.HomeScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.login.LoginScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.login.LoginViewModel
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.perfil.PerfilScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.register.RegisterScreen
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.splash.SplashScreen

@Composable
fun AppNavigation(
    eventBus: UiEventBus,
    estaLogueado: Boolean = false,
    esAdmin: Boolean = false
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        eventBus.events.collect { event ->
            when (event) {
                is UiEvent.MostrarMensaje -> {
                    snackbarHostState.showSnackbar(event.mensaje)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = RutasNav.Splash.ruta,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(RutasNav.Splash.ruta) {
                SplashScreen(
                    estaLogueado = estaLogueado,
                    onNavigateToHome = {
                        val destino = if (esAdmin) RutasNav.Admin.ruta else RutasNav.Home.ruta
                        navController.navigate(destino) {
                            popUpTo(RutasNav.Splash.ruta) { inclusive = true }
                        }
                    },
                    onNavigateToBienvenida = {
                        navController.navigate(RutasNav.Bienvenida.ruta) {
                            popUpTo(RutasNav.Splash.ruta) { inclusive = true }
                        }
                    }
                )
            }

            composable(RutasNav.Bienvenida.ruta) {
                BienvenidaScreen(
                    onComenzar = {
                        navController.navigate(RutasNav.Login.ruta) {
                            popUpTo(RutasNav.Bienvenida.ruta) { inclusive = true }
                        }
                    }
                )
            }

            composable(RutasNav.Login.ruta) {
                LoginScreen(
                    onLogin = { esCuentaAdmin ->
                        val destino = if (esCuentaAdmin) RutasNav.Admin.ruta else RutasNav.Home.ruta
                        navController.navigate(destino) {
                            popUpTo(RutasNav.Login.ruta) { inclusive = true }
                        }
                    },
                    onRegister = {
                        navController.navigate(RutasNav.Register.ruta)
                    }
                )
            }

            composable(RutasNav.Register.ruta) {
                RegisterScreen(
                    onRegister = {
                        navController.navigate(RutasNav.Home.ruta) {
                            popUpTo(RutasNav.Login.ruta) { inclusive = true }
                        }
                    },
                    onLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(RutasNav.Admin.ruta) {
                AdminScreen(
                    onLogout = {
                        navController.navigate(RutasNav.Login.ruta) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(RutasNav.Home.ruta) {
                HomeScreen(
                    onNavigateToPerfil = { navController.navigate(RutasNav.Perfil.ruta) },
                    onNavigateToCatalogo = { navController.navigate(RutasNav.Catalogo.ruta) },
                    onNavigateToEnsamble = { navController.navigate(RutasNav.Ensamble.ruta) },
                    onNavigateToCarrito = { navController.navigate(RutasNav.Carrito.ruta) }
                )
            }

            composable(RutasNav.Catalogo.ruta) {
                CatalogoScreen(
                    onNavigateToHome = { navController.navigate(RutasNav.Home.ruta) },
                    onNavigateToEnsamble = { navController.navigate(RutasNav.Ensamble.ruta) },
                    onNavigateToCarrito = { navController.navigate(RutasNav.Carrito.ruta) }
                )
            }

            composable(RutasNav.Ensamble.ruta) {
                EnsambleScreen(
                    onNavigateToHome = { navController.navigate(RutasNav.Home.ruta) },
                    onNavigateToCatalogo = { navController.navigate(RutasNav.Catalogo.ruta) },
                    onNavigateToCompatibilidad = { navController.navigate(RutasNav.Compatibilidad.ruta) },
                    onNavigateToCompartir = { navController.navigate(RutasNav.CompartirBuild.ruta) },
                    onNavigateToCarrito = { navController.navigate(RutasNav.Carrito.ruta) }
                )
            }

            composable(RutasNav.Compatibilidad.ruta) {
                CompatibilidadScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(RutasNav.CompartirBuild.ruta) {
                CompartirBuildScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(RutasNav.Carrito.ruta) {
                CarritoScreen(
                    onNavigateToHome = { navController.navigate(RutasNav.Home.ruta) },
                    onNavigateToCatalogo = { navController.navigate(RutasNav.Catalogo.ruta) },
                    onNavigateToEnsamble = { navController.navigate(RutasNav.Ensamble.ruta) },
                    onNavigateToCheckout = { navController.navigate(RutasNav.FinalizarCompra.ruta) }
                )
            }

            composable(RutasNav.FinalizarCompra.ruta) {
                FinalizarCompraScreen(
                    onBack = { navController.popBackStack() },
                    onCompraExitosa = {
                        navController.navigate(RutasNav.Perfil.ruta) {
                            popUpTo(RutasNav.Home.ruta)
                        }
                    }
                )
            }

            composable(RutasNav.Perfil.ruta) {
                PerfilScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToAjustes = { navController.navigate(RutasNav.Ajustes.ruta) },
                    onCerrarSesion = {
                        navController.navigate(RutasNav.Login.ruta) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(RutasNav.Ajustes.ruta) {
                AjustesScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}