package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        UserWorkspaceProfileEntity::class,
        MemoryDocumentEntity::class,
        AuthorizedEmployeeEntity::class,
        SearchHistoryEntryEntity::class,
        TeamRadarEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(EchoTypeConverters::class)
abstract class EchoDatabase : RoomDatabase() {
    abstract fun echoDao(): EchoDao

    companion object {
        @Volatile
        private var INSTANCE: EchoDatabase? = null

        fun getInstance(context: Context): EchoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EchoDatabase::class.java,
                    "project_echo_workspace.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
