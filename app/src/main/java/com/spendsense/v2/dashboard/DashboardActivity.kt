package com.spendsense.v2.dashboard

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.spendsense.v2.MainActivity
import com.spendsense.v2.R
import com.spendsense.v2.databinding.ActivityDashboardBinding
import com.spendsense.v2.data.local.db.AppDatabase
import com.spendsense.v2.ui.transactions.TransactionAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.math.abs
import com.google.firebase.firestore.FirebaseFirestore
import com.spendsense.v2.utils.FirestoreTracker

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var adapter: TransactionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        // ✅ Initialize binding FIRST
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        FirestoreTracker.trackAppOpen()

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddCategoryLogActivity::class.java))
        }
        // Bottom Navigation
        binding.bottomNav.setOnItemSelectedListener {
            when (it.itemId) {

                R.id.menu_home -> true

                R.id.menu_analytics -> {
                    startActivity(Intent(this, AnalyticsActivity::class.java))
                    true
                }

                R.id.menu_tools -> {
                    startActivity(Intent(this, ToolsActivity::class.java))
                    true
                }

                R.id.menu_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }

                else -> true
            }
        }


        // ✅ AI BUTTON — ONLY ADDITION
        binding.btnAI.setOnClickListener {
            startActivity(Intent(this, AiChatActivity::class.java))
        }

        // Recycler setup
        adapter = TransactionAdapter(emptyList())
        binding.rvRecent.layoutManager = LinearLayoutManager(this)
        binding.rvRecent.adapter = adapter

        val user = FirebaseAuth.getInstance().currentUser
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid != null) {
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { doc ->
                    val name = doc.getString("fullName") ?: "User"
                    binding.tvUsername.text = "Hi, $name 👋"
                }
        }


        binding.btnOpenV2.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        binding.tvEditBudget.setOnClickListener {
            startActivity(Intent(this, EditBudgetActivity::class.java))
        }

        loadDashboard()
    }

    override fun onResume() {
        super.onResume()
        syncSmsBeforeLoading {
            loadDashboard()
        }
    }

    private fun loadDashboard() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        lifecycleScope.launch(Dispatchers.IO) {

            val db = AppDatabase.getInstance(this@DashboardActivity)
            val primaryBank = db.userBankDao().getPrimaryBank()

            if (primaryBank == null) {
                withContext(Dispatchers.Main) {
                    binding.tvBalance.text = "₹0.00"
                    binding.cardBudget.text = "Budget\n₹0.00"
                    binding.cardIncome.text = "Income\n+₹0.00"
                    binding.cardExpense.text = "Expenses\n-₹0.00"
                    binding.cardSavings.text = "Savings\n₹0.00"
                }
                return@launch
            }

            // Month range
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            val startOfMonth = calendar.timeInMillis

            calendar.add(Calendar.MONTH, 1)
            calendar.add(Calendar.MILLISECOND, -1)

            val endOfMonth = calendar.timeInMillis

            val monthlyIncome = db.transactionDao()
                .getMonthlyIncome(primaryBank.bankId, uid, startOfMonth, endOfMonth) ?: 0.0

            val monthlyExpense = db.transactionDao()
                .getMonthlyExpense(primaryBank.bankId, uid, startOfMonth, endOfMonth) ?: 0.0

            val totalBalance = db.transactionDao()
                .getBalanceByBank(primaryBank.bankId, uid) ?: 0.0

            val transactions =
                db.transactionDao().getTransactionsByBank(primaryBank.bankId, uid)

            val savings = primaryBank.budget - monthlyExpense

            withContext(Dispatchers.Main) {

                binding.tvBankName.text = primaryBank.bankName
                binding.tvBalance.text = "₹%.2f".format(totalBalance)

                binding.cardBudget.text =
                    "Budget\n₹%.2f".format(primaryBank.budget)

                setColoredAmount(binding.cardIncome, "Income", monthlyIncome, false)
                setColoredAmount(binding.cardExpense, "Expenses", monthlyExpense, true)
                setColoredAmount(binding.cardSavings, "Savings", savings, savings < 0)

                adapter.updateData(transactions)
            }
        }
    }

    private fun setColoredAmount(
        textView: TextView,
        label: String,
        amount: Double,
        isExpense: Boolean
    ) {

        val formatted = when {
            label == "Savings" && amount < 0 ->
                "-₹%.2f".format(abs(amount))
            isExpense ->
                "-₹%.2f".format(amount)
            else ->
                "+₹%.2f".format(amount)
        }

        val fullText = "$label\n$formatted"
        val spannable = SpannableString(fullText)

        val amountStart = fullText.indexOf("\n") + 1

        val color = when {
            label == "Savings" && amount < 0 ->
                Color.parseColor("#E57373")
            isExpense ->
                Color.parseColor("#EF5350")
            else ->
                Color.parseColor("#66BB6A")
        }

        spannable.setSpan(
            ForegroundColorSpan(color),
            amountStart,
            fullText.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        textView.text = spannable
    }

    private fun syncSmsBeforeLoading(onDone: () -> Unit) {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        lifecycleScope.launch(Dispatchers.IO) {

            try {
                val reader = com.spendsense.v2.sms.SmsInboxReader(this@DashboardActivity)
                val parsedTransactions = reader.readInbox()

                val db = AppDatabase.getInstance(this@DashboardActivity)

                parsedTransactions.forEach { txn ->
                    db.transactionDao().insert(
                        txn.copy(userId = uid)
                    )
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }

            withContext(Dispatchers.Main) {
                onDone()
            }
        }
    }
}
