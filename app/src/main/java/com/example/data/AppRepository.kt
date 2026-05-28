package com.example.data

import com.example.model.Equipment
import com.example.model.RentalTransaction
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val transactionDao: RentalTransactionDao,
    private val equipmentDao: EquipmentDao
) {
    val allTransactions: Flow<List<RentalTransaction>> = transactionDao.getAllTransactions()
    val allEquipment: Flow<List<Equipment>> = equipmentDao.getAllEquipment()

    fun searchTransactions(query: String) = transactionDao.searchTransactions(query)
    fun getTransactionById(id: Int) = transactionDao.getTransactionById(id)

    suspend fun insertTransaction(transaction: RentalTransaction) = transactionDao.insertTransaction(transaction)
    suspend fun updateTransaction(transaction: RentalTransaction) = transactionDao.updateTransaction(transaction)
    suspend fun deleteTransaction(id: Int) = transactionDao.deleteTransactionById(id)

    suspend fun insertEquipment(equipment: Equipment) = equipmentDao.insertEquipment(equipment)
    
    suspend fun initializeDefaultEquipment() {
        // Only called once when DB is empty initially, checked in ViewModel
        val defaults = listOf(
            Equipment(name = "سلم كبير", dailyPrice = 100.0, stockQuantity = 10),
            Equipment(name = "سلم صغير", dailyPrice = 50.0, stockQuantity = 10),
            Equipment(name = "لوح بلطي", dailyPrice = 50.0, stockQuantity = 20),
            Equipment(name = "برميل", dailyPrice = 50.0, stockQuantity = 5),
            Equipment(name = "هيلتي", dailyPrice = 200.0, stockQuantity = 3),
            Equipment(name = "شنيور", dailyPrice = 100.0, stockQuantity = 5),
            Equipment(name = "صاروخ", dailyPrice = 120.0, stockQuantity = 5)
        )
        equipmentDao.insertAll(defaults)
    }
}
