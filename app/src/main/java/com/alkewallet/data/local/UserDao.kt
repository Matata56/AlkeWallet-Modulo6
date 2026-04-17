package com.alkewallet.data.local

import androidx.lifecycle.LiveData
import androidx.room.*
import com.alkewallet.model.User

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(user: User): Long

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(email: String, password: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): User?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: Int): LiveData<User?>

    @Query("SELECT * FROM users WHERE id != :excludeId ORDER BY name")
    suspend fun getAllExcept(excludeId: Int): List<User>

    @Query("UPDATE users SET balance = balance - :amount WHERE id = :userId")
    suspend fun debit(userId: Int, amount: Double)

    @Query("UPDATE users SET balance = balance + :amount WHERE id = :userId")
    suspend fun credit(userId: Int, amount: Double)

    @Query("UPDATE users SET avatarUrl = :url WHERE id = :userId")
    suspend fun updateAvatar(userId: Int, url: String)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int
}