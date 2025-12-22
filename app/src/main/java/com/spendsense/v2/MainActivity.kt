package com.spendsense.v2

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.WorkManager
import com.spendsense.v2.data.repository.TransactionRepository
import com.spendsense.v2.databinding.ActivityMainBinding
import com.spendsense.v2.sms.SmsInboxReader
import com.spendsense.v2.ui.banks.MyBanksBottomSheet
import com.spendsense.v2.ui.banks.SyncBankBottomSheet
import com.spendsense.v2.ui.transactions.TransactionAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repository: TransactionRepository
    private lateinit var adapter: TransactionAdapter

    companion object {
        private const val SMS_PERMISSION_CODE = 101
        private const val TAG = "MAIN_ACTIVITY"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔒 STOP any leftover workers (important for stability)
        WorkManager.getInstance(applicationContext).cancelAllWork()

        // ✅ ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d(TAG, "MainActivity created")

        // ✅ Repository (Room is LOCAL, this is safe)
        repository = TransactionRepository(applicationContext)

        // ✅ RecyclerView
        adapter = TransactionAdapter(emptyList())
        binding.rvTransactions.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }

        // ✅ Sync Bank button (SAFE)
        binding.btnSyncBank.setOnClickListener {
            if (!supportFragmentManager.isStateSaved) {
                SyncBankBottomSheet().show(
                    supportFragmentManager,
                    "SyncBank"
                )
            } else {
                Log.e("BTN_TEST", "State saved - SyncBank not shown")
            }
        }

        binding.btnMyBanks.setOnClickListener {
            Log.d("BTN_TEST", "MY BANKS CLICKED")

            try {
                val sheet = MyBanksBottomSheet()
                sheet.show(supportFragmentManager, "MyBanks")
            } catch (e: Exception) {
                Log.e("BTN_TEST", "MyBanksBottomSheet CRASHED", e)
            }
        }




        // ✅ Permission check
        if (hasSmsPermission()) {
            syncSmsInbox()
        } else {
            requestSmsPermission()
        }
    }

    override fun onResume() {
        super.onResume()

        // ⚠️ Prevent repeated heavy work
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

    // ✅ SAFE SMS SYNC (NO UI CRASH POSSIBLE)
    private fun syncSmsInbox() {
        lifecycleScope.launch(Dispatchers.IO) {

            try {
                val reader = SmsInboxReader(this@MainActivity)
                val parsed = reader.readInbox()

                Log.d("SpendSenseSMS", "Parsed SMS count = ${parsed.size}")

                parsed.forEach {
                    repository.saveTransactionIfNew(it)
                }

                val balance = repository.getBalance()
                val transactions = repository.getAllTransactions()

                withContext(Dispatchers.Main) {
                    binding.tvBalance.text = "₹$balance"
                    adapter.updateData(transactions)
                }

            } catch (e: Exception) {
                Log.e("SpendSenseSMS", "SMS sync failed", e)
            }
        }
    }
}
