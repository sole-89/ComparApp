package com.comparapp

import android.app.Application
import com.comparapp.data.local.ComparAppDatabase
import com.comparapp.data.repository.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * Application class para ComparApp.
 * Centraliza la creación perezosa de la base de datos Room y los repositorios MVVM.
 */
class ComparAppApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob())

    val database by lazy {
        ComparAppDatabase.getDatabase(this, applicationScope)
    }

    val productoRepository by lazy {
        ProductoRepository(database.productoDao())
    }

    val establecimientoRepository by lazy {
        EstablecimientoRepository(database.establecimientoDao())
    }

    val precioRepository by lazy {
        PrecioRepository(database.precioDao())
    }

    val comparacionRepository by lazy {
        ComparacionRepository(database.comparacionDao())
    }

    val usuarioRepository by lazy {
        UsuarioRepository(database.usuarioDao())
    }
}
