package com.frostcore.fantemp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [TempSampleEntity::class], version = 1, exportSchema = false)
abstract class FanTempDatabase : RoomDatabase() {
    abstract fun tempSampleDao(): TempSampleDao

    companion object {
        @Volatile private var INSTANCE: FanTempDatabase? = null

        fun getInstance(context: Context): FanTempDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FanTempDatabase::class.java,
                    "fantemp.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
