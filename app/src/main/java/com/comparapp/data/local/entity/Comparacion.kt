package com.comparapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad Comparacion según el modelo de datos de ComparApp.
 * Atributos: idComparacion (PK), fecha, precioMinimo, ahorro, idUsuario (FK), idProducto (FK).
 * Relaciona Usuario y Producto, guardando el registro histórico de la comparación realizada.
 */
@Entity(
    tableName = "Comparacion",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Producto::class,
            parentColumns = ["idProducto"],
            childColumns = ["idProducto"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["idUsuario"]),
        Index(value = ["idProducto"])
    ]
)
data class Comparacion(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idComparacion")
    val idComparacion: Long = 0,

    @ColumnInfo(name = "fecha")
    val fecha: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "precioMinimo")
    val precioMinimo: Double,

    @ColumnInfo(name = "ahorro")
    val ahorro: Double,

    @ColumnInfo(name = "idUsuario")
    val idUsuario: Long,

    @ColumnInfo(name = "idProducto")
    val idProducto: Long
)
