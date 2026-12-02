package com.comparapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.comparapp.data.local.entity.Precio
import com.comparapp.data.local.entity.Producto
import com.comparapp.data.repository.EstablecimientoRepository
import com.comparapp.data.repository.PrecioRepository
import com.comparapp.data.repository.ProductoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel para gestionar el catálogo de productos y el registro de nuevos precios por establecimiento.
 */
class ProductosViewModel(
    private val productoRepository: ProductoRepository,
    private val establecimientoRepository: EstablecimientoRepository,
    private val precioRepository: PrecioRepository
) : ViewModel() {

    val productos = productoRepository.allProductos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val establecimientos = establecimientoRepository.allEstablecimientos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun agregarProducto(
        nombre: String,
        marca: String,
        formato: String,
        codigoBarras: String,
        onSuccess: (Producto) -> Unit
    ) {
        viewModelScope.launch {
            val prod = Producto(
                nombre = nombre.trim(),
                marca = marca.trim(),
                formato = formato.trim(),
                codigoBarras = codigoBarras.trim()
            )
            val id = productoRepository.insertProducto(prod)
            onSuccess(prod.copy(idProducto = id))
        }
    }

    fun agregarPrecio(
        idProducto: Long,
        idEstablecimiento: Long,
        valor: Double,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val precio = Precio(
                valor = valor,
                fechaActualizacion = System.currentTimeMillis(),
                idProducto = idProducto,
                idEstablecimiento = idEstablecimiento
            )
            precioRepository.insertPrecio(precio)
            onSuccess()
        }
    }
}
