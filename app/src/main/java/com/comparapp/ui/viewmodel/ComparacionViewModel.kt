package com.comparapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.comparapp.data.local.entity.Comparacion
import com.comparapp.data.local.entity.Producto
import com.comparapp.data.remote.OpenFoodFactsRepository
import com.comparapp.data.repository.ComparacionRepository
import com.comparapp.data.repository.PrecioRepository
import com.comparapp.data.repository.ProductoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel principal encargado del flujo de comparación de precios,
 * escaneo de productos y guardado en el historial de la base de datos local.
 */
class ComparacionViewModel(
    private val productoRepository: ProductoRepository,
    private val precioRepository: PrecioRepository,
    private val comparacionRepository: ComparacionRepository,
    private val establecimientoRepository: com.comparapp.data.repository.EstablecimientoRepository,
    private val openFoodFactsRepository: OpenFoodFactsRepository = OpenFoodFactsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ComparacionUiState())
    val uiState: StateFlow<ComparacionUiState> = _uiState.asStateFlow()

    val historialComparaciones = comparacionRepository.historialComparaciones
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val todosLosProductos = productoRepository.allProductos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Seleccionar automáticamente el primer producto disponible si existe
        viewModelScope.launch {
            todosLosProductos.collect { productos ->
                if (_uiState.value.productoSeleccionado == null && productos.isNotEmpty()) {
                    seleccionarProducto(productos.first())
                }
            }
        }
    }

    fun onBusquedaChange(query: String) {
        _uiState.update { it.copy(busquedaQuery = query) }
        if (query.isBlank()) {
            _uiState.update { it.copy(resultadosBusqueda = emptyList()) }
        } else {
            viewModelScope.launch {
                productoRepository.searchProductos(query).collect { results ->
                    _uiState.update { it.copy(resultadosBusqueda = results) }
                }
            }
        }
    }

    fun escanearCodigoBarras(codigo: String, formato: String = "EAN-13") {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    mensajeInfo = null,
                    codigoNoEncontrado = null,
                    productoSugeridoRemoto = null
                )
            }
            val codigoLimpio = codigo.trim()
            val prodLocal = productoRepository.getProductoByCodigoBarras(codigoLimpio)
            if (prodLocal != null) {
                generarPreciosSimuladosSiVacios(prodLocal.idProducto)
                seleccionarProducto(prodLocal)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        mensajeInfo = "Producto identificado ($formato): ${prodLocal.nombre}",
                        busquedaQuery = "",
                        codigoNoEncontrado = null,
                        formatoCodigoDetectado = formato,
                        productoSugeridoRemoto = null
                    )
                }
                return@launch
            }

            val prodRemoto = openFoodFactsRepository.buscarProductoPorCodigo(codigoLimpio)
            if (prodRemoto != null && prodRemoto.nombre.isNotBlank() && prodRemoto.nombre.lowercase() != "producto sin nombre" && prodRemoto.nombre.lowercase() != "producto desconocido") {
                val productoApi = prodRemoto.copy(codigoBarras = codigoLimpio)
                // Guardar automáticamente en catálogo y seleccionar para mostrar datos reales
                val id = productoRepository.insertProducto(productoApi)
                val productoGuardado = productoApi.copy(idProducto = id)
                generarPreciosSimuladosSiVacios(productoGuardado.idProducto)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        mensajeInfo = "Producto cargado desde Open Food Facts ($formato): ${productoGuardado.nombre}",
                        busquedaQuery = "",
                        codigoNoEncontrado = null,
                        productoSugeridoRemoto = null,
                        formatoCodigoDetectado = formato
                    )
                }
                seleccionarProducto(productoGuardado)
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        mensajeInfo = "Código $codigoLimpio ($formato) no encontrado local ni en Open Food Facts.",
                        codigoNoEncontrado = codigoLimpio,
                        formatoCodigoDetectado = formato,
                        productoSugeridoRemoto = null
                    )
                }
            }
        }
    }

    fun limpiarCodigoNoEncontrado() {
        _uiState.update { it.copy(codigoNoEncontrado = null, productoSugeridoRemoto = null) }
    }

    fun limpiarProductoSugeridoRemoto() {
        _uiState.update { it.copy(productoSugeridoRemoto = null) }
    }

    private fun generarPreciosSimuladosSiVacios(idProducto: Long) {
        viewModelScope.launch {
            val establecimientos = establishmentList()
            if (establecimientos.isNotEmpty()) {
                val preciosSimulados = establecimientos.mapIndexed { index, est ->
                    val base = when (index) {
                        0 -> 1190.0  // Líder
                        1 -> 1290.0  // Santa Isabel
                        2 -> 1390.0  // Unimarc
                        3 -> 1490.0  // Tottus
                        4 -> 1590.0  // Jumbo
                        else -> 1390.0
                    }
                    com.comparapp.data.local.entity.Precio(
                        valor = Math.round((base + (Math.random() * 200.0)) * 10.0) / 10.0,
                        fechaActualizacion = System.currentTimeMillis(),
                        idProducto = idProducto,
                        idEstablecimiento = est.first
                    )
                }
                precioRepository.insertPrecios(preciosSimulados)
            }
        }
    }

    private suspend fun establishmentList(): List<Pair<Long, String>> {
        val result = mutableListOf<Pair<Long, String>>()
        val nombres = listOf("Lider", "Santa Isabel", "Unimarc", "Tottus", "Jumbo")
        for ((idx, nombre) in nombres.withIndex()) {
            val id = (idx + 1).toLong()
            val existe = establecimientoRepository.getEstablecimientoById(id)
            if (existe == null) {
                establecimientoRepository.insertEstablecimiento(
                    com.comparapp.data.local.entity.Establecimiento(
                        idEstablecimiento = id,
                        nombre = nombre,
                        direccion = ""
                    )
                )
            }
            result.add(Pair(id, nombre))
        }
        return result
    }

    fun seleccionarProducto(producto: Producto) {
        viewModelScope.launch {
            generarPreciosSimuladosSiVacios(producto.idProducto)
            _uiState.update {
                it.copy(
                    productoSeleccionado = producto,
                    isLoading = true,
                    busquedaQuery = "",
                    resultadosBusqueda = emptyList(),
                    mensajeInfo = null,
                    productoSugeridoRemoto = null,
                    codigoNoEncontrado = null
                )
            }

            precioRepository.getPreciosDetalladosPorProducto(producto.idProducto)
                .collect { precios ->
                    val minPrecio = precios.minOfOrNull { it.valor }
                    val maxPrecio = precios.maxOfOrNull { it.valor }
                    val ahorro = if (minPrecio != null && maxPrecio != null) maxPrecio - minPrecio else 0.0
                    val mejorEstablecimiento = precios.firstOrNull { it.valor == minPrecio }?.nombreEstablecimiento
                        ?: precios.firstOrNull()?.nombreEstablecimiento

                    _uiState.update {
                        it.copy(
                            precios = precios,
                            precioMinimo = minPrecio,
                            precioMaximo = maxPrecio,
                            ahorroPotencial = if (maxPrecio != null && minPrecio != null) maxPrecio - minPrecio else ahorro,
                            mejorEstablecimiento = mejorEstablecimiento,
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun registrarComparacion(idUsuario: Long = 1) {
        val state = _uiState.value
        val producto = state.productoSeleccionado ?: return
        val min = state.precioMinimo ?: return
        val ahorro = state.ahorroPotencial

        viewModelScope.launch {
            val comparacion = Comparacion(
                fecha = System.currentTimeMillis(),
                precioMinimo = min,
                ahorro = ahorro,
                idUsuario = idUsuario,
                idProducto = producto.idProducto
            )
            comparacionRepository.insertComparacion(comparacion)
            _uiState.update { it.copy(mensajeInfo = "¡Comparación guardada en tu historial!") }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensajeInfo = null) }
    }

    fun eliminarComparacion(idComparacion: Long) {
        viewModelScope.launch {
            comparacionRepository.deleteComparacionById(idComparacion)
        }
    }

    fun eliminarComparacion(comparacion: com.comparapp.data.local.model.ComparacionDetallada) {
        viewModelScope.launch {
            comparacionRepository.deleteComparacionById(comparacion.idComparacion)
        }
    }

    fun eliminarRegistro(idComparacion: Long) {
        viewModelScope.launch {
            comparacionRepository.deleteComparacionById(idComparacion)
        }
    }

    fun borrarTodoHistorial() {
        viewModelScope.launch {
            comparacionRepository.borrarTodo()
            comparacionRepository.vaciarHistorial()
        }
    }

    fun vaciarHistorial() {
        viewModelScope.launch {
            comparacionRepository.vaciarHistorial()
        }
    }
}
