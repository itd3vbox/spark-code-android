package com.infinitesparkbox.sparkcode.data

import androidx.room.*

@Dao
interface FileXDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(file: RemoteFileX): Long

    @Update
    suspend fun update(file: RemoteFileX)

    @Delete
    suspend fun delete(file: RemoteFileX)

    @Query("SELECT * FROM remote_file WHERE workflowId = :workflowId")
    suspend fun getFilesForWorkflow(workflowId: Long): List<RemoteFileX>

    @Query("SELECT * FROM remote_file WHERE temporary = 1")
    suspend fun getTemporaryFiles(): List<RemoteFileX>
}