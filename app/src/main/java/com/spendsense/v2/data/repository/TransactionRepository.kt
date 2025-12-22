package com.spendsense.v2.data.repository

import android.content.Context
import com.spendsense.v2.data.local.AppDatabase
import com.spendsense.v2.data.model.Transaction

class TransactionRepository(context: Context) {

    private val transactionDao =
        AppDatabase.getDatabase(context).transactionDao()

    // ✅ SAFE INSERT (DUPLICATE PROOF)
    suspend fun saveTransactionIfNew(transaction: Transaction): Boolean {
        return transactionDao.insert(transaction) != -1L
    }

    suspend fun getAllTransactions(): List<Transaction> {
        return transactionDao.getAllTransactions()
    }

    suspend fun getBalance(): Double {
        return transactionDao.getBalance() ?: 0.0
    }
}
