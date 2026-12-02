package com.comparapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad Establecimiento según el modelo de datos de ComparApp.
 * Atributos: idEstablecimiento (PK), nombre, direccion.
 */
@Entity(tableName = "Establecimiento")
data class Establecimiento(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idEstablecimiento")
    val idEstablecimiento: Long = 0,

    @ColumnInfo(name = "nombre")
    val nombre: String,

    @ColumnInfo(name = "direccion")
    val direccion: String
)
