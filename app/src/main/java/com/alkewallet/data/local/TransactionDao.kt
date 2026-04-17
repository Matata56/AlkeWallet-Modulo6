package com.alkewallet.data.local

import androidx.lifecycle.LiveData
import androidx.room.*
import com.alkewallet.model.Transaction

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(tx: Transaction): Long

    @Query("SELECT * FROM transactions WHERE senderId = :userId OR receiverId = :userId ORDER BY date DESC")
    fun getByUser(userId: Int): LiveData<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE senderId = :userId OR receiverId = :userId ORDER BY date DESC")
    suspend fun getByUserSync(userId: Int): List<Transaction>

    @Delete
    suspend fun delete(tx: Transaction)
}