package com.plantgar.teatracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [TeaEntryEntity::class], version = 1, exportSchema = false)
abstract class TeaDatabase : RoomDatabase() {
    abstract fun teaEntryDao(): TeaEntryDao

    companion object {
        @Volatile
        private var instance: TeaDatabase? = null

        fun getInstance(context: Context): TeaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TeaDatabase::class.java,
                    "tea_tracker.db",
                ).build().also { instance = it }
            }
    }
}
