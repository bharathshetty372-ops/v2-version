package com.spendsense.v2.dashboard

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.spendsense.v2.databinding.ActivityEditBudgetBinding
import com.spendsense.v2.data.local.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditBudgetActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditBudgetBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditBudgetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSaveBudget.setOnClickListener {
            saveBudget()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun saveBudget() {

        val value = binding.etBudget.text.toString().toDoubleOrNull()

        if (value == null) {
            Toast.makeText(this, "Enter valid amount", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {

            val db = AppDatabase.getInstance(this@EditBudgetActivity)
            val primary = db.userBankDao().getPrimaryBank() ?: return@launch

            db.userBankDao().updateBudget(primary.id, value)
            val uid = com.google.firebase.auth.FirebaseAuth
                .getInstance().currentUser?.uid

            uid?.let {
                com.google.firebase.firestore.FirebaseFirestore
                    .getInstance()
                    .collection("users")
                    .document(it)
                    .collection("data")
                    .document("banks")
                    .collection("records")
                    .document(primary.bankId.toString())
                    .update("budget", value)
            }

            withContext(Dispatchers.Main) {
                Toast.makeText(
                    this@EditBudgetActivity,
                    "Budget Updated",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        }
    }
}
