package com.infinitesparkbox.sparkcode.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [ServerX::class, WorkflowX::class, RemoteFileX::class],
    version = 1
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun serverXDao(): ServerXDao
    abstract fun workflowDao(): WorkflowDao
    abstract fun fileXDao(): FileXDao
}