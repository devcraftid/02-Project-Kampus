package com.smartlife.app.ui.finance

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartlife.app.data.model.Transaction
import com.smartlife.app.databinding.ItemTransactionBinding
import com.smartlife.app.util.getCategoryIcon
import com.smartlife.app.util.toFormattedDate
import com.smartlife.app.util.toRupiah

class TransactionAdapter(
    private val onEdit: (Transaction) -> Unit,
    private val onDelete: (Transaction) -> Unit
) : ListAdapter<Transaction, TransactionAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(t: Transaction) {
            binding.tvCategory.text = "${getCategoryIcon(t.category)} ${t.category}"
            binding.tvDate.text = t.date.toFormattedDate()
            binding.tvNotes.text = t.notes.ifEmpty { t.type }
            val isIncome = t.type == "Pemasukan"
            binding.tvAmount.text = "${if (isIncome) "+" else "-"} ${t.amount.toRupiah()}"
            binding.tvAmount.setTextColor(
                binding.root.context.getColor(
                    if (isIncome) com.smartlife.app.R.color.income_green else com.smartlife.app.R.color.expense_red
                )
            )

            // Hide old inline buttons - use long press instead
            binding.btnEdit.visibility = View.GONE
            binding.btnDelete.visibility = View.GONE

            // Single tap = quick edit
            binding.root.setOnClickListener { onEdit(t) }

            // Long press = popup menu
            binding.root.setOnLongClickListener { anchor ->
                showPopup(anchor, t)
                true
            }
        }

        private fun showPopup(anchor: View, t: Transaction) {
            PopupMenu(anchor.context, anchor).apply {
                menu.add(0, 1, 0, "✏️ Edit")
                menu.add(0, 2, 1, "🗑️ Hapus")
                setOnMenuItemClickListener {
                    when (it.itemId) {
                        1 -> onEdit(t)
                        2 -> onDelete(t)
                    }
                    true
                }
                show()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Transaction>() {
            override fun areItemsTheSame(old: Transaction, new: Transaction) = old.id == new.id
            override fun areContentsTheSame(old: Transaction, new: Transaction) = old == new
        }
    }
}
