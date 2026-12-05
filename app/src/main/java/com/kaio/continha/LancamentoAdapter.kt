package com.kaio.continha

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LancamentoAdapter(
    private val onRemover: (Lancamento) -> Unit
) : RecyclerView.Adapter<LancamentoAdapter.ViewHolder>() {

    private var itens = listOf<Lancamento>()

    fun atualizar(novos: List<Lancamento>) {
        itens = novos
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val descricao: TextView = view.findViewById(R.id.descricao)
        val categoria: TextView = view.findViewById(R.id.categoria)
        val valor: TextView = view.findViewById(R.id.valor)
        val remover: ImageButton = view.findViewById(R.id.remover)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lancamento, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = itens[position]
        holder.descricao.text = item.descricao
        holder.categoria.text = item.categoriaNome ?: "Sem categoria"
        holder.valor.text = "R$ %.2f".format(item.valor)
        holder.remover.setOnClickListener { onRemover(item) }
    }

    override fun getItemCount() = itens.size
}
