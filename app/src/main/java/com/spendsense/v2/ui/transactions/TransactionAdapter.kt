package com.spendsense.v2.ui.transactions

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.spendsense.v2.R
import com.spendsense.v2.data.local.db.AppDatabase
import com.spendsense.v2.data.model.Transaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter(
    private var items: List<Transaction> = emptyList()
) : RecyclerView.Adapter<TransactionAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
        val tvDateTime: TextView = view.findViewById(R.id.tvDateTime)
        val menuIcon: ImageView = view.findViewById(R.id.menuIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {

        val txn = items[position]
        val isCredit = txn.type.equals("CREDIT", true)
        val sign = if (isCredit) "+" else "-"

        holder.tvAmount.text = "$sign₹${txn.amount}"
        holder.tvCategory.text = txn.category

        val sdf = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault())
        holder.tvDateTime.text = sdf.format(Date(txn.timestamp))

        if (isCredit) {
            holder.tvAmount.setTextColor(Color.parseColor("#66BB6A"))
        } else {
            holder.tvAmount.setTextColor(Color.parseColor("#EF5350"))
        }



        holder.menuIcon.setOnClickListener {

            val popup = PopupMenu(holder.itemView.context, holder.menuIcon)

            popup.menu.add("Shopping")
            popup.menu.add("Food")
            popup.menu.add("Bills")
            popup.menu.add("Other")

            popup.setOnMenuItemClickListener { item ->

                val newCategory = item.title.toString()

                CoroutineScope(Dispatchers.IO).launch {

                    val db = AppDatabase.getInstance(holder.itemView.context)

                    db.transactionDao().updateCategory(
                        txn.id,
                        newCategory
                    )

                    // 🔥 Firestore mirror
                    val uid = txn.userId

                    if (uid.isNotEmpty()) {

                        val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()

                        firestore.collection("users")
                            .document(uid)
                            .collection("data")
                            .document("transactions")
                            .collection("records")
                            .whereEqualTo("smsHash", txn.smsHash)
                            .get()
                            .addOnSuccessListener { snapshot ->
                                snapshot.documents.forEach {
                                    it.reference.update("category", newCategory)
                                }
                            }
                    }
                }

                holder.tvCategory.text = newCategory
                true
            }


            popup.show()
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Transaction>) {
        items = newItems
        notifyDataSetChanged()
    }
}
