package com.alkewallet.data.repository

import androidx.lifecycle.LiveData
import androidx.room.withTransaction
import com.alkewallet.data.local.AppDatabase
import com.alkewallet.data.local.TransactionDao
import com.alkewallet.data.local.UserDao
import com.alkewallet.data.remote.ApiService
import com.alkewallet.data.remote.TransactionDto
import com.alkewallet.model.Transaction
import com.alkewallet.model.User
import com.alkewallet.util.Result
import java.io.IOException

class WalletRepository(
    private val db: AppDatabase,
    private val api: ApiService,
    private val userDao: UserDao,
    private val txDao: TransactionDao
) {
    suspend fun register(user: User): Result<Long> {
        return try {
            val existing = userDao.getByEmail(user.email)
            if (existing != null) Result.Error("El correo ya está registrado")
            else Result.Success(userDao.insert(user))
        } catch (e: Exception) {
            Result.Error("Error al registrar: ${e.message}")
        }
    }

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val user = userDao.login(email, password)
            if (user != null) Result.Success(user)
            else Result.Error("Credenciales inválidas")
        } catch (e: Exception) {
            Result.Error("Error en login: ${e.message}")
        }
    }

    fun observeUser(userId: Int): LiveData<User?> = userDao.observeById(userId)

    suspend fun getRecipients(currentUserId: Int): Result<List<User>> {
        return try {
            Result.Success(userDao.getAllExcept(currentUserId))
        } catch (e: Exception) {
            Result.Error("Error cargando destinatarios: ${e.message}")
        }
    }

    suspend fun updateAvatar(userId: Int, url: String): Result<Unit> {
        return try {
            if (url.isBlank()) Result.Error("La URL no puede estar vacía")
            else if (!url.startsWith("http")) Result.Error("Debe ser una URL válida (http/https)")
            else {
                userDao.updateAvatar(userId, url)
                Result.Success(Unit)
            }
        } catch (e: Exception) {
            Result.Error("Error al actualizar foto: ${e.message}")
        }
    }

    suspend fun seedFromApiIfEmpty() {
        try {
            if (userDao.count() > 0) return
            val response = api.getUsers()
            if (response.isSuccessful) {
                response.body()?.forEach { remoteUser ->
                    userDao.insert(
                        User(
                            name = remoteUser.name,
                            email = remoteUser.email.lowercase(),
                            password = "123456",
                            balance = 0.0,
                            avatarUrl = "https://i.pravatar.cc/150?u=${remoteUser.email}"
                        )
                    )
                }
            }
        } catch (_: Exception) {}
    }

    fun getTransactions(userId: Int): LiveData<List<Transaction>> = txDao.getByUser(userId)

    suspend fun deposit(userId: Int, amount: Double): Result<Transaction> {
        return try {
            if (amount <= 0) {
                Result.Error("El monto debe ser mayor a cero")
            } else {
                val user = userDao.getById(userId)
                if (user == null) {
                    Result.Error("Usuario no encontrado")
                } else {
                    val tx = Transaction(
                        senderId = 0,
                        receiverId = userId,
                        senderEmail = "Depósito",
                        receiverEmail = user.email,
                        amount = amount,
                        description = "Depósito a cuenta"
                    )
                    db.withTransaction {
                        userDao.credit(userId, amount)
                        txDao.insert(tx)
                    }
                    Result.Success(tx)
                }
            }
        } catch (e: Exception) {
            Result.Error("Error al depositar: ${e.message}")
        }
    }

    suspend fun transfer(
        senderId: Int,
        receiverEmail: String,
        amount: Double,
        description: String
    ): Result<Transaction> {
        return try {
            val sender = userDao.getById(senderId)
            val receiver = userDao.getByEmail(receiverEmail.lowercase())

            if (sender == null) {
                Result.Error("Usuario emisor no encontrado")
            } else if (receiver == null) {
                Result.Error("El destinatario no existe")
            } else if (sender.id == receiver.id) {
                Result.Error("No puedes transferirte a ti mismo")
            } else if (amount <= 0) {
                Result.Error("El monto debe ser mayor a cero")
            } else if (sender.balance < amount) {
                Result.Error("Saldo insuficiente (tienes $${sender.balance})")
            } else {
                val tx = Transaction(
                    senderId = sender.id,
                    receiverId = receiver.id,
                    senderEmail = sender.email,
                    receiverEmail = receiver.email,
                    amount = amount,
                    description = description
                )
                db.withTransaction {
                    userDao.debit(sender.id, amount)
                    userDao.credit(receiver.id, amount)
                    txDao.insert(tx)
                }
                runCatching { api.createTransaction(TransactionDto.from(tx)) }
                Result.Success(tx)
            }
        } catch (e: IOException) {
            Result.Error("Sin conexión. Intenta de nuevo.")
        } catch (e: Exception) {
            Result.Error("Error al transferir: ${e.message}")
        }
    }
}