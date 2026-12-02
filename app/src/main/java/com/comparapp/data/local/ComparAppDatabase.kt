package com.comparapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.comparapp.data.local.dao.*
import com.comparapp.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Base de datos principal de Room para ComparApp.
 * Incluye las 5 entidades del modelo de datos:
 * Producto, Establecimiento, Precio, Usuario y Comparacion.
 */
@Database(
    entities = [
        Producto::class,
        Establecimiento::class,
        Precio::class,
        Usuario::class,
        Comparacion::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ComparAppDatabase : RoomDatabase() {

    abstract fun productoDao(): ProductoDao
    abstract fun establecimientoDao(): EstablecimientoDao
    abstract fun precioDao(): PrecioDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun comparacionDao(): ComparacionDao

    companion object {
        @Volatile
        private var INSTANCE: ComparAppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): ComparAppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ComparAppDatabase::class.java,
                    "comparapp_database"
                )
                    .addCallback(ComparAppDatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class ComparAppDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        prepopulateDatabase(database)
                    }
                }
            }

            private suspend fun prepopulateDatabase(database: ComparAppDatabase) {
                val usuarioDao = database.usuarioDao()
                val establecimientoDao = database.establecimientoDao()
                val productoDao = database.productoDao()
                val precioDao = database.precioDao()

                // 1. Usuario inicial demo
                val idUsuario = usuarioDao.insertUsuario(
                    Usuario(
                        nombre = "Juan Pérez",
                        correo = "juan.perez@ejemplo.com",
                        contrasena = "123456"
                    )
                )

                // 2. Establecimientos iniciales
                val idLider = establecimientoDao.insertEstablecimiento(
                    Establecimiento(nombre = "Lider", direccion = "Av. Providencia 1234, Providencia")
                )
                val idJumbo = establecimientoDao.insertEstablecimiento(
                    Establecimiento(nombre = "Jumbo", direccion = "Av. Andrés Bello 2425 (Costanera)")
                )
                val idSantaIsabel = establecimientoDao.insertEstablecimiento(
                    Establecimiento(nombre = "Santa Isabel", direccion = "Manuel Montt 088, Providencia")
                )
                val idUnimarc = establecimientoDao.insertEstablecimiento(
                    Establecimiento(nombre = "Unimarc", direccion = "Av. Los Leones 1500, Providencia")
                )

                // 3. Productos iniciales
                val idProd1 = productoDao.insertProducto(
                    Producto(
                        nombre = "Aceite Vegetal 100% Maravilla",
                        marca = "Chef",
                        formato = "1 Litro",
                        codigoBarras = "7801234567890"
                    )
                )

                val idProd2 = productoDao.insertProducto(
                    Producto(
                        nombre = "Arroz Grado 1 Selección",
                        marca = "Tucapel",
                        formato = "1 Kg",
                        codigoBarras = "7802345678901"
                    )
                )

                val idProd3 = productoDao.insertProducto(
                    Producto(
                        nombre = "Leche Entera Natural",
                        marca = "Colun",
                        formato = "1 Litro",
                        codigoBarras = "7803456789012"
                    )
                )

                val idProd4 = productoDao.insertProducto(
                    Producto(
                        nombre = "Café Instantáneo Tradición",
                        marca = "Nescafé",
                        formato = "170 g",
                        codigoBarras = "7804567890123"
                    )
                )

                val idProd5 = productoDao.insertProducto(
                    Producto(
                        nombre = "Detergente Líquido Matic",
                        marca = "Omo",
                        formato = "3 Litros",
                        codigoBarras = "7805678901234"
                    )
                )

                val now = System.currentTimeMillis()

                // 4. Precios para Aceite Chef 1L
                precioDao.insertPrecio(Precio(valor = 2190.0, fechaActualizacion = now, idProducto = idProd1, idEstablecimiento = idLider))
                precioDao.insertPrecio(Precio(valor = 2490.0, fechaActualizacion = now, idProducto = idProd1, idEstablecimiento = idJumbo))
                precioDao.insertPrecio(Precio(valor = 2290.0, fechaActualizacion = now, idProducto = idProd1, idEstablecimiento = idSantaIsabel))
                precioDao.insertPrecio(Precio(valor = 2390.0, fechaActualizacion = now, idProducto = idProd1, idEstablecimiento = idUnimarc))

                // Precios para Arroz Tucapel 1Kg
                precioDao.insertPrecio(Precio(valor = 1490.0, fechaActualizacion = now, idProducto = idProd2, idEstablecimiento = idLider))
                precioDao.insertPrecio(Precio(valor = 1690.0, fechaActualizacion = now, idProducto = idProd2, idEstablecimiento = idJumbo))
                precioDao.insertPrecio(Precio(valor = 1550.0, fechaActualizacion = now, idProducto = idProd2, idEstablecimiento = idSantaIsabel))

                // Precios para Leche Colun 1L
                precioDao.insertPrecio(Precio(valor = 1090.0, fechaActualizacion = now, idProducto = idProd3, idEstablecimiento = idLider))
                precioDao.insertPrecio(Precio(valor = 1150.0, fechaActualizacion = now, idProducto = idProd3, idEstablecimiento = idJumbo))
                precioDao.insertPrecio(Precio(valor = 1050.0, fechaActualizacion = now, idProducto = idProd3, idEstablecimiento = idSantaIsabel))
                precioDao.insertPrecio(Precio(valor = 1120.0, fechaActualizacion = now, idProducto = idProd3, idEstablecimiento = idUnimarc))

                // Precios para Café Nescafé 170g
                precioDao.insertPrecio(Precio(valor = 5490.0, fechaActualizacion = now, idProducto = idProd4, idEstablecimiento = idLider))
                precioDao.insertPrecio(Precio(valor = 5990.0, fechaActualizacion = now, idProducto = idProd4, idEstablecimiento = idJumbo))
                precioDao.insertPrecio(Precio(valor = 5290.0, fechaActualizacion = now, idProducto = idProd4, idEstablecimiento = idSantaIsabel))

                // Precios para Detergente Omo 3L
                precioDao.insertPrecio(Precio(valor = 11990.0, fechaActualizacion = now, idProducto = idProd5, idEstablecimiento = idLider))
                precioDao.insertPrecio(Precio(valor = 12990.0, fechaActualizacion = now, idProducto = idProd5, idEstablecimiento = idJumbo))
                precioDao.insertPrecio(Precio(valor = 13490.0, fechaActualizacion = now, idProducto = idProd5, idEstablecimiento = idSantaIsabel))

                // 5. Comparación inicial de ejemplo
                val comparacionDao = database.comparacionDao()
                comparacionDao.insertComparacion(
                    Comparacion(
                        fecha = now - 86400000L,
                        precioMinimo = 2190.0,
                        ahorro = 300.0,
                        idUsuario = idUsuario,
                        idProducto = idProd1
                    )
                )
            }
        }
    }
}
