package com.spendsense.v2.ui.banks

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.spendsense.v2.R
import com.spendsense.v2.data.local.db.AppDatabase
import com.spendsense.v2.databinding.BottomsheetMyBanksBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log

class MyBanksBottomSheet :
    BottomSheetDialogFragment(R.layout.bottomsheet_my_banks) {

    private var _binding: BottomsheetMyBanksBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = BottomsheetMyBanksBinding.bind(view)

        binding.rvMyBanks.layoutManager = LinearLayoutManager(requireContext())

        loadBanks()
    }

    private fun loadBanks() {
        CoroutineScope(Dispatchers.IO).launch {
            val banks = AppDatabase
                .getInstance(requireContext())
                .userBankDao()
                .getAllBanks()

            withContext(Dispatchers.Main) {
                if (banks.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.rvMyBanks.visibility = View.GONE
                } else {
                    binding.tvEmpty.visibility = View.GONE
                    binding.rvMyBanks.visibility = View.VISIBLE

                    // TEMP: LOG ONLY (NO ADAPTER YET)
                    banks.forEach {
                        Log.d("MY_BANKS", "Bank: ${it.bankName}")
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
