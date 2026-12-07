package com.pideya.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkInfo
import com.pideya.app.data.MvvmViewModel
import com.pideya.app.data.PedidosUiState
import com.pideya.app.data.SyncWorker
import com.pideya.app.data.WorkLog
import com.pideya.app.ui.CodeBlock
import com.pideya.app.ui.InfoRow
import com.pideya.app.ui.PracticeScaffold
import com.pideya.app.ui.ScreenColumn
import com.pideya.app.ui.SectionCard
import androidx.compose.material3.Icon
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun WorkManagerScreen(navController: NavController) {
    val context = LocalContext.current
    val workManager = remember { WorkManager.getInstance(context) }
    val infos by workManager.getWorkInfosForUniqueWorkFlow("pideya_sync")
        .collectAsState(initial = emptyList<WorkInfo>())
    var ultima by remember { mutableStateOf(WorkLog.ultima(context)) }
    var periodico by remember { mutableStateOf(false) }

    LaunchedEffect(infos) {
        ultima = WorkLog.ultima(context)
    }

    PracticeScaffold(
        title = "Práctica 16 · WorkManager",
        subtitle = "Actividad 14.1",
        navController = navController
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("Sincronización en segundo plano", Icons.Filled.Sync) {
                Text(
                    text = "El worker se ejecuta aunque la app esté en segundo plano, con la restricción de tener conexión a internet.",
                    style = MaterialTheme.typography.bodyMedium
                )
                val info = infos.lastOrNull()
                InfoRow("Estado", info?.state?.name ?: "SIN EJECUTAR")
                InfoRow("Intentos", "${info?.runAttemptCount ?: 0}")
                InfoRow("Última sincronización", ultima.ifBlank { "Aún no hay" })
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        val solicitud = OneTimeWorkRequestBuilder<SyncWorker>()
                            .setConstraints(
                                Constraints.Builder()
                                    .setRequiredNetworkType(NetworkType.CONNECTED)
                                    .build()
                            )
                            .addTag("pideya")
                            .build()
                        workManager.enqueueUniqueWork(
                            "pideya_sync",
                            ExistingWorkPolicy.REPLACE,
                            solicitud
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Sync, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Ejecutar ahora")
                }
                OutlinedButton(
                    onClick = {
                        val solicitud = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
                            .setConstraints(
                                Constraints.Builder()
                                    .setRequiredNetworkType(NetworkType.CONNECTED)
                                    .build()
                            )
                            .build()
                        workManager.enqueueUniquePeriodicWork(
                            "pideya_periodic",
                            ExistingPeriodicWorkPolicy.UPDATE,
                            solicitud
                        )
                        periodico = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Programar 15 min")
                }
            }

            if (periodico) {
                Text(
                    text = "Sincronización periódica programada. Android ejecuta este trabajo como mínimo cada 15 minutos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            SectionCard("Historial del worker", Icons.Filled.List) {
                Text(
                    text = WorkLog.historial(context).ifBlank { "Sin eventos registrados" },
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
            }

            SectionCard("OneTimeWorkRequest + restricciones", Icons.Filled.Code) {
                CodeBlock(
                    "val solicitud = OneTimeWorkRequestBuilder<SyncWorker>()\n" +
                        "  .setConstraints(\n" +
                        "    Constraints.Builder()\n" +
                        "      .setRequiredNetworkType(NetworkType.CONNECTED)\n" +
                        "      .build()\n" +
                        "  ).build()\n\n" +
                        "workManager.enqueueUniqueWork(\n" +
                        "  \"pideya_sync\", ExistingWorkPolicy.REPLACE, solicitud\n" +
                        ")"
                )
            }
        }
    }
}

@Composable
fun MvvmScreen(
    navController: NavController,
    vm: MvvmViewModel = viewModel()
) {
    val estado by vm.state.collectAsState()

    PracticeScaffold(
        title = "Práctica 17 · MVVM",
        subtitle = "Actividad 14.2",
        navController = navController
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("Arquitectura MVVM", Icons.Filled.AccountTree) {
                Text(
                    text = "La interfaz observa un StateFlow del ViewModel. El ViewModel expone los estados Loading, Success y Error, y la UI solo se encarga de dibujarlos.",
                    style = MaterialTheme.typography.bodyMedium
                )
                CodeBlock(
                    "val state: StateFlow<PedidosUiState>\n" +
                        "val estado by vm.state.collectAsState()"
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { vm.cargar() }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Cargar")
                }
                OutlinedButton(onClick = { vm.provocarError() }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Error, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Simular error")
                }
            }

            when (val actual = estado) {
                is PedidosUiState.Loading -> {
                    SectionCard("Estado: Loading", Icons.Filled.Sync) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text("Consultando pedidos...")
                    }
                }

                is PedidosUiState.Success -> {
                    SectionCard("Estado: Success", Icons.Filled.CheckCircle) {
                        Text(
                            text = "${actual.pedidos.size} pedidos recibidos",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        actual.pedidos.forEach { pedido ->
                            InfoRow(
                                pedido.folio,
                                "${pedido.cliente} · $" +
                                    String.format(Locale.getDefault(), "%.2f", pedido.total) +
                                    " · ${pedido.estado}"
                            )
                        }
                    }
                }

                is PedidosUiState.Error -> {
                    SectionCard("Estado: Error", Icons.Filled.Error) {
                        Text(
                            text = actual.mensaje,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = { vm.cargar() }) { Text("Reintentar") }
                    }
                }
            }

            SectionCard("Estados sellados", Icons.Filled.Code) {
                CodeBlock(
                    "sealed interface PedidosUiState {\n" +
                        "  data object Loading : PedidosUiState\n" +
                        "  data class Success(val pedidos: List<PedidoDemo>) : PedidosUiState\n" +
                        "  data class Error(val mensaje: String) : PedidosUiState\n" +
                        "}"
                )
            }
        }
    }
}

@Composable
fun FinalScreen(navController: NavController) {
    PracticeScaffold(
        title = "Proyecto Final · PideYa",
        subtitle = "Actividad 15.1",
        navController = navController
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("PideYa", Icons.Filled.Storefront) {
                Text(
                    text = "Aplicación Android nativa para pedidos y citas de comercios locales.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Tu negocio, a un pedido de distancia",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                InfoRow("Alumna", "Angela Darinka Quiñonez Reyes")
                InfoRow("Matrícula", "17000459")
                InfoRow("Docente", "Gibrán Uriel Coronel")
                InfoRow("Materia", "Desarrollo Móvil Nativo")
            }

            SectionCard("Módulos implementados", Icons.Filled.List) {
                listOf(
                    "Registro con SharedPreferences",
                    "Catálogo con Room",
                    "Gestor de tareas con Room",
                    "Galería con Coil",
                    "Cámara y almacenamiento de fotos",
                    "Archivos internos y externos",
                    "Consumo REST con Retrofit",
                    "Red social con fotos y likes",
                    "Sensores del dispositivo",
                    "GPS y mapas",
                    "Notificaciones locales",
                    "WorkManager",
                    "MVVM con StateFlow"
                ).forEach { modulo ->
                    Text(
                        text = "• $modulo",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            SectionCard("Stack técnico", Icons.Filled.Code) {
                Text(
                    text = "Kotlin 2.2 · Jetpack Compose · Material 3 · Room · Retrofit · Coil · WorkManager · osmdroid · Navigation Compose",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "15 prácticas",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "3 entidades Room",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            SectionCard("Repositorio y documentación", Icons.Filled.Cloud) {
                Text(
                    text = "github.com/Darinka-web/PideYa",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Cada pantalla está implementada en app/src/main/java/com/pideya/app/ui/screens/.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { navController.popBackStack(com.pideya.app.ui.navigation.Routes.HOME, false) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.RocketLaunch, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Volver al inicio")
            }

            Text(
                text = "Proyecto integrador · 2026",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
        }
    }
}
