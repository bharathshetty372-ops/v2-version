package com.spendsense.v2.ui.banks

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.spendsense.v2.R
import com.spendsense.v2.databinding.BottomsheetSyncBankBinding
import com.spendsense.v2.data.local.master.BankMasterData
import com.spendsense.v2.ui.banks.adapter.BankSelectAdapter

class SyncBankBottomSheet :
    BottomSheetDialogFragment(R.layout.bottomsheet_sync_bank) {

    private var _binding: BottomsheetSyncBankBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: BankSelectAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = BottomsheetSyncBankBinding.bind(view)

        Log.d("SYNC_BANK", "BottomSheet opened")

        adapter = BankSelectAdapter(
            allBanks = BankMasterData.banks
        ) { count ->
            binding.tvCount.text = "$count / 5 selected"
        }

        binding.rvBanks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBanks.adapter = adapter

        // ✅ SEARCH — CORRECT & SAFE
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                adapter.filter(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // ✅ SYNC BUTTON (SAFE)
        binding.btnSync.setOnClickListener {
            val selected = adapter.getSelectedBanks()
            Log.d("SYNC_BANK", "Saving banks = ${selected.map { it.bankName }}")
            dismiss()
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
