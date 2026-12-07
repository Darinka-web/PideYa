package com.pideya.app.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.navigation.NavController
import com.pideya.app.data.SessionStore
import com.pideya.app.ui.CodeBlock
import com.pideya.app.ui.InfoRow
import com.pideya.app.ui.PracticeScaffold
import com.pideya.app.ui.ScreenColumn
import com.pideya.app.ui.SectionCard
import com.pideya.app.ui.navigation.Routes

@Composable
fun EntornoScreen(navController: NavController) {
    var contador by remember { mutableStateOf(0) }
    PracticeScaffold(
        title = "Entorno y Hello World",
        subtitle = "Actividad 2.2",
        navController = navController
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("Dispositivo de prueba", Icons.Filled.PhoneAndroid) {
                InfoRow("Modelo", Build.MODEL)
                InfoRow("Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                InfoRow("Arquitectura", Build.SUPPORTED_ABIS.firstOrNull() ?: "No disponible")
                InfoRow("Emulador", "Pixel 6 · emulator-5554")
            }
            SectionCard("Stack del proyecto", Icons.Filled.Code) {
                InfoRow("IDE", "Android Studio")
                InfoRow("Kotlin", "2.2.10")
                InfoRow("Jetpack Compose", "BOM 2026.02.01")
                InfoRow("Gradle / AGP", "9.6.0 / 9.4.1")
                InfoRow("minSdk / targetSdk", "24 / 36")
            }
            SectionCard("Hello World en Compose", Icons.Filled.RocketLaunch) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            text = "¡Hola, PideYa!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tu negocio, a un pedido de distancia",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Button(
                    onClick = { contador++ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Probar interacción · $contador")
                }
            }
            SectionCard("Salida real de compilación", Icons.Filled.CheckCircle) {
                Text(
                    text = "Comandos ejecutados en este equipo:",
                    style = MaterialTheme.typography.bodyMedium
                )
                CodeBlock(
                    "> ./gradlew :app:assembleDebug\n" +
                        "BUILD SUCCESSFUL in 1m 25s\n" +
                        "> adb install -r app-debug.apk\n" +
                        "Success\n" +
                        "> adb devices\n" +
                        "emulator-5554\tdevice"
                )
            }
        }
    }
}

@Composable
fun RegistroScreen(navController: NavController) {
    val context = LocalContext.current
    val store = remember { SessionStore(context) }
    var nombre by remember { mutableStateOf(store.nombre) }
    var correo by remember { mutableStateOf(store.correo) }
    var edad by remember { mutableStateOf(if (store.edad > 0) store.edad.toString() else "") }
    var password by remember { mutableStateOf("") }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    PracticeScaffold(
        title = "Mini Proyecto 01 · Registro",
        subtitle = "Actividad 5.2",
        navController = navController
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("Datos del cliente", Icons.Filled.Person) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    isError = errores.containsKey("nombre"),
                    supportingText = errores["nombre"]?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo electrónico") },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                    isError = errores.containsKey("correo"),
                    supportingText = errores["correo"]?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = edad,
                    onValueChange = { edad = it.filter { c -> c.isDigit() } },
                    label = { Text("Edad") },
                    isError = errores.containsKey("edad"),
                    supportingText = errores["edad"]?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    isError = errores.containsKey("password"),
                    supportingText = errores["password"]?.let { { Text(it) } },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errores.isNotEmpty()) {
                    Text(
                        text = "Revisa los campos marcados.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Button(
                    onClick = {
                        val nuevos = mutableMapOf<String, String>()
                        if (nombre.isBlank()) nuevos["nombre"] = "Escribe tu nombre"
                        if (!correo.contains("@") || !correo.contains(".")) nuevos["correo"] = "Correo no válido"
                        if (password.length < 6) nuevos["password"] = "Mínimo 6 caracteres"
                        val edadNum = edad.toIntOrNull()
                        if (edadNum == null || edadNum < 1 || edadNum > 120) nuevos["edad"] = "Edad no válida"
                        errores = nuevos
                        if (nuevos.isEmpty()) {
                            store.guardar(nombre.trim(), correo.trim(), edadNum!!)
                            navController.navigate(Routes.REGISTRO_EXITO)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Guardar y continuar")
                }
            }
            SectionCard("Persistencia y navegación", Icons.Filled.Cloud) {
                Text(
                    text = "Los datos se guardan en SharedPreferences y la pantalla de bienvenida se abre con Navigation Compose.",
                    style = MaterialTheme.typography.bodyMedium
                )
                CodeBlock(
                    "store.guardar(nombre, correo, edad)\n" +
                        "navController.navigate(\"registro_exito\")"
                )
            }
            if (store.nombre.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        nombre = store.nombre
                        correo = store.correo
                        edad = store.edad.toString()
                        errores = emptyMap()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cargar datos guardados")
                }
            }
        }
    }
}

@Composable
fun RegistroExitoScreen(navController: NavController) {
    val context = LocalContext.current
    val store = remember(context) { SessionStore(context) }
    PracticeScaffold(
        title = "Registro exitoso",
        subtitle = "Actividad 5.2",
        navController = navController
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("¡Bienvenido a PideYa!", Icons.Filled.CheckCircle) {
                Text(
                    text = "Tu cuenta se guardó correctamente en el dispositivo.",
                    style = MaterialTheme.typography.bodyLarge
                )
                InfoRow("Nombre", store.nombre)
                InfoRow("Correo", store.correo)
                InfoRow("Edad", "${store.edad} años")
            }
            SectionCard("SharedPreferences", Icons.Filled.Cloud) {
                Text(
                    text = "Estos datos se conservan aunque cierres y vuelvas a abrir la aplicación.",
                    style = MaterialTheme.typography.bodyMedium
                )
                CodeBlock(
                    "getSharedPreferences(\"pideya_session\", MODE_PRIVATE)\n" +
                        "  .edit().putString(\"nombre\", nombre).apply()"
                )
            }
            Button(
                onClick = { navController.popBackStack(Routes.HOME, false) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver al inicio")
            }
            OutlinedButton(
                onClick = {
                    store.limpiar()
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión y borrar datos")
            }
        }
    }
}
