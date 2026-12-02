package com.comparapp.data.local.dao

import androidx.room.*
import com.comparapp.data.local.entity.Producto
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {
    @Query("SELECT * FROM Producto ORDER BY nombre ASC")
    fun getAllProductos(): Flow<List<Producto>>

    @Query("SELECT * FROM Producto WHERE idProducto = :id")
    fun getProductoById(id: Long): Flow<Producto?>

    @Query("SELECT * FROM Producto WHERE idProducto = :id")
    suspend fun getProductoByIdSync(id: Long): Producto?

    @Query("SELECT * FROM Producto WHERE codigoBarras = :codigo LIMIT 1")
    suspend fun getProductoByCodigoBarras(codigo: String): Producto?

    @Query("SELECT * FROM Producto WHERE nombre LIKE '%' || :query || '%' OR marca LIKE '%' || :query || '%' OR codigoBarras = :query")
    fun searchProductos(query: String): Flow<List<Producto>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducto(producto: Producto): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProductos(productos: List<Producto>): List<Long>

    @Update
    suspend fun updateProducto(producto: Producto)

    @Delete
    suspend fun deleteProducto(producto: Producto)

    @Query("DELETE FROM Producto WHERE idProducto = :idProducto")
    suspend fun deleteProductoById(idProducto: Long)

    @Query("DELETE FROM Producto")
    suspend fun deleteAllProductos()

    @Query("DELETE FROM Producto")
    suspend fun clearAllProductos()

    @Query("SELECT COUNT(*) FROM Producto")
    suspend fun getCount(): Int
}
