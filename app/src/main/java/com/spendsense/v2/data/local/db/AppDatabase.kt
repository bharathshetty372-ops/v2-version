package com.spendsense.v2.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.spendsense.v2.data.local.db.dao.UserBankDao
import com.spendsense.v2.data.local.db.entity.UserBank

@Database(
    entities = [UserBank::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userBankDao(): UserBankDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "spendsense_db"
                )
                    // 🚫 DO NOT USE destructive migration
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
