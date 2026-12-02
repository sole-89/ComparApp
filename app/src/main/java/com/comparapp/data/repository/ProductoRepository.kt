package com.comparapp.data.repository

import com.comparapp.data.local.dao.ProductoDao
import com.comparapp.data.local.entity.Producto
import kotlinx.coroutines.flow.Flow

class ProductoRepository(private val productoDao: ProductoDao) {

    val allProductos: Flow<List<Producto>> = productoDao.getAllProductos()

    fun searchProductos(query: String): Flow<List<Producto>> =
        productoDao.searchProductos(query)

    fun getProductoById(id: Long): Flow<Producto?> =
        productoDao.getProductoById(id)

    suspend fun getProductoByIdSync(id: Long): Producto? =
        productoDao.getProductoByIdSync(id)

    suspend fun getProductoByCodigoBarras(codigo: String): Producto? =
        productoDao.getProductoByCodigoBarras(codigo)

    suspend fun insertProducto(producto: Producto): Long =
        productoDao.insertProducto(producto)

    suspend fun updateProducto(producto: Producto) =
        productoDao.updateProducto(producto)

    suspend fun deleteProducto(producto: Producto) =
        productoDao.deleteProducto(producto)

    suspend fun deleteProductoById(idProducto: Long) =
        productoDao.deleteProductoById(idProducto)

    suspend fun deleteAllProductos() =
        productoDao.deleteAllProductos()

    suspend fun clearAllProductos() =
        productoDao.clearAllProductos()
}
