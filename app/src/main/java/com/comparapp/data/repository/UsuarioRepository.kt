package com.comparapp.data.repository

import com.comparapp.data.local.dao.UsuarioDao
import com.comparapp.data.local.entity.Usuario
import kotlinx.coroutines.flow.Flow

class UsuarioRepository(private val usuarioDao: UsuarioDao) {

    fun getUsuarioById(id: Long): Flow<Usuario?> =
        usuarioDao.getUsuarioById(id)

    suspend fun getUsuarioByIdSync(id: Long): Usuario? =
        usuarioDao.getUsuarioByIdSync(id)

    suspend fun getUsuarioByCorreo(correo: String): Usuario? =
        usuarioDao.getUsuarioByCorreo(correo)

    suspend fun insertUsuario(usuario: Usuario): Long =
        usuarioDao.insertUsuario(usuario)
}
