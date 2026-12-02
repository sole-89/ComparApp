package com.comparapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.comparapp.ui.screens.ComparacionScreen
import com.comparapp.ui.screens.HistorialScreen
import com.comparapp.ui.screens.ProductosScreen
import com.comparapp.ui.screens.SplashScreen
import com.comparapp.ui.theme.ComparAppTheme
import com.comparapp.ui.viewmodel.ComparacionViewModel
import com.comparapp.ui.viewmodel.ProductosViewModel
import com.comparapp.ui.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {

    private val comparacionViewModel: ComparacionViewModel by viewModels {
        val app = application as ComparAppApplication
        ViewModelFactory(
            app.productoRepository,
            app.precioRepository,
            app.comparacionRepository,
            app.establecimientoRepository
        )
    }

    private val productosViewModel: ProductosViewModel by viewModels {
        val app = application as ComparAppApplication
        ViewModelFactory(
            app.productoRepository,
            app.precioRepository,
            app.comparacionRepository,
            app.establecimientoRepository
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ComparAppTheme {
                var showSplash by remember { mutableStateOf(true) }
                var selectedTab by remember { mutableIntStateOf(0) }

                if (showSplash) {
                    SplashScreen(onSplashFinished = { showSplash = false })
                } else {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = "ComparApp",
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        },
                        bottomBar = {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = selectedTab == 0,
                                    onClick = { selectedTab = 0 },
                                    icon = { Icon(Icons.Default.CompareArrows, contentDescription = "Comparar") },
                                    label = { Text("Comparar") }
                                )
                                NavigationBarItem(
                                    selected = selectedTab == 1,
                                    onClick = { selectedTab = 1 },
                                    icon = { Icon(Icons.Default.Inventory2, contentDescription = "Productos") },
                                    label = { Text("Productos") }
                                )
                                NavigationBarItem(
                                    selected = selectedTab == 2,
                                    onClick = { selectedTab = 2 },
                                    icon = { Icon(Icons.Default.History, contentDescription = "Historial") },
                                    label = { Text("Historial") }
                                )
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    ) { innerPadding ->
                        when (selectedTab) {
                            0 -> ComparacionScreen(
                                comparacionViewModel = comparacionViewModel,
                                productosViewModel = productosViewModel,
                                modifier = Modifier.padding(innerPadding)
                            )
                            1 -> ProductosScreen(
                                productosViewModel = productosViewModel,
                                onProductoClick = { producto ->
                                    comparacionViewModel.seleccionarProducto(producto)
                                    selectedTab = 0
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                            2 -> HistorialScreen(
                                comparacionViewModel = comparacionViewModel,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
