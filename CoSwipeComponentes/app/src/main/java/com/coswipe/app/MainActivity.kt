package com.coswipe.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coswipe.app.ui.navigation.CoSwipeNavigation
import com.coswipe.app.ui.theme.CoSwipeTheme
import com.coswipe.app.viewmodel.CoSwipeViewModel

/**
 * Única actividad de la app. Al crearse, activa el modo de pantalla completa
 * (barras del sistema transparentes) y muestra la interfaz de Compose con el
 * tema de CoSwipe y la navegación entre pantallas, conectada al [CoSwipeViewModel].
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContent {
            val vm: CoSwipeViewModel = viewModel()
            CoSwipeTheme { CoSwipeNavigation(vm) }
        }
    }
}
