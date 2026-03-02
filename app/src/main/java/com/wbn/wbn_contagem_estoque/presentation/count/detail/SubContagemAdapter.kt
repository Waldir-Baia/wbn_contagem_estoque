package com.wbn.wbn_contagem_estoque.presentation.count.detail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.wbn.wbn_contagem_estoque.R
import com.wbn.wbn_contagem_estoque.data.local.entity.SubContagemEntity

class SubContagemAdapter(
    private val items: MutableList<SubContagemEntity>,
    private val onItemLongClick: (SubContagemEntity) -> Unit
) : RecyclerView.Adapter<SubContagemAdapter.SubContagemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubContagemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_sub_contagem, parent, false)
        return SubContagemViewHolder(view)
    }

    override fun onBindViewHolder(holder: SubContagemViewHolder, position: Int) {
        holder.bind(items[position], onItemLongClick)
    }

    override fun getItemCount(): Int = items.size

    fun replaceAll(newItems: List<SubContagemEntity>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class SubContagemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val productName: TextView = itemView.findViewById(R.id.tvSubCountProductName)
        private val barcode: TextView = itemView.findViewById(R.id.tvSubCountBarcode)
        private val quantity: TextView = itemView.findViewById(R.id.tvSubCountQuantity)

        fun bind(item: SubContagemEntity, onItemLongClick: (SubContagemEntity) -> Unit) {
            productName.text = item.nomeProduto
            barcode.text = itemView.context.getString(R.string.barcode_read, item.codigoBarrasProduto)
            quantity.text = itemView.context.getString(R.string.counted_quantity, item.quantidadeContada)
            itemView.setOnLongClickListener {
                onItemLongClick(item)
                true
            }
        }
    }
}
