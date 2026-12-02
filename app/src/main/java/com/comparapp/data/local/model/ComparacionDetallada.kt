package com.comparapp.data.local.model

/**
 * Modelo relacional para visualizar el historial de comparaciones con detalles de producto y usuario.
 */
data class ComparacionDetallada(
    val idComparacion: Long,
    val fecha: Long,
    val precioMinimo: Double,
    val ahorro: Double,
    val idUsuario: Long,
    val nombreUsuario: String,
    val idProducto: Long,
    val nombreProducto: String,
    val marcaProducto: String,
    val formatoProducto: String
)
