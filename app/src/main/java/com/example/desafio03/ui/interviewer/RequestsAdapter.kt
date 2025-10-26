package com.example.desafio03.ui.interviewer

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.desafio03.R
import com.example.desafio03.model.ApplicationRequest
import java.text.SimpleDateFormat
import java.util.*

class RequestsAdapter(
    private val items: MutableList<ApplicationRequest>,
    private val onApprove: (ApplicationRequest) -> Unit,
    private val onReject: (ApplicationRequest) -> Unit
) : RecyclerView.Adapter<RequestsAdapter.VH>() {

    private val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    inner class VH(parent: ViewGroup) : RecyclerView.ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_request, parent, false)
    ) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvSub: TextView = itemView.findViewById(R.id.tvSub)
        val btnApprove: Button = itemView.findViewById(R.id.btnApprove)
        val btnReject: Button = itemView.findViewById(R.id.btnReject)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(parent)

    override fun onBindViewHolder(h: VH, position: Int) {
        val a = items[position]
        val showTitle = a.offerTitle ?: a.offerId
        h.tvTitle.text = "Oferta: $showTitle  •  Estado: ${a.status}"
        h.tvSub.text = "Candidato: ${a.userId}  •  ${sdf.format(Date(a.date))}"

        val isPending = a.status.equals("PENDIENTE", ignoreCase = true)
        h.btnApprove.isEnabled = isPending
        h.btnReject.isEnabled = isPending

        h.btnApprove.setOnClickListener { if (isPending) onApprove(a) }
        h.btnReject.setOnClickListener { if (isPending) onReject(a) }
    }

    override fun getItemCount() = items.size

    fun setData(newItems: List<ApplicationRequest>) {
        items.clear(); items.addAll(newItems); notifyDataSetChanged()
    }
}
