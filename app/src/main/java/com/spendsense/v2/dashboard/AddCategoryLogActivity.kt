package com.spendsense.v2.dashboard

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.spendsense.v2.data.local.db.AppDatabase
import com.spendsense.v2.data.model.CategoryLog
import com.spendsense.v2.databinding.ActivityAddCategoryLogBinding
import com.spendsense.v2.ui.logs.CategoryLogAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.spendsense.v2.utils.FirestoreTracker

class AddCategoryLogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddCategoryLogBinding
    private lateinit var adapter: CategoryLogAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCategoryLogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = CategoryLogAdapter(emptyList())
        binding.rvLogs.layoutManager = LinearLayoutManager(this)
        binding.rvLogs.adapter = adapter

        loadLogs()

        binding.btnSave.setOnClickListener {

            val title = binding.etTitle.text.toString()
            val planned = binding.etPlanned.text.toString().toDoubleOrNull()
            val paid = binding.etPaid.text.toString().toDoubleOrNull()

            if (title.isEmpty() || planned == null || paid == null) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@setOnClickListener

            lifecycleScope.launch(Dispatchers.IO) {

                AppDatabase.getInstance(this@AddCategoryLogActivity)
                    .categoryLogDao()
                    .insert(
                        CategoryLog(
                            userId = uid,
                            title = title,
                            plannedAmount = planned,
                            paidAmount = paid
                        )

                    )
                FirestoreTracker.trackCategoryLog(title, planned, paid)
                val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()

                firestore.collection("users")
                    .document(uid)
                    .collection("data")
                    .document("categoryLogs")
                    .collection("records")
                    .add(
                        mapOf(
                            "title" to title,
                            "plannedAmount" to planned,
                            "paidAmount" to paid,
                            "timestamp" to System.currentTimeMillis()
                        )
                    )

                withContext(Dispatchers.Main) {
                    binding.etTitle.text.clear()
                    binding.etPlanned.text.clear()
                    binding.etPaid.text.clear()
                    loadLogs()
                }
            }
        }
    }

    private fun loadLogs() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        lifecycleScope.launch(Dispatchers.IO) {

            val logs = AppDatabase.getInstance(this@AddCategoryLogActivity)
                .categoryLogDao()
                .getLogsByUser(uid)

            withContext(Dispatchers.Main) {
                adapter.update(logs)
            }
        }
    }
}
