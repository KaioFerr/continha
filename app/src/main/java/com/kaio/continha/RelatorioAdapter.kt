package com.kaio.continha

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RelatorioAdapter : RecyclerView.Adapter<RelatorioAdapter.ViewHolder>() {

    private var itens = listOf<ItemRelatorio>()

    fun atualizar(novos: List<ItemRelatorio>) {
        itens = novos
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val categoria: TextView = view.findViewById(R.id.categoria)
        val total: TextView = view.findViewById(R.id.total)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_relatorio, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = itens[position]
        holder.categoria.text = item.categoria
        holder.total.text = "R$ %.2f".format(item.total)
    }

    override fun getItemCount() = itens.size
}
