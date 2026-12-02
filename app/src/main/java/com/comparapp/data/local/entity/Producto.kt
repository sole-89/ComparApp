package com.comparapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad Producto según el modelo de datos de ComparApp.
 * Atributos: idProducto (PK), nombre, marca, formato, codigoBarras.
 */
@Entity(
    tableName = "Producto",
    indices = [Index(value = ["codigoBarras"], unique = true)]
)
data class Producto(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idProducto")
    val idProducto: Long = 0,

    @ColumnInfo(name = "nombre")
    val nombre: String,

    @ColumnInfo(name = "marca")
    val marca: String,

    @ColumnInfo(name = "formato")
    val formato: String,

    @ColumnInfo(name = "codigoBarras")
    val codigoBarras: String
)
