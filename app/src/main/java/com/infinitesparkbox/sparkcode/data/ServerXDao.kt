package com.infinitesparkbox.sparkcode.data

import androidx.room.*

@Dao
interface ServerXDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(server: ServerX): Long

    @Update
    suspend fun update(server: ServerX)

    @Delete
    suspend fun delete(server: ServerX)

    @Query("SELECT * FROM server")
    suspend fun getAll(): List<ServerX>

    @Query("SELECT * FROM server WHERE id = :id")
    suspend fun getById(id: Long): ServerX?
}