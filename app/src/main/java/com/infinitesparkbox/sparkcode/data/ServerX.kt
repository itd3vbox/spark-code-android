package com.infinitesparkbox.sparkcode.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "server")
data class ServerX(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val host: String,
    val port: Int = 22,
    val username: String,
    val authType: String,
    val passwordOrKeyPath: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)