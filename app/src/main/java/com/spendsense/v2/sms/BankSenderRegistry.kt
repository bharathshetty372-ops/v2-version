package com.spendsense.v2.sms

object BankSenderRegistry {

    // ✅ OFFICIAL BANK SENDER KEYWORDS
    private val BANK_KEYWORDS = listOf(
        "HDFCBK",
        "SBIINB",
        "ICICIB",
        "AXISBK",

        // 🔥 KARNATAKA GRAMIN BANK (YOUR BANK)
        "KAGBNK",   // ✅ REAL sender from logs
        "KGBANK",   // fallback
        "KARNATAKA", // fallback

        // 🔥 AIRTEL PAYMENTS BANK
        "AIRTEL",
        "AIRBNK",
        "AIRTELBK"
    )

    fun isOfficialBankSender(sender: String): Boolean {
        val normalized = sender.uppercase()

        return BANK_KEYWORDS.any { keyword ->
            normalized.contains(keyword)
        }
    }
}
