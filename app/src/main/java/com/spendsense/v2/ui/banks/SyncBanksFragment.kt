package com.spendsense.v2.ui.banks

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.spendsense.v2.R
import com.spendsense.v2.databinding.FragmentSyncBanksBinding
import com.spendsense.v2.ui.banks.adapter.SyncBanksAdapter
import kotlinx.coroutines.launch
import androidx.recyclerview.widget.RecyclerView
import com.spendsense.v2.data.local.db.entity.UserBank


class SyncBanksFragment : Fragment(R.layout.fragment_sync_banks) {

    private var _binding: FragmentSyncBanksBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BankViewModel by viewModels()
    private lateinit var adapter: SyncBanksAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentSyncBanksBinding.bind(view)

        lifecycleScope.launch {
            val banks = viewModel.banks.value
            adapter = SyncBanksAdapter(banks)
            binding.recyclerView.adapter = adapter
        }

        binding.syncBtn.setOnClickListener {
            val selected = adapter.getSelected()

            viewModel.syncBanks(selected) {
                Toast.makeText(requireContext(), "Maximum 5 banks allowed", Toast.LENGTH_SHORT).show()
            }
        }




    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
