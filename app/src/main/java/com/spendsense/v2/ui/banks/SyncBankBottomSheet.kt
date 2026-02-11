package com.spendsense.v2.ui.banks

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.spendsense.v2.R
import com.spendsense.v2.data.local.db.AppDatabase
import com.spendsense.v2.data.local.db.entity.UserBank
import com.spendsense.v2.databinding.BottomsheetSyncBankBinding
import com.spendsense.v2.data.local.master.BankMasterData
import com.spendsense.v2.data.repository.UserBankRepository
import com.spendsense.v2.ui.banks.adapter.BankSelectAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SyncBankBottomSheet :
    BottomSheetDialogFragment(R.layout.bottomsheet_sync_bank) {

    private var _binding: BottomsheetSyncBankBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: BankSelectAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = BottomsheetSyncBankBinding.bind(view)

        adapter = BankSelectAdapter(
            allBanks = BankMasterData.banks
        ) { count ->
            binding.tvCount.text = "$count / 5 selected"
        }

        binding.rvBanks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBanks.adapter = adapter

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnSync.setOnClickListener {

            val selected = adapter.getSelectedBanks()

            CoroutineScope(Dispatchers.IO).launch {

                val repo = UserBankRepository(requireContext())

                selected.forEach { bank ->
                    repo.insert(
                        UserBank(
                            bankId = bank.bankId,
                            bankName = bank.bankName
                        )
                    )
                }

                // 🔥 Move dismiss to Main thread AFTER insert completes
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    dismiss()
                }
            }
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
