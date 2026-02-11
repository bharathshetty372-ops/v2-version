package com.spendsense.v2.ui.logs

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.spendsense.v2.databinding.ItemCategoryLogBinding
import com.spendsense.v2.data.model.CategoryLog

class CategoryLogAdapter(
    private var list: List<CategoryLog>
) : RecyclerView.Adapter<CategoryLogAdapter.LogViewHolder>() {

    inner class LogViewHolder(val binding: ItemCategoryLogBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ItemCategoryLogBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvTitle.text = item.title
        holder.binding.tvPlanned.text = "Planned: ₹${item.plannedAmount}"
        holder.binding.tvPaid.text = "Paid: ₹${item.paidAmount}"
    }

    override fun getItemCount() = list.size

    fun update(newList: List<CategoryLog>) {
        list = newList
        notifyDataSetChanged()
    }
}
