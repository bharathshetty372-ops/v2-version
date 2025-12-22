package com.spendsense.v2.ui.transactions

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.spendsense.v2.R
import com.spendsense.v2.data.model.Transaction

class TransactionAdapter(
    private var items: List<Transaction>
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    inner class TransactionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
        val tvType: TextView = view.findViewById(R.id.tvType)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TransactionViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)

        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TransactionViewHolder,
        position: Int
    ) {
        val txn = items[position]

        val isCredit = txn.type.equals("CREDIT", ignoreCase = true)
        val sign = if (isCredit) "+" else "-"

        holder.tvAmount.text = "$sign₹${txn.amount}"
        holder.tvType.text = "${txn.type} • ${txn.category}"
    }

    override fun getItemCount(): Int = items.size

    // 🔥 THIS IS VERY IMPORTANT (YOU DID IT RIGHT)
    fun updateData(newItems: List<Transaction>) {
        items = newItems
        notifyDataSetChanged()
    }
}
