package com.comparapp.data.local.dao

import androidx.room.*
import com.comparapp.data.local.entity.Precio
import com.comparapp.data.local.model.PrecioDetallado
import kotlinx.coroutines.flow.Flow

@Dao
interface PrecioDao {
    @Query("SELECT * FROM Precio WHERE idProducto = :idProducto")
    fun getPreciosPorProducto(idProducto: Long): Flow<List<Precio>>

    @Query("""
        SELECT p.idPrecio, p.valor, p.fechaActualizacion, p.idProducto, p.idEstablecimiento,
               e.nombre AS nombreEstablecimiento, e.direccion AS direccionEstablecimiento
        FROM Precio p
        INNER JOIN Establecimiento e ON p.idEstablecimiento = e.idEstablecimiento
        WHERE p.idProducto = :idProducto
        ORDER BY p.valor ASC
    """)
    fun getPreciosDetalladosPorProducto(idProducto: Long): Flow<List<PrecioDetallado>>

    @Query("SELECT MIN(valor) FROM Precio WHERE idProducto = :idProducto")
    suspend fun getPrecioMinimo(idProducto: Long): Double?

    @Query("SELECT MAX(valor) FROM Precio WHERE idProducto = :idProducto")
    suspend fun getPrecioMaximo(idProducto: Long): Double?

    @Query("SELECT * FROM Precio WHERE idProducto = :idProducto AND idEstablecimiento = :idEstablecimiento LIMIT 1")
    suspend fun getPrecioByProductoYEstablecimiento(idProducto: Long, idEstablecimiento: Long): Precio?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrecio(precio: Precio): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrecios(precios: List<Precio>): List<Long>

    @Update
    suspend fun updatePrecio(precio: Precio)

    @Delete
    suspend fun deletePrecio(precio: Precio)

    @Query("SELECT COUNT(*) FROM Precio")
    suspend fun getCount(): Int
}
