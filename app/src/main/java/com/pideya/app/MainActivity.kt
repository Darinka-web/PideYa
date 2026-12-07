package com.pideya.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.pideya.app.ui.navigation.PideYaNavHost
import com.pideya.app.ui.navigation.Routes
import com.pideya.app.ui.theme.PideYaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val inicial = rutaDesdeIntent(intent)
        setContent {
            PideYaTheme {
                PideYaNavHost(startDestination = inicial)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.data?.scheme == "pideya") recreate()
    }

    private fun rutaDesdeIntent(intent: Intent?): String {
        return when {
            intent?.data?.toString()?.startsWith("pideya://pedidos") == true -> Routes.NOTIFICACIONES
            intent?.getStringExtra("ruta") == Routes.NOTIFICACIONES -> Routes.NOTIFICACIONES
            else -> Routes.HOME
        }
    }
}
