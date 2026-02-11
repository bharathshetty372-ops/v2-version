package com.spendsense.v2.sms

import com.spendsense.v2.data.model.Transaction
import java.util.regex.Pattern
import java.util.Locale

object SmsParser {

    private val ACCOUNT_SUFFIXES = listOf("XX3566", "XXXX03566")

    fun parse(
        sender: String,
        message: String,
        timestamp: Long
    ): Transaction? {

        val senderLower = sender.lowercase(Locale.getDefault())

        // Block Truecaller / OTP / spam
        if (senderLower.contains("true") || senderLower.contains("tc"))
            return null

        val msg = message.lowercase()

        // ===============================
        // KARNATAKA GRAMIN BANK
        // ===============================
        if (senderLower.contains("kagbnk")) {

            if (!ACCOUNT_SUFFIXES.any { msg.contains(it.lowercase()) })
                return null

            val amount = extractAmount(msg) ?: return null
            val type = detectTypeKarnataka(msg) ?: return null
            val category = detectCategory(msg)

            return Transaction(
                userId = "",
                bankId = 31,
                amount = amount,
                type = type,
                category = category,
                source = sender,
                timestamp = timestamp,
                smsHash = normalize(message).hashCode()
            )
        }

        // ===============================
        // AIRTEL PAYMENTS BANK
        // ===============================
        if (senderLower.contains("airtel") || senderLower.contains("airbnk")) {

            // ❗ REMOVE strict phrase check
            // We trust sender name instead

            val amount = extractAmount(msg) ?: return null
            val type = detectTypeAirtel(msg) ?: return null

            return Transaction(
                userId = "",
                bankId = 32,
                amount = amount,
                type = type,
                category = "Airtel",
                source = sender,
                timestamp = timestamp,
                smsHash = normalize(message).hashCode()
            )
        }

        return null
    }

    private fun normalize(msg: String): String {
        return msg.lowercase().replace("\\s+".toRegex(), "")
    }

    private fun extractAmount(msg: String): Double? {
        val regex = "(rs\\.?|inr|₹)\\s*([0-9,]+(\\.\\d{1,2})?)"
        val matcher = Pattern.compile(regex).matcher(msg)
        return if (matcher.find())
            matcher.group(2).replace(",", "").toDouble()
        else null
    }

    private fun detectTypeKarnataka(msg: String): String? {

        val debitPatterns = listOf(
            "is debited",
            "has been debited",
            "debited for",
            "spent",
            "withdrawn"
        )

        val creditPatterns = listOf(
            "is credited",
            "has been credited",
            "credited with",
            "received"
        )

        if (debitPatterns.any { msg.contains(it) }) return "DEBIT"
        if (creditPatterns.any { msg.contains(it) }) return "CREDIT"

        return null
    }

    private fun detectTypeAirtel(msg: String): String? {

        val creditPatterns = listOf(
            "credited",
            "received",
            "added",
            "cashback"
        )

        val debitPatterns = listOf(
            "debited",
            "paid",
            "sent",
            "spent"
        )

        if (creditPatterns.any { msg.contains(it) }) return "CREDIT"
        if (debitPatterns.any { msg.contains(it) }) return "DEBIT"

        return null
    }



    private fun detectCategory(msg: String): String {
        return when {
            msg.contains("upi") -> "UPI"
            msg.contains("atm") -> "Cash"
            msg.contains("amazon") -> "Shopping"
            msg.contains("swiggy") -> "Food"
            else -> "Other"
        }
    }
}
