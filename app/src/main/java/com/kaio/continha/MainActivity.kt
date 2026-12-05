package com.kaio.continha

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private val viewModel: ContaViewModel by viewModels()
    private var categoriasAtuais = listOf<Categoria>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val saldo = findViewById<TextView>(R.id.saldo)
        val lista = findViewById<RecyclerView>(R.id.lista)
        val filtro = findViewById<Spinner>(R.id.filtro)

        val adapter = LancamentoAdapter { viewModel.remover(it) }
        lista.layoutManager = LinearLayoutManager(this)
        lista.adapter = adapter

        findViewById<Button>(R.id.novaDespesa).setOnClickListener { dialogDespesa() }
        findViewById<Button>(R.id.novaCategoria).setOnClickListener { dialogCategoria() }
        findViewById<Button>(R.id.relatorio).setOnClickListener {
            startActivity(Intent(this, RelatorioActivity::class.java))
        }
        findViewById<ImageButton>(R.id.sair).setOnClickListener {
            Sessao.token = null
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        viewModel.lancamentos.observe(this) { adapter.atualizar(it) }
        viewModel.saldo.observe(this) { saldo.text = "Saldo: R$ %.2f".format(it) }
        viewModel.erro.observe(this) { msg ->
            if (msg != null) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
        viewModel.categorias.observe(this) { cats ->
            categoriasAtuais = cats
            val nomes = listOf("Todas") + cats.map { it.nome }
            filtro.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, nomes)
        }

        filtro.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.filtrar(if (position == 0) null else categoriasAtuais[position - 1].id)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        viewModel.carregar()
    }

    override fun onResume() {
        super.onResume()
        viewModel.carregar()
    }

    private fun dialogDespesa() {
        val view = layoutInflater.inflate(R.layout.dialog_despesa, null)
        val descricao = view.findViewById<EditText>(R.id.descricao)
        val valor = view.findViewById<EditText>(R.id.valor)
        val categoria = view.findViewById<Spinner>(R.id.categoria)

        val nomes = listOf("Sem categoria") + categoriasAtuais.map { it.nome }
        categoria.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, nomes)

        AlertDialog.Builder(this)
            .setTitle("Nova despesa")
            .setView(view)
            .setPositiveButton("Adicionar") { _, _ ->
                val v = valor.text.toString().replace(",", ".").toDoubleOrNull()
                if (v == null) {
                    Toast.makeText(this, "Valor inválido", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val pos = categoria.selectedItemPosition
                val categoriaId = if (pos == 0) null else categoriasAtuais[pos - 1].id
                viewModel.adicionar(descricao.text.toString(), v, categoriaId)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun dialogCategoria() {
        val view = layoutInflater.inflate(R.layout.dialog_categoria, null)
        val nome = view.findViewById<EditText>(R.id.nome)

        AlertDialog.Builder(this)
            .setTitle("Nova categoria")
            .setView(view)
            .setPositiveButton("Adicionar") { _, _ ->
                viewModel.adicionarCategoria(nome.text.toString())
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
