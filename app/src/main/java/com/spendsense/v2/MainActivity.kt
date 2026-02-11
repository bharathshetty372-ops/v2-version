package com.spendsense.v2

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.spendsense.v2.auth.LoginActivity
import com.spendsense.v2.data.local.db.AppDatabase
import com.spendsense.v2.data.repository.TransactionRepository
import com.spendsense.v2.databinding.ActivityMainBinding
import com.spendsense.v2.sms.SmsInboxReader
import com.spendsense.v2.ui.banks.MyBanksBottomSheet
import com.spendsense.v2.ui.banks.SyncBankBottomSheet
import com.spendsense.v2.ui.transactions.TransactionAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repository: TransactionRepository
    private lateinit var adapter: TransactionAdapter

    companion object {
        private const val SMS_PERMISSION_CODE = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = TransactionRepository(applicationContext)

        adapter = TransactionAdapter(emptyList())
        binding.rvTransactions.layoutManager = LinearLayoutManager(this)
        binding.rvTransactions.adapter = adapter

        binding.btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.btnSyncBank.setOnClickListener {
            SyncBankBottomSheet().show(supportFragmentManager, "SyncBank")
        }

        binding.btnMyBanks.setOnClickListener {
            val sheet = MyBanksBottomSheet()
            sheet.onPrimaryChanged = {
                loadPrimaryTransactions()
            }
            sheet.show(supportFragmentManager, "MyBanks")
        }

        if (!hasSmsPermission()) {
            requestSmsPermission()
        }
    }

    override fun onResume() {
        super.onResume()

        // ALWAYS load UI when activity becomes visible
        loadPrimaryTransactions()

        // Sync SMS in background
        if (hasSmsPermission()) {
            syncSmsInbox()
        }
    }

    private fun hasSmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestSmsPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.READ_SMS),
            SMS_PERMISSION_CODE
        )
    }

    private fun syncSmsInbox() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        lifecycleScope.launch(Dispatchers.IO) {

            try {
                val reader = SmsInboxReader(this@MainActivity)
                val parsedTransactions = reader.readInbox()

                parsedTransactions.forEach { txn ->
                    repository.saveTransactionIfNew(txn.copy(userId = uid))
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }

            // After sync → refresh UI
            withContext(Dispatchers.Main) {
                loadPrimaryTransactions()
            }
        }
    }

    private fun loadPrimaryTransactions() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        lifecycleScope.launch(Dispatchers.IO) {

            val userBanks = AppDatabase
                .getInstance(this@MainActivity)
                .userBankDao()
                .getAll()

            val primary = userBanks.find { it.isPrimary }

            if (primary != null) {

                val transactions =
                    repository.getTransactionsByBank(primary.bankId, uid)

                val balance =
                    repository.getBalanceByBank(primary.bankId, uid)

                withContext(Dispatchers.Main) {
                    binding.tvBalance.text = "₹$balance"
                    adapter.updateData(transactions)
                }

            } else {

                withContext(Dispatchers.Main) {
                    binding.tvBalance.text = "₹0.0"
                    adapter.updateData(emptyList())
                }
            }
        }
    }
}
