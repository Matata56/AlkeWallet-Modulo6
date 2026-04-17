package com.alkewallet.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderId: Int,
    val receiverId: Int,
    val senderEmail: String,
    val receiverEmail: String,
    val amount: Double,
    val description: String,
    val date: Long = System.currentTimeMillis()
)