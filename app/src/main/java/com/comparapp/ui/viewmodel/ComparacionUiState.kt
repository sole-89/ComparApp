package com.comparapp.ui.viewmodel

import com.comparapp.data.local.entity.Producto
import com.comparapp.data.local.model.PrecioDetallado

/**
 * Estado inmutable de la UI para la pantalla de comparación de precios en ComparApp.
 */
data class ComparacionUiState(
    val productoSeleccionado: Producto? = null,
    val productoSugeridoRemoto: Producto? = null,
    val precios: List<PrecioDetallado> = emptyList(),
    val precioMinimo: Double? = null,
    val precioMaximo: Double? = null,
    val ahorroPotencial: Double = 0.0,
    val mejorEstablecimiento: String? = null,
    val isLoading: Boolean = false,
    val mensajeInfo: String? = null,
    val busquedaQuery: String = "",
    val resultadosBusqueda: List<Producto> = emptyList(),
    val codigoNoEncontrado: String? = null,
    val formatoCodigoDetectado: String? = null
)
