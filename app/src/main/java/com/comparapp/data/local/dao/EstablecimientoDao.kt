package com.comparapp.data.local.dao

import androidx.room.*
import com.comparapp.data.local.entity.Establecimiento
import kotlinx.coroutines.flow.Flow

@Dao
interface EstablecimientoDao {
    @Query("SELECT * FROM Establecimiento ORDER BY nombre ASC")
    fun getAllEstablecimientos(): Flow<List<Establecimiento>>

    @Query("SELECT * FROM Establecimiento WHERE idEstablecimiento = :id")
    suspend fun getEstablecimientoById(id: Long): Establecimiento?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEstablecimiento(establecimiento: Establecimiento): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEstablecimientos(establecimientos: List<Establecimiento>): List<Long>

    @Update
    suspend fun updateEstablecimiento(establecimiento: Establecimiento)

    @Delete
    suspend fun deleteEstablecimiento(establecimiento: Establecimiento)

    @Query("SELECT COUNT(*) FROM Establecimiento")
    suspend fun getCount(): Int
}
