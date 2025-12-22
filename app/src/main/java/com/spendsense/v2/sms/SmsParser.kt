package com.spendsense.v2.sms

import android.util.Log
import com.spendsense.v2.data.model.Transaction

object SmsParser {

    // 🔐 Your bank account identifiers (DEV / DEMO)
    private val ACCOUNT_SUFFIXES = listOf(
        "XX3566",
        "XXXX03566"
    )

    // ✅ UPDATED PARSE FUNCTION
    fun parse(sender: String, message: String): Transaction? {

        // 🔐 HARD GATE — kills Truecaller replica SMS
        if (!BankSenderRegistry.isOfficialBankSender(sender)) {
            Log.d("SpendSenseSMS", "Ignored non-bank SMS from: $sender")
            return null
        }

        // 1️⃣ Must contain your account number
        if (!containsAccountNumber(message)) return null

        // 2️⃣ Extract amount
        val amountRegex =
            Regex("(INR|Rs|₹)\\.?\\s?([0-9,]+(\\.\\d{1,2})?)")

        val match = amountRegex.find(message) ?: return null

        val amount = match.groupValues[2]
            .replace(",", "")
            .toDoubleOrNull() ?: return null

        // 3️⃣ DETECT TYPE — DEBIT FIRST (CRITICAL FIX)
        val type = when {
            // ✅ DEBIT indicators
            message.contains("debited", true) ||
                    message.contains("debit", true) ||
                    message.contains("dr", true) ->
                "DEBIT"

            // ✅ CREDIT indicators
            message.contains("credited", true) ||
                    Regex("\\bcredit\\b", RegexOption.IGNORE_CASE).containsMatchIn(message) ||
                    message.contains("cr", true) ->
                "CREDIT"

            else -> return null
        }

        return Transaction(
            amount = amount,
            type = type,
            category = detectCategory(message),
            source = "BANK_SMS",
            timestamp = System.currentTimeMillis(),
            smsHash = "$sender|$message".hashCode() // ✅ strong dedup
        )
    }

    private fun containsAccountNumber(msg: String): Boolean {
        return ACCOUNT_SUFFIXES.any {
            msg.contains(it, ignoreCase = true)
        }
    }

    private fun detectCategory(msg: String): String {
        return when {
            msg.contains("UPI", true) -> "UPI"
            msg.contains("ATM", true) -> "Cash"
            msg.contains("AMAZON", true) -> "Shopping"
            msg.contains("SWIGGY", true) -> "Food"
            else -> "Other"
        }
    }
}
