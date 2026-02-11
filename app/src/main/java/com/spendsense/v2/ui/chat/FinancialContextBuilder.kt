package com.spendsense.v2.ui.chat

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.spendsense.v2.data.local.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

object FinancialContextBuilder {

    suspend fun build(context: Context): String =
        withContext(Dispatchers.IO) {

            val uid = FirebaseAuth.getInstance().currentUser?.uid
                ?: return@withContext "User not logged in."

            val db = AppDatabase.getInstance(context)

            val primaryBank = db.userBankDao().getPrimaryBank()
                ?: return@withContext "No primary bank configured."

            val calendar = Calendar.getInstance()
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            val start = calendar.timeInMillis
            calendar.add(Calendar.MONTH, 1)
            calendar.add(Calendar.MILLISECOND, -1)
            val end = calendar.timeInMillis

            val balance = db.transactionDao()
                .getBalanceByBank(primaryBank.bankId, uid) ?: 0.0

            val income = db.transactionDao()
                .getMonthlyIncome(primaryBank.bankId, uid, start, end) ?: 0.0

            val expense = db.transactionDao()
                .getMonthlyExpense(primaryBank.bankId, uid, start, end) ?: 0.0

            val categories = db.transactionDao()
                .getExpenseByCategory(primaryBank.bankId, uid, start, end)

            val categoryText =
                if (categories.isEmpty()) {
                    "No expenses this month."
                } else {
                    categories.joinToString("\n") {
                        "- ${it.category}: ₹%.2f".format(it.total)
                    }
                }

            """
Financial Summary (Current Month):

Bank: ${primaryBank.bankName}
Budget: ₹%.2f
Balance: ₹%.2f
Income: ₹%.2f
Expenses: ₹%.2f

Expense By Category:
$categoryText
""".trimIndent().format(
                primaryBank.budget,
                balance,
                income,
                expense
            )
        }
}
