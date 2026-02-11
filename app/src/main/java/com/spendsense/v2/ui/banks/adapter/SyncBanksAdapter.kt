package com.spendsense.v2.ui.banks.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.spendsense.v2.data.local.db.entity.UserBank
import com.spendsense.v2.databinding.ItemSyncBankBinding


class SyncBanksAdapter(
    private val banks: List<UserBank>
) : RecyclerView.Adapter<SyncBanksAdapter.VH>() {

    private val selected = mutableSetOf<Int>()

    fun getSelected(): List<UserBank> = banks.filter { selected.contains(it.id) }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemSyncBankBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val bank = banks[position]
        holder.binding.checkBox.isChecked = selected.contains(bank.id)

        holder.binding.root.setOnClickListener {
            if (selected.contains(bank.id)) selected.remove(bank.id)
            else if (selected.size < 5) selected.add(bank.id)
            notifyItemChanged(position)
        }
    }

    override fun getItemCount() = banks.size

    class VH(val binding: ItemSyncBankBinding) : RecyclerView.ViewHolder(binding.root)
    fun disableExtraSelection(limit: Int) {
        if (getSelected().size >= limit) notifyDataSetChanged()
    }

}
