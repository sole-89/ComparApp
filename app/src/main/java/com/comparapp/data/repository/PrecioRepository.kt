package com.comparapp.data.repository

import com.comparapp.data.local.dao.PrecioDao
import com.comparapp.data.local.entity.Precio
import com.comparapp.data.local.model.PrecioDetallado
import kotlinx.coroutines.flow.Flow

class PrecioRepository(private val precioDao: PrecioDao) {

    fun getPreciosDetalladosPorProducto(idProducto: Long): Flow<List<PrecioDetallado>> =
        precioDao.getPreciosDetalladosPorProducto(idProducto)

    fun getPreciosPorProducto(idProducto: Long): Flow<List<Precio>> =
        precioDao.getPreciosPorProducto(idProducto)

    suspend fun getPrecioMinimo(idProducto: Long): Double? =
        precioDao.getPrecioMinimo(idProducto)

    suspend fun getPrecioMaximo(idProducto: Long): Double? =
        precioDao.getPrecioMaximo(idProducto)

    suspend fun insertPrecio(precio: Precio): Long =
        precioDao.insertPrecio(precio)

    suspend fun insertPrecios(precios: List<Precio>): List<Long> =
        precioDao.insertPrecios(precios)

    suspend fun updatePrecio(precio: Precio) =
        precioDao.updatePrecio(precio)

    suspend fun deletePrecio(precio: Precio) =
        precioDao.deletePrecio(precio)
}
