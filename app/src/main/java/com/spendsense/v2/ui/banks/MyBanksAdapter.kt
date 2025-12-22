package com.spendsense.v2.ui.banks.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.spendsense.v2.data.local.db.entity.UserBank
import com.spendsense.v2.databinding.ItemMyBankBinding

class MyBanksAdapter(
    private var banks: List<UserBank>
) : RecyclerView.Adapter<MyBanksAdapter.VH>() {

    fun update(newBanks: List<UserBank>) {
        banks = newBanks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemMyBankBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.binding.tvBankName.text = banks[position].bankName
    }

    override fun getItemCount() = banks.size

    class VH(val binding: ItemMyBankBinding) :
        RecyclerView.ViewHolder(binding.root)
}
