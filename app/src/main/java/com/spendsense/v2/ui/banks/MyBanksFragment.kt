package com.spendsense.v2.ui.banks

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.spendsense.v2.R
import com.spendsense.v2.databinding.FragmentMyBanksBinding
import com.spendsense.v2.ui.banks.adapter.MyBanksAdapter
import kotlinx.coroutines.launch
import androidx.recyclerview.widget.RecyclerView
import com.spendsense.v2.data.local.db.entity.UserBank


class MyBanksFragment : Fragment(R.layout.fragment_my_banks) {

    private var _binding: FragmentMyBanksBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BankViewModel by viewModels()
    private lateinit var adapter: MyBanksAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentMyBanksBinding.bind(view)

        adapter = MyBanksAdapter(
            emptyList(),
            onPrimary = { viewModel.setPrimary(it.id) },
            onRemove = { viewModel.removeBank(it.id) }
        )

        binding.recyclerView.adapter = adapter

        lifecycleScope.launch {
            viewModel.banks.collect { adapter.update(it) }
        }

        viewModel.loadBanks()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
