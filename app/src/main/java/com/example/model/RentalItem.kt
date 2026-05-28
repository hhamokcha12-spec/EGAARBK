package com.example.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RentalItem(
    val equipmentId: Int,
    val equipmentName: String,
    val quantity: Int,
    val dailyPrice: Double // The price at the time of rent
)
