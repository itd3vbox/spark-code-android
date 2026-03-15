package com.infinitesparkbox.sparkcode.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "remote_file",
    foreignKeys = [
        ForeignKey(
            entity = WorkflowX::class,
            parentColumns = ["id"],
            childColumns = ["workflowId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RemoteFileX(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val workflowId: Long,
    val remotePath: String,
    val localPath: String,
    val originalCreatedAt: Long,
    val remoteUpdatedAt: Long,
    val localUpdatedAt: Long,
    val isModified: Boolean = false,
    val isFolder: Boolean = false,
    val size: Long = 0L,
    val temporary: Boolean = true
)