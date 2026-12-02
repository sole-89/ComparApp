package com.comparapp.data.repository

import com.comparapp.data.local.dao.ComparacionDao
import com.comparapp.data.local.entity.Comparacion
import com.comparapp.data.local.model.ComparacionDetallada
import kotlinx.coroutines.flow.Flow

class ComparacionRepository(private val comparacionDao: ComparacionDao) {

    val historialComparaciones: Flow<List<ComparacionDetallada>> =
        comparacionDao.getHistorialComparaciones()

    fun getComparacionesPorUsuario(idUsuario: Long): Flow<List<Comparacion>> =
        comparacionDao.getComparacionesPorUsuario(idUsuario)

    suspend fun insertComparacion(comparacion: Comparacion): Long =
        comparacionDao.insertComparacion(comparacion)

    suspend fun deleteComparacion(comparacion: Comparacion) =
        comparacionDao.deleteComparacion(comparacion)

    suspend fun deleteComparacionById(idComparacion: Long) =
        comparacionDao.deleteComparacionById(idComparacion)

    suspend fun clearAll() =
        comparacionDao.clearAll()

    suspend fun borrarTodo() =
        comparacionDao.borrarTodo()

    suspend fun vaciarHistorial() =
        comparacionDao.vaciarHistorial()
}
