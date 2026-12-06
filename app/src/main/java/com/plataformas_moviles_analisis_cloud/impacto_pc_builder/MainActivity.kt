package com.plataformas_moviles_analisis_cloud.impacto_pc_builder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
            ImpactopcbuilderTheme(
                darkTheme = false,
                dynamicColor = false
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