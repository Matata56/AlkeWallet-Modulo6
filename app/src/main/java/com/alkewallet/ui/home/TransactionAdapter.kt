package com.alkewallet.ui.home

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alkewallet.databinding.ItemTransactionBinding
import com.alkewallet.model.Transaction
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter(private val currentUserId: Int)
    : RecyclerView.Adapter<TransactionAdapter.VH>() {

    private val items = mutableListOf<Transaction>()
    private val dateFmt = SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault())

    fun submit(list: List<Transaction>) {
        items.clear(); items.addAll(list); notifyDataSetChanged()
    }

    inner class VH(val b: ItemTransactionBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = items[position]
        holder.b.tvDescription.text = t.description
        holder.b.tvDate.text = dateFmt.format(Date(t.date))

        when {
            t.senderId == 0 -> {
                holder.b.tvAmount.text = "+ $ %.2f".format(t.amount)
                holder.b.tvAmount.setTextColor(Color.parseColor("#1565C0"))
                holder.b.tvCounterparty.text = "Depósito a tu cuenta"
            }
            t.senderId == currentUserId -> {
                holder.b.tvAmount.text = "- $ %.2f".format(t.amount)
                holder.b.tvAmount.setTextColor(Color.parseColor("#C62828"))
                holder.b.tvCounterparty.text = "Para: ${t.receiverEmail}"
            }
            else -> {
                holder.b.tvAmount.text = "+ $ %.2f".format(t.amount)
                holder.b.tvAmount.setTextColor(Color.parseColor("#2E7D32"))
                holder.b.tvCounterparty.text = "De: ${t.senderEmail}"
            }
        }
    }

    override fun getItemCount() = items.size
}