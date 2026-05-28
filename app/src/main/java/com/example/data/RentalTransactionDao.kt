package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.RentalTransaction
import kotlinx.coroutines.flow.Flow

@Dao
interface RentalTransactionDao {
    @Query("SELECT * FROM rental_transactions ORDER BY rentalDateTime DESC")
    fun getAllTransactions(): Flow<List<RentalTransaction>>

    @Query("SELECT * FROM rental_transactions WHERE clientName LIKE '%' || :query || '%' OR clientPhone LIKE '%' || :query || '%' ORDER BY rentalDateTime DESC")
    fun searchTransactions(query: String): Flow<List<RentalTransaction>>
    
    @Query("SELECT * FROM rental_transactions WHERE id = :id")
    fun getTransactionById(id: Int): Flow<RentalTransaction?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: RentalTransaction)

    @Update
    suspend fun updateTransaction(transaction: RentalTransaction)

    @Query("DELETE FROM rental_transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Int)
}
