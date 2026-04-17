package com.alkewallet.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val password: String = "",
    val balance: Double = 0.0,
    val avatarUrl: String = "https://i.pravatar.cc/150?img=3"
)