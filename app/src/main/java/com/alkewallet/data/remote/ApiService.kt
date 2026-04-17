package com.alkewallet.data.remote

import com.alkewallet.model.Transaction
import com.alkewallet.model.User
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @GET("users")
    suspend fun getUsers(): Response<List<User>>

    @GET("users/{id}")
    suspend fun getUser(@Path("id") id: Int): Response<User>

    @GET("posts")
    suspend fun getTransactions(@Query("userId") userId: Int): Response<List<TransactionDto>>

    @POST("posts")
    suspend fun createTransaction(@Body tx: TransactionDto): Response<TransactionDto>
}

data class TransactionDto(
    val id: Int = 0,
    val userId: Int,
    val title: String,
    val body: String
) {
    fun toTransaction(): Transaction {
        val amount = body.substringBefore("|").toDoubleOrNull() ?: 0.0
        return Transaction(
            senderId = 0,
            receiverId = userId,
            senderEmail = "API",
            receiverEmail = "user_$userId",
            amount = amount,
            description = title
        )
    }

    companion object {
        fun from(tx: Transaction) = TransactionDto(
            id = tx.id,
            userId = tx.senderId,
            title = tx.description,
            body = "${tx.amount}|${tx.description}"
        )
    }
}