package com.spendsense.v2.data.repository

import android.content.Context
import com.spendsense.v2.data.local.db.AppDatabase
import com.spendsense.v2.data.model.Transaction

class TransactionRepository(context: Context) {

    private val transactionDao =
        AppDatabase.getInstance(context).transactionDao()

    suspend fun saveTransactionIfNew(transaction: Transaction): Boolean {

        val inserted = transactionDao.insert(transaction) != -1L

        if (inserted) {
            val uid = transaction.userId
            if (uid.isNotEmpty()) {

                com.google.firebase.firestore.FirebaseFirestore
                    .getInstance()
                    .collection("users")
                    .document(uid)
                    .collection("data")
                    .document("transactions")
                    .collection("records")
                    .add(
                        mapOf(
                            "bankId" to transaction.bankId,
                            "amount" to transaction.amount,
                            "type" to transaction.type,
                            "category" to transaction.category,
                            "source" to transaction.source,
                            "timestamp" to transaction.timestamp,
                            "smsHash" to transaction.smsHash
                        )
                    )
            }
        }

        return inserted
    }

    suspend fun getTransactionsByBank(
        bankId: Int,
        userId: String
    ): List<Transaction> {
        return transactionDao.getTransactionsByBank(bankId, userId)
    }

    suspend fun getBalanceByBank(
        bankId: Int,
        userId: String
    ): Double {
        return transactionDao.getBalanceByBank(bankId, userId) ?: 0.0
    }
}
