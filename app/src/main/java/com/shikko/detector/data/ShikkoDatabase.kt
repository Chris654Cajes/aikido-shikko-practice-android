package com.shikko.detector.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ShikkoSession::class, ShikkoEvent::class],
    version = 1,
    exportSchema = false
)
abstract class ShikkoDatabase : RoomDatabase() {

    abstract fun shikkoDao(): ShikkoDao

    companion object {
        @Volatile
        private var INSTANCE: ShikkoDatabase? = null

        fun getInstance(context: Context): ShikkoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ShikkoDatabase::class.java,
                    "shikko_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
