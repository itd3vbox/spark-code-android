package com.infinitesparkbox.sparkcode.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "workflow",
    foreignKeys = [
        ForeignKey(
            entity = ServerX::class,
            parentColumns = ["id"],
            childColumns = ["serverId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WorkflowX(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val serverId: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)