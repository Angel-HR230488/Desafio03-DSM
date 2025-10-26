package com.example.desafio03.ui.candidate

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.desafio03.R
import com.example.desafio03.model.Offer

class OfferAdapter(
    private val items: MutableList<Offer>,
    private val onApply: (Offer) -> Unit
) : RecyclerView.Adapter<OfferAdapter.VH>() {

    inner class VH(parent: ViewGroup) : RecyclerView.ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_offer, parent, false)
    ) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvCompany: TextView = itemView.findViewById(R.id.tvCompany)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val btnApply: Button = itemView.findViewById(R.id.btnApply)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(parent)

    override fun onBindViewHolder(holder: VH, position: Int) {
        val o = items[position]
        holder.tvTitle.text = o.title
        holder.tvCompany.text = o.company
        holder.tvLocation.text = o.location ?: "—"
        holder.btnApply.setOnClickListener { onApply(o) }
    }

    override fun getItemCount() = items.size

    fun setData(newItems: List<Offer>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
