package com.spendsense.v2.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.spendsense.v2.data.repository.TransactionRepository
import com.spendsense.v2.sms.SmsInboxReader

class SmsSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        // DB
        val repository = TransactionRepository(applicationContext)

        // ✅ NEW CORRECT WAY
        val reader = SmsInboxReader(applicationContext)
        val transactions = reader.readInbox()

        transactions.forEach { txn ->
            repository.saveTransactionIfNew(txn)
        }

        return Result.success()
    }
}
