package com.spendsense.v2.ui.banks.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.spendsense.v2.data.local.db.entity.UserBank
import com.spendsense.v2.databinding.ItemMyBankBinding
import android.widget.PopupMenu
import android.view.View


class MyBanksAdapter(
    private var banks: List<UserBank>,
    private val onPrimary: (UserBank) -> Unit,
    private val onRemove: (UserBank) -> Unit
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
        val bank = banks[position]
        holder.binding.tvBankName.text = bank.bankName

        holder.binding.tvPrimary.visibility =
            if (bank.isPrimary) View.VISIBLE else View.GONE

        holder.binding.menuBtn.setOnClickListener { view ->
            val popup = PopupMenu(view.context, view)
            popup.menu.add("Set as Primary")
            popup.menu.add("Remove Bank")

            popup.setOnMenuItemClickListener { item ->
                when (item.title.toString()) {
                    "Set as Primary" -> onPrimary(bank)
                    "Remove Bank" -> onRemove(bank)
                }
                true
            }
            popup.show()
        }
    }


    override fun getItemCount() = banks.size

    class VH(val binding: ItemMyBankBinding) :
        RecyclerView.ViewHolder(binding.root)
}
