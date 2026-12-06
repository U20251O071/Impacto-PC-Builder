package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.navigation

sealed class RutasNav(val ruta: String) {
    object Bienvenida : RutasNav("bienvenida")
    object Login : RutasNav("login")
    object Register : RutasNav("register")
    object Home : RutasNav("home")
    object Catalogo : RutasNav("catalogo")
    object Ensamble : RutasNav("ensamble")
    object Compatibilidad : RutasNav("compatibilidad")
    object CompartirBuild : RutasNav("compartir_build")
    object Carrito : RutasNav("carrito")
    object FinalizarCompra : RutasNav("finalizar_compra")
    object Perfil : RutasNav("perfil")
    object Ajustes : RutasNav("ajustes")
    object Splash : RutasNav("splash")
    object Admin : RutasNav("admin")
}