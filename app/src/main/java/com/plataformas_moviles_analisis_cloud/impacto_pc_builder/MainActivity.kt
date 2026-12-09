package com.plataformas_moviles_analisis_cloud.impacto_pc_builder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.LocalMoneda
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.LocalTemaOscuro
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.session.SessionManager
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.event.UiEventBus
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.presentation.navigation.AppNavigation
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.ui.theme.ImpactopcbuilderTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var eventBus: UiEventBus

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val monedaActual by sessionManager.monedaActual.collectAsState()
            val temaActual by sessionManager.temaActual.collectAsState()
            val esOscuro = temaActual.contains("Oscuro", ignoreCase = true)

            ImpactopcbuilderTheme(
                darkTheme = esOscuro,
                dynamicColor = false
            ) {
                CompositionLocalProvider(
                    LocalMoneda provides monedaActual,
                    LocalTemaOscuro provides esOscuro
                ) {
                    AppNavigation(
                        eventBus = eventBus,
                        estaLogueado = sessionManager.haySesionActiva,
                        esAdmin = sessionManager.esAdmin
                    )
                }
            }
        }
    }
}