package com.spendsense.v2.sms

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.util.Log
import com.spendsense.v2.data.model.Transaction

class SmsInboxReader(private val context: Context) {

    fun readInbox(): List<Transaction> {

        val transactions = mutableListOf<Transaction>()

        val uri = Uri.parse("content://sms/inbox")
        val resolver: ContentResolver = context.contentResolver

        val cursor = resolver.query(
            uri,
            arrayOf("address", "body", "date"),
            null,
            null,
            "date DESC"
        )

        cursor?.use {

            val addressIndex = it.getColumnIndex("address")
            val bodyIndex = it.getColumnIndex("body")
            val dateIndex = it.getColumnIndex("date")

            while (it.moveToNext()) {

                val sender = it.getString(addressIndex) ?: continue
                val message = it.getString(bodyIndex) ?: continue
                val smsTime = it.getLong(dateIndex)   // ✅ REAL SMS TIME

                val txn = SmsParser.parse(
                    sender = sender,
                    message = message,
                    timestamp = smsTime
                )

                if (txn != null) {
                    transactions.add(txn)
                }
            }
        }

        Log.d("SpendSenseSMS", "Parsed transactions: ${transactions.size}")
        return transactions
    }
}
