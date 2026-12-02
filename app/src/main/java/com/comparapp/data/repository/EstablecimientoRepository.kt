package com.comparapp.data.repository

import com.comparapp.data.local.dao.EstablecimientoDao
import com.comparapp.data.local.entity.Establecimiento
import kotlinx.coroutines.flow.Flow

class EstablecimientoRepository(private val establecimientoDao: EstablecimientoDao) {

    val allEstablecimientos: Flow<List<Establecimiento>> =
        establecimientoDao.getAllEstablecimientos()

    suspend fun getEstablecimientoById(id: Long): Establecimiento? =
        establecimientoDao.getEstablecimientoById(id)

    suspend fun insertEstablecimiento(establecimiento: Establecimiento): Long =
        establecimientoDao.insertEstablecimiento(establecimiento)

    suspend fun updateEstablecimiento(establecimiento: Establecimiento) =
        establecimientoDao.updateEstablecimiento(establecimiento)

    suspend fun deleteEstablecimiento(establecimiento: Establecimiento) =
        establecimientoDao.deleteEstablecimiento(establecimiento)
}
