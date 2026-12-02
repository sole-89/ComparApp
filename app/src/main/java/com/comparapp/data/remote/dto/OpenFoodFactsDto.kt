package com.comparapp.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OpenFoodFactsResponse(
    @Json(name = "status") val status: Any? = null,
    @Json(name = "status_verbose") val statusVerbose: String? = null,
    @Json(name = "product") val product: ProductDto? = null
)

@JsonClass(generateAdapter = true)
data class ProductDto(
    @Json(name = "product_name") val productName: String? = null,
    @Json(name = "product_name_es") val productNameEs: String? = null,
    @Json(name = "product_name_en") val productNameEn: String? = null,
    @Json(name = "generic_name") val genericName: String? = null,
    @Json(name = "brands") val brands: String? = null,
    @Json(name = "brand_owner") val brandOwner: String? = null,
    @Json(name = "quantity") val quantity: String? = null,
    @Json(name = "code") val code: String? = null,
    @Json(name = "image_front_url") val imageFrontUrl: String? = null,
    @Json(name = "categories") val categories: String? = null,
    @Json(name = "packaging") val packaging: String? = null
)
