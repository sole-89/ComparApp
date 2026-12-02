package com.comparapp.data.local.model

/**
 * Modelo relacional que combina el precio con los datos del establecimiento y producto.
 */
data class PrecioDetallado(
    val idPrecio: Long,
    val valor: Double,
    val fechaActualizacion: Long,
    val idProducto: Long,
    val idEstablecimiento: Long,
    val nombreEstablecimiento: String,
    val direccionEstablecimiento: String
)
