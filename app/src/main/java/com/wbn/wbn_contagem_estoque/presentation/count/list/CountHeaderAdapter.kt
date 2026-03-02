package com.wbn.wbn_contagem_estoque.presentation.count.list

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.wbn.wbn_contagem_estoque.R

class CountHeaderAdapter(
    private val items: MutableList<CountHeaderUiModel>,
    private val onItemClick: (CountHeaderUiModel) -> Unit
) : RecyclerView.Adapter<CountHeaderAdapter.CountHeaderViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CountHeaderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_count_header, parent, false)
        return CountHeaderViewHolder(view)
    }

    override fun onBindViewHolder(holder: CountHeaderViewHolder, position: Int) {
        holder.bind(items[position], onItemClick)
    }

    override fun getItemCount(): Int = items.size

    fun replaceAll(newItems: List<CountHeaderUiModel>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class CountHeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.tvCountTitle)
        private val date: TextView = itemView.findViewById(R.id.tvCountDate)
        private val status: TextView = itemView.findViewById(R.id.tvCountStatus)

        fun bind(item: CountHeaderUiModel, onItemClick: (CountHeaderUiModel) -> Unit) {
            title.text = itemView.context.getString(R.string.count_header_title, item.id)
            date.text = itemView.context.getString(R.string.count_opened_at, item.createdAt)
            status.text = item.status
            itemView.setOnClickListener { onItemClick(item) }
        }
    }
}
