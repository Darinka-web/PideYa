package com.pideya.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import com.pideya.app.ui.screens.ArchivosScreen
import com.pideya.app.ui.screens.CamaraScreen
import com.pideya.app.ui.screens.EntornoScreen
import com.pideya.app.ui.screens.FinalScreen
import com.pideya.app.ui.screens.GaleriaScreen
import com.pideya.app.ui.screens.HomeScreen
import com.pideya.app.ui.screens.MapaScreen
import com.pideya.app.ui.screens.MvvmScreen
import com.pideya.app.ui.screens.NotificacionesScreen
import com.pideya.app.ui.screens.RegistroExitoScreen
import com.pideya.app.ui.screens.RegistroScreen
import com.pideya.app.ui.screens.RestScreen
import com.pideya.app.ui.screens.RoomScreen
import com.pideya.app.ui.screens.SensoresScreen
import com.pideya.app.ui.screens.SocialScreen
import com.pideya.app.ui.screens.TareasScreen
import com.pideya.app.ui.screens.WorkManagerScreen

object Routes {
    const val HOME = "home"
    const val ENTORNO = "entorno"
    const val REGISTRO = "registro"
    const val REGISTRO_EXITO = "registro_exito"
    const val ROOM = "room"
    const val TAREAS = "tareas"
    const val GALERIA = "galeria"
    const val CAMARA = "camara"
    const val ARCHIVOS = "archivos"
    const val REST = "rest"
    const val SOCIAL = "social"
    const val SENSORES = "sensores"
    const val MAPA = "mapa"
    const val NOTIFICACIONES = "notificaciones"
    const val WORK = "work"
    const val MVVM = "mvvm"
    const val FINAL = "final"
}

@Composable
fun PideYaNavHost(startDestination: String = Routes.HOME) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.HOME) {
            HomeScreen(onNavigate = { ruta -> navController.navigate(ruta) })
        }
        composable(Routes.ENTORNO) { EntornoScreen(navController) }
        composable(Routes.REGISTRO) { RegistroScreen(navController) }
        composable(Routes.REGISTRO_EXITO) { RegistroExitoScreen(navController) }
        composable(Routes.ROOM) { RoomScreen(navController) }
        composable(Routes.TAREAS) { TareasScreen(navController) }
        composable(Routes.GALERIA) { GaleriaScreen(navController) }
        composable(Routes.CAMARA) { CamaraScreen(navController) }
        composable(Routes.ARCHIVOS) { ArchivosScreen(navController) }
        composable(Routes.REST) { RestScreen(navController) }
        composable(Routes.SOCIAL) { SocialScreen(navController) }
        composable(Routes.SENSORES) { SensoresScreen(navController) }
        composable(Routes.MAPA) { MapaScreen(navController) }
        composable(
            Routes.NOTIFICACIONES,
            deepLinks = listOf(navDeepLink { uriPattern = "pideya://pedidos" })
        ) { NotificacionesScreen(navController) }
        composable(Routes.WORK) { WorkManagerScreen(navController) }
        composable(Routes.MVVM) { MvvmScreen(navController) }
        composable(Routes.FINAL) { FinalScreen(navController) }
    }
}
