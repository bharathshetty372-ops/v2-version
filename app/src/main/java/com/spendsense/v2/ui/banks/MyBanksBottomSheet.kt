package com.spendsense.v2.ui.banks

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.spendsense.v2.R
import com.spendsense.v2.databinding.BottomsheetMyBanksBinding
import com.spendsense.v2.ui.banks.adapter.MyBanksAdapter
import kotlinx.coroutines.launch

class MyBanksBottomSheet :
    BottomSheetDialogFragment(R.layout.bottomsheet_my_banks) {
    var onPrimaryChanged: (() -> Unit)? = null

    private var _binding: BottomsheetMyBanksBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BankViewModel by viewModels()
    private lateinit var adapter: MyBanksAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = BottomsheetMyBanksBinding.bind(view)

        adapter = MyBanksAdapter(
            emptyList(),
            onPrimary = { bank ->

                lifecycleScope.launch {
                    viewModel.setPrimarySync(bank.id)   // wait for DB update
                    onPrimaryChanged?.invoke()          // refresh AFTER update
                    dismiss()
                }
            },

            onRemove = { viewModel.removeBank(it.id) }
        )


        binding.rvMyBanks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMyBanks.adapter = adapter

        lifecycleScope.launch {
            viewModel.banks.collect { adapter.update(it) }
        }

        viewModel.loadBanks()
    }

    override fun onDestroyView() {
        super.onDestroyView()   // 👈 THIS WAS MISSING
        _binding = null
    }
}
