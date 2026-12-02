package com.comparapp.data.local.dao

import androidx.room.*
import com.comparapp.data.local.entity.Comparacion
import com.comparapp.data.local.model.ComparacionDetallada
import kotlinx.coroutines.flow.Flow

@Dao
interface ComparacionDao {
    @Query("SELECT * FROM Comparacion WHERE idUsuario = :idUsuario ORDER BY fecha DESC")
    fun getComparacionesPorUsuario(idUsuario: Long): Flow<List<Comparacion>>

    @Query("""
        SELECT c.idComparacion, c.fecha, c.precioMinimo, c.ahorro,
               c.idUsuario, u.nombre AS nombreUsuario,
               c.idProducto, p.nombre AS nombreProducto, p.marca AS marcaProducto, p.formato AS formatoProducto
        FROM Comparacion c
        INNER JOIN Usuario u ON c.idUsuario = u.idUsuario
        INNER JOIN Producto p ON c.idProducto = p.idProducto
        ORDER BY c.fecha DESC
    """)
    fun getHistorialComparaciones(): Flow<List<ComparacionDetallada>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComparacion(comparacion: Comparacion): Long

    @Delete
    suspend fun deleteComparacion(comparacion: Comparacion)

    @Query("DELETE FROM Comparacion WHERE idComparacion = :idComparacion")
    suspend fun deleteComparacionById(idComparacion: Long)

    @Query("DELETE FROM Comparacion")
    suspend fun clearAll()

    @Query("DELETE FROM Comparacion")
    suspend fun borrarTodo()

    @Query("DELETE FROM Comparacion")
    suspend fun vaciarHistorial()
}
