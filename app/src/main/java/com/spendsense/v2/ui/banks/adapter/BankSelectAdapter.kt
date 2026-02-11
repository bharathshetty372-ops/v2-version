package com.spendsense.v2.ui.banks.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.spendsense.v2.data.local.master.BankMaster
import com.spendsense.v2.databinding.ItemBankSelectBinding
import java.util.Locale
import com.spendsense.v2.data.local.db.entity.UserBank


class BankSelectAdapter(
    private val allBanks: List<BankMaster>,
    private val onSelectionChanged: (Int) -> Unit
) : RecyclerView.Adapter<BankSelectAdapter.VH>() {

    private val MAX = 5

    // 🔑 THIS LIST IS WHAT RECYCLERVIEW SHOWS
    private val visibleBanks = allBanks.toMutableList()

    // Selected bank IDs
    private val selected = mutableSetOf<Int>()

    fun getSelectedBanks(): List<BankMaster> =
        allBanks.filter { selected.contains(it.bankId) }

    // 🔍 SEARCH FILTER
    fun filter(query: String) {
        visibleBanks.clear()

        if (query.isBlank()) {
            visibleBanks.addAll(allBanks)
        } else {
            val q = query.lowercase(Locale.getDefault())
            visibleBanks.addAll(
                allBanks.filter {
                    it.bankName.lowercase(Locale.getDefault()).contains(q)
                }
            )
        }

        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemBankSelectBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val bank = visibleBanks[position]

        holder.binding.tvBankName.text = bank.bankName

        // IMPORTANT: reset listener
        holder.binding.cbSelect.setOnCheckedChangeListener(null)
        holder.binding.cbSelect.isChecked = selected.contains(bank.bankId)

        holder.binding.cbSelect.setOnCheckedChangeListener { _, checked ->
            if (checked) {
                if (selected.size >= MAX) {
                    holder.binding.cbSelect.isChecked = false
                    return@setOnCheckedChangeListener
                }
                selected.add(bank.bankId)
            } else {
                selected.remove(bank.bankId)
            }
            onSelectionChanged(selected.size)
        }
    }

    override fun getItemCount(): Int = visibleBanks.size

    class VH(val binding: ItemBankSelectBinding) :
        RecyclerView.ViewHolder(binding.root)
}
