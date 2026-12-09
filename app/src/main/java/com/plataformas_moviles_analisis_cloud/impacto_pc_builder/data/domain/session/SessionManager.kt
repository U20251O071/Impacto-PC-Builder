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

    private val _monedaActual = MutableStateFlow(
        _usuarioActual.value?.moneda?.ifBlank { "USD" }
            ?: prefs.getString("moneda", "USD")
            ?: "USD"
    )
    val monedaActual: StateFlow<String> = _monedaActual.asStateFlow()

    private val _temaActual = MutableStateFlow(
        _usuarioActual.value?.tema?.ifBlank { "Claro" }
            ?: prefs.getString("tema", "Claro")
            ?: "Claro"
    )
    val temaActual: StateFlow<String> = _temaActual.asStateFlow()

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
            tema = prefs.getString("tema", "Claro") ?: "Claro"
        )
    }

    fun iniciarSesion(usuario: Usuario) {
        val monedaFinal = usuario.moneda.ifBlank { "USD" }
        val temaFinal = usuario.tema.ifBlank { "Claro" }

        prefs.edit()
            .putString("id", usuario.id)
            .putString("nombre", usuario.nombre)
            .putString("correo", usuario.correo)
            .putString("password", usuario.password)
            .putString("direccion", usuario.direccion)
            .putString("moneda", monedaFinal)
            .putString("tema", temaFinal)
            .apply()

        _usuarioActual.value = usuario.copy(moneda = monedaFinal, tema = temaFinal)
        _monedaActual.value = monedaFinal
        _temaActual.value = temaFinal
    }

    fun actualizarMonedaYTema(nuevaMoneda: String? = null, nuevoTema: String? = null) {
        val actual = _usuarioActual.value
        val monedaFinal = nuevaMoneda ?: _monedaActual.value
        val temaFinal = nuevoTema ?: _temaActual.value

        _monedaActual.value = monedaFinal
        _temaActual.value = temaFinal

        prefs.edit()
            .putString("moneda", monedaFinal)
            .putString("tema", temaFinal)
            .apply()

        if (actual != null) {
            val actualizado = actual.copy(moneda = monedaFinal, tema = temaFinal)
            iniciarSesion(actualizado)
        }
    }

    fun cerrarSesion() {
        prefs.edit().clear().apply()
        _usuarioActual.value = null
        _monedaActual.value = "USD"
        _temaActual.value = "Claro"
    }
}