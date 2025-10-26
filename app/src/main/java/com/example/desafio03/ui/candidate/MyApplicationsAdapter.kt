package com.example.desafio03.ui.candidate

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.desafio03.R
import com.example.desafio03.model.ApplicationRequest
import java.text.SimpleDateFormat
import java.util.*

class MyApplicationsAdapter(
    private val items: MutableList<ApplicationRequest>
) : RecyclerView.Adapter<MyApplicationsAdapter.VH>() {

    private val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    inner class VH(parent: ViewGroup) : RecyclerView.ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_my_application, parent, false)
    ) {
        val tvOfferId: TextView = itemView.findViewById(R.id.tvOfferId)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(parent)

    override fun onBindViewHolder(h: VH, pos: Int) {
        val a = items[pos]
        h.tvOfferId.text = "Oferta: ${a.offerId}"
        h.tvStatus.text = "Estado: ${a.status}"
        h.tvDate.text = "Fecha: ${sdf.format(Date(a.date))}"
    }

    override fun getItemCount() = items.size

    fun setData(newItems: List<ApplicationRequest>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
