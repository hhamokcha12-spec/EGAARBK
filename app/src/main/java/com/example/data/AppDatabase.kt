package com.example.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.model.Equipment
import com.example.model.RentalTransaction

@Database(entities = [RentalTransaction::class, Equipment::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rentalTransactionDao(): RentalTransactionDao
    abstract fun equipmentDao(): EquipmentDao
}
