package com.spendsense.v2.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.spendsense.v2.data.local.db.dao.TransactionDao
import com.spendsense.v2.data.local.db.dao.UserBankDao
import com.spendsense.v2.data.local.db.dao.CategoryLogDao
import com.spendsense.v2.data.local.db.entity.UserBank
import com.spendsense.v2.data.model.Transaction
import com.spendsense.v2.data.model.CategoryLog

@Database(
    entities = [
        UserBank::class,
        Transaction::class,
        CategoryLog::class   // 🔥 NEW ENTITY
    ],
    version = 5,            // 🔥 VERSION INCREASED
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userBankDao(): UserBankDao
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryLogDao(): CategoryLogDao   // 🔥 NEW DAO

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
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
