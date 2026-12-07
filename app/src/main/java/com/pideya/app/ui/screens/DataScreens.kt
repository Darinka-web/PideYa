package com.pideya.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.pideya.app.data.Producto
import com.pideya.app.data.ProductosViewModel
import com.pideya.app.data.Tarea
import com.pideya.app.data.TareasViewModel
import com.pideya.app.ui.CodeBlock
import com.pideya.app.ui.PracticeScaffold
import com.pideya.app.ui.ScreenColumn
import com.pideya.app.ui.SectionCard
import com.pideya.app.ui.SoftDivider
import java.util.Locale

@Composable
fun RoomScreen(
    navController: NavController,
    vm: ProductosViewModel = viewModel()
) {
    val productos by vm.productos.collectAsState()
    var nombre by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Comida") }
    var editando by remember { mutableStateOf<Producto?>(null) }

    LaunchedEffect(Unit) { vm.sembrar() }

    PracticeScaffold(
        title = "Práctica 08 · Room",
        subtitle = "Actividad 7.1",
        navController = navController
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("Nuevo producto", Icons.Filled.Add) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del producto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = precio,
                    onValueChange = { precio = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Precio (MXN)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Comida", "Bebida", "Postre").forEach { opcion ->
                        FilterChip(
                            selected = categoria == opcion,
                            onClick = { categoria = opcion },
                            label = { Text(opcion) }
                        )
                    }
                }
                val precioNum = precio.toDoubleOrNull()
                Button(
                    onClick = {
                        if (nombre.isNotBlank() && precioNum != null) {
                            vm.agregar(nombre.trim(), precioNum, categoria)
                            nombre = ""
                            precio = ""
                        }
                    },
                    enabled = nombre.isNotBlank() && precioNum != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Agregar a Room")
                }
            }

            SectionCard("Productos guardados (${productos.size})", Icons.Filled.Storefront) {
                if (productos.isEmpty()) {
                    Text(
                        text = "Todavía no hay productos. Agrega el primero.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column {
                        productos.forEachIndexed { index, producto ->
                            ProductoRow(
                                producto = producto,
                                onEditar = { editando = producto },
                                onBorrar = { vm.borrar(producto) }
                            )
                            if (index != productos.lastIndex) SoftDivider()
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total del catálogo", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "$" + String.format(Locale.getDefault(), "%.2f", productos.sumOf { it.precio }),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            SectionCard("Room: entidad, DAO y base de datos", Icons.Filled.Code) {
                Text(
                    text = "Los productos se leen como Flow y cualquier cambio se refleja automáticamente en la interfaz.",
                    style = MaterialTheme.typography.bodyMedium
                )
                CodeBlock(
                    "@Entity(tableName = \"productos\")\n" +
                        "data class Producto(@PrimaryKey(autoGenerate = true) val id: Long = 0, ...)\n\n" +
                        "@Query(\"SELECT * FROM productos ORDER BY id DESC\")\n" +
                        "fun productos(): Flow<List<Producto>>"
                )
            }
        }
    }

    val productoEditando = editando
    if (productoEditando != null) {
        EditarProductoDialog(
            producto = productoEditando,
            onDismiss = { editando = null },
            onSave = {
                vm.actualizar(it)
                editando = null
            }
        )
    }
}

@Composable
private fun ProductoRow(
    producto: Producto,
    onEditar: () -> Unit,
    onBorrar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = producto.nombre,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = producto.categoria,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        Text(
            text = "$" + String.format(Locale.getDefault(), "%.2f", producto.precio),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        IconButton(onClick = onEditar) {
            Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.secondary)
        }
        IconButton(onClick = onBorrar) {
            Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun EditarProductoDialog(
    producto: Producto,
    onDismiss: () -> Unit,
    onSave: (Producto) -> Unit
) {
    var nombre by remember(producto.id) { mutableStateOf(producto.nombre) }
    var precio by remember(producto.id) { mutableStateOf(producto.precio.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar producto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = precio,
                    onValueChange = { precio = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Precio") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val numero = precio.toDoubleOrNull()
                    if (nombre.isNotBlank() && numero != null) {
                        onSave(producto.copy(nombre = nombre.trim(), precio = numero))
                    }
                }
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun TareasScreen(
    navController: NavController,
    vm: TareasViewModel = viewModel()
) {
    val tareas by vm.tareas.collectAsState()
    var nueva by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todas") }
    val completadas = tareas.count { it.completada }
    val visibles = when (filtro) {
        "Pendientes" -> tareas.filter { !it.completada }
        "Completadas" -> tareas.filter { it.completada }
        else -> tareas
    }

    LaunchedEffect(Unit) { vm.sembrar() }

    PracticeScaffold(
        title = "Mini Proyecto 02 · Tareas",
        subtitle = "Actividad 7.2",
        navController = navController,
        actions = {
            IconButton(onClick = { vm.limpiarCompletadas() }) {
                Icon(Icons.Filled.Delete, contentDescription = "Borrar completadas")
            }
        }
    ) { padding ->
        ScreenColumn(padding) {
            SectionCard("Progreso del día", Icons.Filled.CheckCircle) {
                Text(
                    text = "$completadas de ${tareas.size} tareas completadas",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                val progreso = if (tareas.isEmpty()) 0f else completadas.toFloat() / tareas.size
                LinearProgressIndicator(
                    progress = { progreso },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
            }

            SectionCard("Nueva tarea", Icons.Filled.Add) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = nueva,
                        onValueChange = { nueva = it },
                        label = { Text("¿Qué hay que hacer?") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Button(onClick = {
                        if (nueva.isNotBlank()) {
                            vm.agregar(nueva.trim())
                            nueva = ""
                        }
                    }) {
                        Icon(Icons.Filled.Add, contentDescription = "Agregar")
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todas", "Pendientes", "Completadas").forEach { opcion ->
                    FilterChip(
                        selected = filtro == opcion,
                        onClick = { filtro = opcion },
                        label = { Text(opcion) }
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    if (visibles.isEmpty()) {
                        Text(
                            text = "No hay tareas en este filtro.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        visibles.forEachIndexed { index, tarea ->
                            TareaRow(
                                tarea = tarea,
                                onToggle = { vm.alternar(tarea) },
                                onBorrar = { vm.borrar(tarea) }
                            )
                            if (index != visibles.lastIndex) HorizontalDivider()
                        }
                    }
                }
            }

            SectionCard("Room + estado + toolbar", Icons.Filled.Code) {
                Text(
                    text = "La lista se actualiza sola gracias a Flow. La papelera del toolbar elimina las tareas completadas.",
                    style = MaterialTheme.typography.bodyMedium
                )
                CodeBlock(
                    "@Update suspend fun actualizarTarea(tarea: Tarea)\n" +
                        "@Query(\"DELETE FROM tareas WHERE completada = 1\")\n" +
                        "suspend fun borrarTareasCompletadas()"
                )
            }
        }
    }
}

@Composable
private fun TareaRow(
    tarea: Tarea,
    onToggle: () -> Unit,
    onBorrar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = tarea.completada, onCheckedChange = { onToggle() })
        Text(
            text = tarea.titulo,
            style = MaterialTheme.typography.bodyLarge,
            textDecoration = if (tarea.completada) TextDecoration.LineThrough else TextDecoration.None,
            color = if (tarea.completada) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onBorrar) {
            Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
        }
    }
}
