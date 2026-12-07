package com.pideya.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.pideya.app.ui.CodeBlock
import com.pideya.app.ui.InfoRow
import com.pideya.app.ui.PracticeScaffold
import com.pideya.app.ui.ScreenColumn
import com.pideya.app.ui.SectionCard
import java.io.File
import java.io.FileOutputStream

private val fotosGaleria = listOf(
    "pideya-tacos",
    "pideya-cafe",
    "pideya-postre",
    "pideya-pizza",
    "pideya-sushi",
    "pideya-torta",
    "pideya-jugo",
    "pideya-flan"
)

@Composable
fun GaleriaScreen(navController: NavController) {
    var seleccionada by remember { mutableStateOf<String?>(null) }

    PracticeScaffold(
        title = "Práctica 09 · Galería",
        subtitle = "Actividad 8.2",
        navController = navController
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.PhotoLibrary,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.size(8.dp))
                Column {
                    Text(
                        text = "Galería de productos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "8 imágenes remotas cargadas con Coil",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(fotosGaleria) { semilla ->
                    Card(modifier = Modifier.clickable { seleccionada = semilla }) {
                        Column {
                            AsyncImage(
                                model = "https://picsum.photos/seed/$semilla/600/450",
                                contentDescription = semilla,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            )
                            Text(
                                text = semilla.replace("-", " ").replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = "Coil 2.7.0 · carga asíncrona con caché en disco y memoria",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }

    val foto = seleccionada
    if (foto != null) {
        Dialog(onDismissRequest = { seleccionada = null }) {
            Card {
                Column {
                    AsyncImage(
                        model = "https://picsum.photos/seed/$foto/1000/750",
                        contentDescription = foto,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                    )
                    TextButton(
                        onClick = { seleccionada = null },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cerrar")
                    }
                }
            }
        }
    }
}

@Composable
fun CamaraScreen(navController: NavController) {
    val context = LocalContext.current
    var foto by remember { mutableStateOf<Bitmap?>(null) }
    var ruta by remember { mutableStateOf<String?>(null) }

    val camara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            foto = bitmap
            ruta = null
        }
    }

    var permisoCamara by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permisoCamara = concedido
        if (concedido) camara.launch(null)
    }

    PracticeScaffold(
        title = "Práctica 10 · Cámara",
        subtitle = "Actividad 8.3",
        navController = navController
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("Captura con la cámara", Icons.Filled.CameraAlt) {
                val imagen = foto
                if (imagen == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF1E293B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.CameraAlt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Sin foto todavía", color = Color.White)
                        }
                    }
                } else {
                    androidx.compose.foundation.Image(
                        bitmap = imagen.asImageBitmap(),
                        contentDescription = "Foto capturada",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                Button(
                    onClick = {
                        if (permisoCamara) camara.launch(null)
                        else permisoLauncher.launch(Manifest.permission.CAMERA)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(if (foto == null) "Abrir cámara" else "Tomar otra foto")
                }

                if (foto != null) {
                    Text(
                        text = "Resolución: ${foto!!.width} x ${foto!!.height} px",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { ruta = guardarBitmap(context, foto!!) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Guardar en almacenamiento interno")
                    }
                }
                ruta?.let {
                    Text(
                        text = "Archivo: $it",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            SectionCard("Permisos y API utilizada", Icons.Filled.Code) {
                Text(
                    text = "Se solicita el permiso CAMERA en tiempo de ejecución y se usa el contrato TakePicturePreview, que abre la cámara del sistema y devuelve un Bitmap listo para mostrar o guardar.",
                    style = MaterialTheme.typography.bodyMedium
                )
                CodeBlock(
                    "val camara = rememberLauncherForActivityResult(\n" +
                        "  ActivityResultContracts.TakePicturePreview()\n" +
                        ") { bitmap -> foto = bitmap }\n" +
                        "camara.launch(null)"
                )
            }

            if (ruta != null) {
                SectionCard("Archivo guardado", Icons.Filled.Folder) {
                    Text(
                        text = ruta!!,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

internal fun guardarBitmap(context: Context, bitmap: Bitmap): String? {
    return try {
        val carpeta = File(context.filesDir, "fotos").apply { mkdirs() }
        val archivo = File(carpeta, "captura_${System.currentTimeMillis()}.jpg")
        FileOutputStream(archivo).use { salida ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, salida)
        }
        archivo.absolutePath
    } catch (e: Exception) {
        null
    }
}

@Composable
fun ArchivosScreen(navController: NavController) {
    val context = LocalContext.current
    var contenidoInterno by remember { mutableStateOf("") }
    var contenidoExterno by remember { mutableStateOf("") }
    var rutaExterna by remember { mutableStateOf("") }
    var archivos by remember { mutableStateOf<List<String>>(emptyList()) }

    fun actualizarLista() {
        archivos = context.filesDir.listFiles()
            ?.sortedBy { it.name }
            ?.map { "${it.name} · ${it.length()} bytes" }
            ?: emptyList()
    }

    fun escribir() {
        val interno = File(context.filesDir, "pedido.txt")
        interno.writeText(
            "PideYa · Pedido #001\n" +
                "Cliente: Angela Quiñonez\n" +
                "Producto: Tacos al pastor x 3\n" +
                "Total: $255.00\n" +
                "Estado: listo para recoger"
        )
        contenidoInterno = interno.readText()

        val carpetaExterna = context.getExternalFilesDir(null)
        if (carpetaExterna != null) {
            val externo = File(carpetaExterna, "pedido_externo.txt")
            externo.writeText(
                "Reporte de ventas PideYa\n" +
                    "Pedidos del día: 12\n" +
                    "Ventas: $1,840.00\n" +
                    "Generado desde almacenamiento externo de la app"
            )
            rutaExterna = externo.absolutePath
            contenidoExterno = externo.readText()
        }
        actualizarLista()
    }

    fun leer() {
        contenidoInterno = File(context.filesDir, "pedido.txt")
            .takeIf { it.exists() }?.readText().orEmpty()
        val carpetaExterna = context.getExternalFilesDir(null)
        val externo = carpetaExterna?.let { File(it, "pedido_externo.txt") }
        rutaExterna = externo?.absolutePath.orEmpty()
        contenidoExterno = externo?.takeIf { it.exists() }?.readText().orEmpty()
        actualizarLista()
    }

    LaunchedEffect(Unit) {
        if (File(context.filesDir, "pedido.txt").exists()) leer() else escribir()
    }

    PracticeScaffold(
        title = "Práctica 11 · Archivos",
        subtitle = "Actividad 9.2",
        navController = navController
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("Almacenamiento interno", Icons.Filled.Folder) {
                InfoRow("Ruta", context.filesDir.absolutePath)
                Text(
                    text = "Contenido de pedido.txt",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                CodeBlock(contenidoInterno.ifBlank { "(vacío)" })
            }

            SectionCard("Almacenamiento externo de la app", Icons.Filled.Save) {
                InfoRow("Ruta", rutaExterna.ifBlank { "No disponible" })
                Text(
                    text = "Contenido de pedido_externo.txt",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                CodeBlock(contenidoExterno.ifBlank { "(vacío)" })
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { escribir() }, modifier = Modifier.weight(1f)) {
                    Text("Escribir")
                }
                OutlinedButton(onClick = { leer() }, modifier = Modifier.weight(1f)) {
                    Text("Leer")
                }
            }

            SectionCard("Archivos en filesDir (${archivos.size})", Icons.Filled.Folder) {
                if (archivos.isEmpty()) {
                    Text("Sin archivos")
                } else {
                    archivos.forEach { archivo ->
                        Text(
                            text = "• $archivo",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            SectionCard("Lectura y escritura", Icons.Filled.Code) {
                CodeBlock(
                    "val archivo = File(context.filesDir, \"pedido.txt\")\n" +
                        "archivo.writeText(\"Pedido #001\")\n" +
                        "val contenido = archivo.readText()"
                )
            }
        }
    }
}
