package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session

import android.content.Context
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Usuario
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("impacto_pc_session", Context.MODE_PRIVATE)

    private val _usuarioActual = MutableStateFlow<Usuario?>(cargarUsuarioGuardado())
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    val haySesionActiva: Boolean
        get() = _usuarioActual.value != null

    val esAdmin: Boolean
        get() = _usuarioActual.value?.correo.equals("admin@impacto.com.pe", ignoreCase = true)

    private fun cargarUsuarioGuardado(): Usuario? {
        val id = prefs.getString("id", null) ?: return null
        val nombre = prefs.getString("nombre", "") ?: ""
        val correo = prefs.getString("correo", "") ?: ""
        if (correo.isBlank()) return null

        return Usuario(
            id = id,
            nombre = nombre,
            correo = correo,
            password = prefs.getString("password", "") ?: "",
            direccion = prefs.getString("direccion", "Av. Primavera 2390, Lima") ?: "Av. Primavera 2390, Lima",
            moneda = prefs.getString("moneda", "USD") ?: "USD",
            tema = prefs.getString("tema", "Sistema") ?: "Sistema"
        )
    }

    fun iniciarSesion(usuario: Usuario) {
        prefs.edit()
            .putString("id", usuario.id)
            .putString("nombre", usuario.nombre)
            .putString("correo", usuario.correo)
            .putString("password", usuario.password)
            .putString("direccion", usuario.direccion)
            .putString("moneda", usuario.moneda)
            .putString("tema", usuario.tema)
            .apply()
        _usuarioActual.value = usuario
    }

    fun cerrarSesion() {
        prefs.edit().clear().apply()
        _usuarioActual.value = null
    }
}