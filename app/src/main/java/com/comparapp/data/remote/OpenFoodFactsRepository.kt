package com.comparapp.data.remote

import com.comparapp.data.local.entity.Producto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class OpenFoodFactsRepository {
    private val api = RetrofitClient.api

    suspend fun buscarProductoPorCodigo(codigo: String): Producto? = withContext(Dispatchers.IO) {
        try {
            val codigoLimpio = codigo.trim()
            val response = api.getProductByBarcode(codigoLimpio)
            val statusOk = when (val s = response.status) {
                is Int -> s == 1
                is String -> s == "1" || s.equals("ok", true)
                else -> response.statusVerbose?.contains("found", true) == true
            }
            if (statusOk && response.product != null) {
                val p = response.product
                val nombre = listOf(
                    p.productName,
                    p.productNameEs,
                    p.productNameEn,
                    p.genericName
                ).firstOrNull { !it.isNullOrBlank() && it.trim().isNotEmpty() }
                    ?.replace("\n", " ")
                    ?.replace("\t", " ")
                    ?.trim()
                    ?.takeIf { it.isNotBlank() }
                    ?: run {
                        // try other common fields if any
                        listOf<String?>().firstOrNull { false }
                    }
                    ?: "Producto sin nombre"
                val marcaRaw = listOf(
                    p.brands,
                    p.brandOwner
                ).firstOrNull { !it.isNullOrBlank() && it.trim().isNotEmpty() }
                val marca = marcaRaw
                    ?.split(",")
                    ?.firstOrNull()
                    ?.replace("\n", " ")
                    ?.replace("\t", " ")
                    ?.trim()
                    ?.takeIf { it.isNotBlank() } ?: "Sin marca"
                val formato = listOf(
                    p.quantity,
                    p.packaging
                ).firstOrNull { !it.isNullOrBlank() && it.trim().isNotEmpty() }
                    ?.trim()
                    ?: "Unidad"
                Producto(
                    nombre = nombre,
                    marca = marca,
                    formato = formato,
                    codigoBarras = codigoLimpio
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}
