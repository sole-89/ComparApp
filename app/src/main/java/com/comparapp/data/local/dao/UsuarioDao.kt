package com.comparapp.data.local.dao

import androidx.room.*
import com.comparapp.data.local.entity.Usuario
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM Usuario WHERE idUsuario = :id")
    fun getUsuarioById(id: Long): Flow<Usuario?>

    @Query("SELECT * FROM Usuario WHERE idUsuario = :id")
    suspend fun getUsuarioByIdSync(id: Long): Usuario?

    @Query("SELECT * FROM Usuario WHERE correo = :correo LIMIT 1")
    suspend fun getUsuarioByCorreo(correo: String): Usuario?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsuario(usuario: Usuario): Long

    @Update
    suspend fun updateUsuario(usuario: Usuario)

    @Delete
    suspend fun deleteUsuario(usuario: Usuario)

    @Query("SELECT COUNT(*) FROM Usuario")
    suspend fun getCount(): Int
}
