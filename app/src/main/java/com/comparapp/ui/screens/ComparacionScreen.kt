package com.comparapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.comparapp.data.local.entity.Producto
import com.comparapp.ui.components.*
import com.comparapp.ui.viewmodel.ComparacionViewModel
import com.comparapp.ui.viewmodel.ProductosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparacionScreen(
    comparacionViewModel: ComparacionViewModel,
    productosViewModel: ProductosViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by comparacionViewModel.uiState.collectAsState()
    val todosLosProductos by comparacionViewModel.todosLosProductos.collectAsState()
    val establecimientos by productosViewModel.establecimientos.collectAsState()

    // Estados de navegación interna del escáner y diálogos
    var showCameraScanner by remember { mutableStateOf(false) }
    var showManualBarcodeDialog by remember { mutableStateOf(false) }
    var barcodeInput by remember { mutableStateOf("") }
    var showAddPriceDialog by remember { mutableStateOf(false) }
    var showNuevoProductoDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.mensajeInfo) {
        uiState.mensajeInfo?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            comparacionViewModel.limpiarMensaje()
        }
    }

    // Si el usuario activa el escáner, se muestra la pantalla de cámara en vivo a pantalla completa
    if (showCameraScanner) {
        BarcodeScannerScreen(
            onBarcodeScanned = { codigo, formato ->
                showCameraScanner = false
                comparacionViewModel.escanearCodigoBarras(codigo, formato)
            },
            onClose = { showCameraScanner = false },
            onManualInputRequest = {
                showCameraScanner = false
                showManualBarcodeDialog = true
            }
        )
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                // Buscador y Botón de Escaneo con Cámara (HU01 / RF01)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.busquedaQuery,
                        onValueChange = { comparacionViewModel.onBusquedaChange(it) },
                        placeholder = { Text("Buscar producto, marca o código...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Buscar")
                        },
                        trailingIcon = {
                            if (uiState.busquedaQuery.isNotEmpty()) {
                                IconButton(onClick = { comparacionViewModel.onBusquedaChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Limpiar")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Botón para abrir la cámara de escaneo (CameraX + ML Kit)
                    IconButton(
                        onClick = { showCameraScanner = true },
                        modifier = Modifier
                            .size(54.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Escanear Código con Cámara (HU01)",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Resultados de búsqueda en vivo si el usuario está escribiendo
            if (uiState.resultadosBusqueda.isNotEmpty()) {
                item {
                    Text(
                        text = "Resultados encontrados:",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
                items(uiState.resultadosBusqueda) { producto ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { comparacionViewModel.seleccionarProducto(producto) },
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(producto.nombre, fontWeight = FontWeight.Bold)
                                Text(
                                    "${producto.marca} • ${producto.formato}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                        }
                    }
                }
            }

            // Carrusel de selección rápida de productos
            if (todosLosProductos.isNotEmpty() && uiState.resultadosBusqueda.isEmpty()) {
                item {
                    Text(
                        text = "Seleccionar Producto:",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(todosLosProductos) { prod ->
                            val isSelected = uiState.productoSeleccionado?.idProducto == prod.idProducto
                            FilterChip(
                                selected = isSelected,
                                onClick = { comparacionViewModel.seleccionarProducto(prod) },
                                label = { Text(prod.nombre) }
                            )
                        }
                    }
                }
            }

            // Sugerencia de producto desde Open Food Facts
            val productoSugerido = uiState.productoSugeridoRemoto
            if (productoSugerido != null && uiState.productoSeleccionado == null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Producto encontrado en Open Food Facts",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            Column {
                                Text(productoSugerido.nombre, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${productoSugerido.marca} • ${productoSugerido.formato}",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    "Código: ${productoSugerido.codigoBarras}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { comparacionViewModel.limpiarProductoSugeridoRemoto() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Descartar")
                                }
                                Button(
                                    onClick = {
                                        productosViewModel.agregarProducto(
                                            nombre = productoSugerido.nombre,
                                            marca = productoSugerido.marca,
                                            formato = productoSugerido.formato,
                                            codigoBarras = productoSugerido.codigoBarras
                                        ) { nuevoProd ->
                                            comparacionViewModel.limpiarProductoSugeridoRemoto()
                                            comparacionViewModel.seleccionarProducto(nuevoProd)
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Guardar en catálogo")
                                }
                            }
                        }
                    }
                }
            }

            // Detalle del Producto Seleccionado
            val producto = uiState.productoSeleccionado
            if (producto != null) {
                item {
                    ProductoCard(producto = producto)
                }

                // Banner de Mejor Precio si hay precios disponibles
                if (uiState.precios.isNotEmpty() && uiState.precioMinimo != null) {
                    item {
                        MejorPrecioBanner(
                            mejorEstablecimiento = uiState.mejorEstablecimiento ?: "Comercio",
                            precioMinimo = uiState.precioMinimo ?: 0.0,
                            ahorro = uiState.ahorroPotencial
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Precios por Establecimiento (${uiState.precios.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            TextButton(onClick = { showAddPriceDialog = true }) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Añadir Precio")
                            }
                        }
                    }

                    items(uiState.precios.sortedBy { it.valor }) { precioDetalle ->
                        val esElMasBajo = uiState.precioMinimo != null && precioDetalle.valor == uiState.precioMinimo
                        PrecioItemCard(
                            precio = precioDetalle,
                            esElMasBajo = esElMasBajo
                        )
                    }

                    // Botón para guardar comparación en la BD de Room
                    item {
                        Button(
                            onClick = { comparacionViewModel.registrarComparacion() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.BookmarkBorder, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guardar Comparación en Historial", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                } else if (!uiState.isLoading) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "No hay precios registrados para este producto todavía.",
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(onClick = { showAddPriceDialog = true }) {
                                    Text("Agregar primer precio")
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Selecciona un producto o pulsa el ícono de escáner para leer un código de barras.",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }

    // Diálogo de aviso cuando se escanea un código no registrado en Room
    if (uiState.codigoNoEncontrado != null) {
        val codigo = uiState.codigoNoEncontrado.orEmpty()
        val formato = uiState.formatoCodigoDetectado ?: "EAN-13"
        AlertDialog(
            onDismissRequest = { comparacionViewModel.limpiarCodigoNoEncontrado() },
            icon = {
                Icon(
                    Icons.Default.QrCode,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = { Text("Código Detectado: $codigo") },
            text = {
                Text(
                    "El formato detectado es $formato. Este código de barras aún no existe en el catálogo de ComparApp.\n\n¿Deseas registrar este nuevo producto ahora para comenzar a registrar sus precios?",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNuevoProductoDialog = true
                    }
                ) {
                    Text("Registrar Producto")
                }
            },
            dismissButton = {
                TextButton(onClick = { comparacionViewModel.limpiarCodigoNoEncontrado() }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo para Registro de Nuevo Producto (con código de barras precompletado)
    if (showNuevoProductoDialog) {
        NuevoProductoDialog(
            codigoInicial = uiState.codigoNoEncontrado.orEmpty(),
            onDismiss = {
                showNuevoProductoDialog = false
                comparacionViewModel.limpiarCodigoNoEncontrado()
            },
            onGuardar = { nombre, marca, formato, codigoBarras ->
                productosViewModel.agregarProducto(nombre, marca, formato, codigoBarras) { nuevoProd ->
                    showNuevoProductoDialog = false
                    comparacionViewModel.limpiarCodigoNoEncontrado()
                    comparacionViewModel.seleccionarProducto(nuevoProd)
                }
            }
        )
    }

    // Diálogo Manual / Simulador de Código de Barras (para pruebas y emulador)
    if (showManualBarcodeDialog) {
        AlertDialog(
            onDismissRequest = { showManualBarcodeDialog = false },
            title = { Text("Ingresar Código de Barras") },
            text = {
                Column {
                    Text(
                        "Ingresa el código EAN-13, EAN-8 o UPC-A manualmente:",
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = barcodeInput,
                        onValueChange = { barcodeInput = it },
                        label = { Text("Código de barras") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Códigos precargados de prueba:\n• 7801234567890 (Aceite Chef - EAN-13)\n• 7802345678901 (Arroz Tucapel - EAN-13)\n• 7803456789012 (Leche Colun - EAN-13)\n• 7804567890123 (Café Nescafé - EAN-13)\n• 7805678901234 (Detergente Omo - EAN-13)",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (barcodeInput.isNotBlank()) {
                            comparacionViewModel.escanearCodigoBarras(barcodeInput, "EAN-13")
                            showManualBarcodeDialog = false
                            barcodeInput = ""
                        }
                    }
                ) {
                    Text("Buscar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualBarcodeDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo para Añadir Precio a la BD de Room
    if (showAddPriceDialog && uiState.productoSeleccionado != null) {
        AgregarPrecioDialog(
            nombreProducto = uiState.productoSeleccionado!!.nombre,
            establecimientos = establecimientos,
            onDismiss = { showAddPriceDialog = false },
            onGuardar = { idEstablecimiento, valor ->
                productosViewModel.agregarPrecio(
                    idProducto = uiState.productoSeleccionado!!.idProducto,
                    idEstablecimiento = idEstablecimiento,
                    valor = valor,
                    onSuccess = {
                        showAddPriceDialog = false
                        comparacionViewModel.seleccionarProducto(uiState.productoSeleccionado!!)
                    }
                )
            }
        )
    }
}
