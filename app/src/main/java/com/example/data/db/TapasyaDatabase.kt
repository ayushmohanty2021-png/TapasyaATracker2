package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.DailyReportEntity
import com.example.data.model.TaskEntity

@Database(
    entities = [TaskEntity::class, DailyReportEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TapasyaDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun dailyReportDao(): DailyReportDao

    companion object {
        @Volatile
        private var INSTANCE: TapasyaDatabase? = null

        fun getDatabase(context: Context): TapasyaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TapasyaDatabase::class.java,
                    "tapasya_tracker_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
