package com.comparapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad Precio según el modelo de datos de ComparApp.
 * Atributos: idPrecio (PK), valor, fechaActualizacion, idProducto (FK), idEstablecimiento (FK).
 * Relaciona Producto y Establecimiento y almacena el valor y la fecha de actualización.
 */
@Entity(
    tableName = "Precio",
    foreignKeys = [
        ForeignKey(
            entity = Producto::class,
            parentColumns = ["idProducto"],
            childColumns = ["idProducto"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Establecimiento::class,
            parentColumns = ["idEstablecimiento"],
            childColumns = ["idEstablecimiento"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["idProducto"]),
        Index(value = ["idEstablecimiento"])
    ]
)
data class Precio(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idPrecio")
    val idPrecio: Long = 0,

    @ColumnInfo(name = "valor")
    val valor: Double,

    @ColumnInfo(name = "fechaActualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "idProducto")
    val idProducto: Long,

    @ColumnInfo(name = "idEstablecimiento")
    val idEstablecimiento: Long
)
