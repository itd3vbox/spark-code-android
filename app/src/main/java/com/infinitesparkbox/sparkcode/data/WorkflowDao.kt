package com.infinitesparkbox.sparkcode.data

import androidx.room.*

@Dao
interface WorkflowDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workflow: WorkflowX): Long

    @Update
    suspend fun update(workflow: WorkflowX)

    @Delete
    suspend fun delete(workflow: WorkflowX)

    @Query("SELECT * FROM workflow")
    suspend fun getAll(): List<WorkflowX>

    @Query("SELECT * FROM workflow WHERE serverId = :serverId")
    suspend fun getByServer(serverId: Long): List<WorkflowX>
}