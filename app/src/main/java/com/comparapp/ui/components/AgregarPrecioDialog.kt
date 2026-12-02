package com.comparapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.comparapp.data.local.entity.Establecimiento

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarPrecioDialog(
    nombreProducto: String,
    establecimientos: List<Establecimiento>,
    onDismiss: () -> Unit,
    onGuardar: (idEstablecimiento: Long, valor: Double) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedEstablecimiento by remember {
        mutableStateOf(establecimientos.firstOrNull())
    }
    var valorText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Registrar o Actualizar Precio",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = nombreProducto,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Selector de Establecimiento
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedEstablecimiento?.nombre ?: "Seleccionar tienda",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Establecimiento") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        establecimientos.forEach { est ->
                            DropdownMenuItem(
                                text = { Text("${est.nombre} (${est.direccion})") },
                                onClick = {
                                    selectedEstablecimiento = est
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Input de Valor
                OutlinedTextField(
                    value = valorText,
                    onValueChange = { valorText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Precio en CLP ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (errorText != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorText ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val idEst = selectedEstablecimiento?.idEstablecimiento
                            val valor = valorText.toDoubleOrNull()
                            if (idEst == null) {
                                errorText = "Selecciona un establecimiento"
                            } else if (valor == null || valor <= 0) {
                                errorText = "Ingresa un precio válido mayor a 0"
                            } else {
                                onGuardar(idEst, valor)
                            }
                        }
                    ) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}
