package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rental_transactions")
data class RentalTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientName: String,
    val clientPhone: String,
    val clientAddress: String,
    val notes: String,
    val idImageUri: String?, // Store the URI as string
    val rentalDateTime: Long,
    val rentalDays: Int, // عدد أيام الإيجار
    val paidAmount: Double, // المبلغ المدفوع
    val equipmentListJson: String, // Store list of equipments (names + quantity + price) as JSON string for simplicity
    val totalRent: Double,
    val dailyRentPrice: Double,
    val remainingAmount: Double,
    val returned: Boolean = false
)
