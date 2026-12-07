package com.pideya.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pideya.app.ui.navigation.PideYaNavHost
import com.pideya.app.ui.theme.PideYaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PideYaTheme {
                PideYaNavHost()
            }
        }
    }
}
