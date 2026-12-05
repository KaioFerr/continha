package com.kaio.continha

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class RelatorioActivity : AppCompatActivity() {

    private val viewModel: ContaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_relatorio)

        val listaRelatorio = findViewById<RecyclerView>(R.id.listaRelatorio)
        val vazio = findViewById<TextView>(R.id.vazio)
        val adapter = RelatorioAdapter()

        listaRelatorio.layoutManager = LinearLayoutManager(this)
        listaRelatorio.adapter = adapter

        viewModel.relatorio.observe(this) { itens ->
            adapter.atualizar(itens)
            vazio.visibility = if (itens.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.erro.observe(this) { mensagem ->
            if (mensagem != null) {
                Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.carregar()
    }
}
