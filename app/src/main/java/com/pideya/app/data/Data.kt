package com.pideya.app.data

import android.Manifest
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.pideya.app.MainActivity
import com.pideya.app.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------------------------------------------------------------------------
// Entidades Room
// ---------------------------------------------------------------------------

@Entity(tableName = "productos")
data class Producto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val precio: Double,
    val categoria: String = "Comida"
)

@Entity(tableName = "tareas")
data class Tarea(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titulo: String,
    val completada: Boolean = false,
    val creada: Long = System.currentTimeMillis()
)

@Entity(tableName = "publicaciones")
data class Publicacion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val autor: String,
    val texto: String,
    val imagen: String? = null,
    val likes: Int = 0,
    val fecha: Long = System.currentTimeMillis()
)

@Dao
interface PideYaDao {
    @Query("SELECT * FROM productos ORDER BY id DESC")
    fun productos(): Flow<List<Producto>>

    @Insert
    suspend fun insertarProducto(producto: Producto): Long

    @Update
    suspend fun actualizarProducto(producto: Producto)

    @Delete
    suspend fun borrarProducto(producto: Producto)

    @Query("SELECT * FROM tareas ORDER BY completada ASC, creada DESC")
    fun tareas(): Flow<List<Tarea>>

    @Insert
    suspend fun insertarTarea(tarea: Tarea): Long

    @Update
    suspend fun actualizarTarea(tarea: Tarea)

    @Delete
    suspend fun borrarTarea(tarea: Tarea)

    @Query("DELETE FROM tareas WHERE completada = 1")
    suspend fun borrarTareasCompletadas()

    @Query("SELECT * FROM publicaciones ORDER BY fecha DESC")
    fun publicaciones(): Flow<List<Publicacion>>

    @Insert
    suspend fun insertarPublicacion(publicacion: Publicacion): Long

    @Delete
    suspend fun borrarPublicacion(publicacion: Publicacion)

    @Query("UPDATE publicaciones SET likes = likes + 1 WHERE id = :id")
    suspend fun darLike(id: Long)
}

@Database(
    entities = [Producto::class, Tarea::class, Publicacion::class],
    version = 1,
    exportSchema = false
)
abstract class PideYaDb : RoomDatabase() {
    abstract fun dao(): PideYaDao

    companion object {
        @Volatile
        private var INSTANCE: PideYaDb? = null

        fun get(context: Context): PideYaDb = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                PideYaDb::class.java,
                "pideya.db"
            ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
        }
    }
}

// ---------------------------------------------------------------------------
// SharedPreferences
// ---------------------------------------------------------------------------

class SessionStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("pideya_session", Context.MODE_PRIVATE)

    val nombre: String get() = prefs.getString("nombre", "").orEmpty()
    val correo: String get() = prefs.getString("correo", "").orEmpty()
    val edad: Int get() = prefs.getInt("edad", 0)

    fun guardar(nombre: String, correo: String, edad: Int) {
        prefs.edit()
            .putString("nombre", nombre)
            .putString("correo", correo)
            .putInt("edad", edad)
            .apply()
    }

    fun limpiar() {
        prefs.edit().clear().apply()
    }
}

object WorkLog {
    private const val PREFS = "pideya_work"

    fun registrar(context: Context, texto: String) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val anterior = prefs.getString("historial", "").orEmpty()
        val hora = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val nuevo = "• [$hora] $texto" + if (anterior.isBlank()) "" else "\n$anterior"
        prefs.edit().putString("historial", nuevo).putString("ultima", hora).apply()
    }

    fun ultima(context: Context): String =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("ultima", "").orEmpty()

    fun historial(context: Context): String =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("historial", "").orEmpty()
}

// ---------------------------------------------------------------------------
// Retrofit
// ---------------------------------------------------------------------------

data class PostDto(
    val userId: Int = 0,
    val id: Int = 0,
    val title: String = "",
    val body: String = ""
)

interface PideYaApi {
    @GET("posts")
    suspend fun posts(): List<PostDto>
}

object ApiClient {
    val api: PideYaApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PideYaApi::class.java)
    }
}

// ---------------------------------------------------------------------------
// ViewModels
// ---------------------------------------------------------------------------

class ProductosViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = PideYaDb.get(app).dao()
    val productos: StateFlow<List<Producto>> = dao.productos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun agregar(nombre: String, precio: Double, categoria: String) {
        viewModelScope.launch {
            dao.insertarProducto(Producto(nombre = nombre, precio = precio, categoria = categoria))
        }
    }

    fun actualizar(producto: Producto) {
        viewModelScope.launch { dao.actualizarProducto(producto) }
    }

    fun borrar(producto: Producto) {
        viewModelScope.launch { dao.borrarProducto(producto) }
    }

    fun sembrar() {
        viewModelScope.launch {
            if (dao.productos().first().isEmpty()) {
                dao.insertarProducto(Producto(nombre = "Tacos al pastor", precio = 85.0, categoria = "Comida"))
                dao.insertarProducto(Producto(nombre = "Agua de horchata", precio = 25.0, categoria = "Bebida"))
                dao.insertarProducto(Producto(nombre = "Flan napolitano", precio = 35.0, categoria = "Postre"))
            }
        }
    }
}

class TareasViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = PideYaDb.get(app).dao()
    val tareas: StateFlow<List<Tarea>> = dao.tareas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun agregar(titulo: String) {
        viewModelScope.launch { dao.insertarTarea(Tarea(titulo = titulo)) }
    }

    fun alternar(tarea: Tarea) {
        viewModelScope.launch { dao.actualizarTarea(tarea.copy(completada = !tarea.completada)) }
    }

    fun borrar(tarea: Tarea) {
        viewModelScope.launch { dao.borrarTarea(tarea) }
    }

    fun limpiarCompletadas() {
        viewModelScope.launch { dao.borrarTareasCompletadas() }
    }

    fun sembrar() {
        viewModelScope.launch {
            if (dao.tareas().first().isEmpty()) {
                dao.insertarTarea(Tarea(titulo = "Confirmar pedido de tacos", completada = true))
                dao.insertarTarea(Tarea(titulo = "Entregar pedido a domicilio"))
                dao.insertarTarea(Tarea(titulo = "Actualizar menú del día"))
                dao.insertarTarea(Tarea(titulo = "Comprar insumos para el negocio", completada = true))
            }
        }
    }
}

class PublicacionesViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = PideYaDb.get(app).dao()
    val publicaciones: StateFlow<List<Publicacion>> = dao.publicaciones()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun publicar(texto: String, imagen: String?) {
        viewModelScope.launch {
            dao.insertarPublicacion(
                Publicacion(autor = "Angela Quiñonez", texto = texto, imagen = imagen)
            )
        }
    }

    fun darLike(publicacion: Publicacion) {
        viewModelScope.launch { dao.darLike(publicacion.id) }
    }

    fun borrar(publicacion: Publicacion) {
        viewModelScope.launch { dao.borrarPublicacion(publicacion) }
    }

    fun sembrar() {
        viewModelScope.launch {
            if (dao.publicaciones().first().isEmpty()) {
                dao.insertarPublicacion(
                    Publicacion(
                        autor = "Angela Quiñonez",
                        texto = "Hoy arrancamos PideYa: pedidos y citas para los negocios de la comunidad. ¡Bienvenidos!",
                        imagen = "https://picsum.photos/seed/pideya-social-1/900/560",
                        likes = 12
                    )
                )
                dao.insertarPublicacion(
                    Publicacion(
                        autor = "Carlos Méndez",
                        texto = "Pedido entregado en 18 minutos. Excelente servicio de la taquería del barrio.",
                        imagen = "https://picsum.photos/seed/pideya-social-2/900/560",
                        likes = 7
                    )
                )
            }
        }
    }
}

sealed interface PedidosUiState {
    data object Loading : PedidosUiState
    data class Success(val pedidos: List<PedidoDemo>) : PedidosUiState
    data class Error(val mensaje: String) : PedidosUiState
}

data class PedidoDemo(
    val folio: String,
    val cliente: String,
    val total: Double,
    val estado: String
)

class MvvmViewModel : ViewModel() {
    private val _state = kotlinx.coroutines.flow.MutableStateFlow<PedidosUiState>(PedidosUiState.Loading)
    val state: StateFlow<PedidosUiState> = _state.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _state.value = PedidosUiState.Loading
            delay(1_200)
            _state.value = PedidosUiState.Success(
                listOf(
                    PedidoDemo("P-1042", "María López", 185.0, "Listo"),
                    PedidoDemo("P-1043", "Jorge Ruiz", 320.0, "En camino"),
                    PedidoDemo("P-1044", "Ana Torres", 95.0, "Preparando")
                )
            )
        }
    }

    fun provocarError() {
        viewModelScope.launch {
            _state.value = PedidosUiState.Loading
            delay(900)
            _state.value = PedidosUiState.Error("No se pudo conectar con el servidor de pedidos. Revisa tu red e inténtalo de nuevo.")
        }
    }
}

// ---------------------------------------------------------------------------
// WorkManager
// ---------------------------------------------------------------------------

class SyncWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        return try {
            WorkLog.registrar(applicationContext, "Sincronización de pedidos completada")
            delay(2_500)
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}

// ---------------------------------------------------------------------------
// Notificaciones
// ---------------------------------------------------------------------------

object Notifier {
    const val CANAL = "pideya_pedidos"

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val canal = NotificationChannel(
                CANAL,
                "Pedidos PideYa",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos de pedidos listos, entregas y recordatorios de PideYa"
            }
            manager.createNotificationChannel(canal)
        }
    }

    fun enviar(context: Context, titulo: String, mensaje: String) {
        crearCanal(context)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("pideya://pedidos"),
            context,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notificacion = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_stat_pideya)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        NotificationManagerCompat.from(context)
            .notify((System.currentTimeMillis() % 10_000).toInt(), notificacion)
    }
}
