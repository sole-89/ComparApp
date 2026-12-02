package com.comparapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.comparapp.data.repository.*

/**
 * Factory para instanciar los ViewModels inyectando los repositorios correspondientes.
 */
class ViewModelFactory(
    private val productoRepository: ProductoRepository,
    private val precioRepository: PrecioRepository,
    private val comparacionRepository: ComparacionRepository,
    private val establecimientoRepository: EstablecimientoRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(ComparacionViewModel::class.java) -> {
                ComparacionViewModel(
                    productoRepository,
                    precioRepository,
                    comparacionRepository,
                    establecimientoRepository
                ) as T
            }
            modelClass.isAssignableFrom(ProductosViewModel::class.java) -> {
                ProductosViewModel(
                    productoRepository,
                    establecimientoRepository,
                    precioRepository
                ) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
