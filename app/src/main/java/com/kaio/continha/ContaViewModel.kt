package com.kaio.continha

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ContaViewModel : ViewModel() {

    private var todos = listOf<Lancamento>()
    private var filtroCategoriaId: Int? = null

    private val _lancamentos = MutableLiveData<List<Lancamento>>(emptyList())
    val lancamentos: LiveData<List<Lancamento>> = _lancamentos

    private val _categorias = MutableLiveData<List<Categoria>>(emptyList())
    val categorias: LiveData<List<Categoria>> = _categorias

    private val _saldo = MutableLiveData(0.0)
    val saldo: LiveData<Double> = _saldo

    private val _relatorio = MutableLiveData<List<ItemRelatorio>>(emptyList())
    val relatorio: LiveData<List<ItemRelatorio>> = _relatorio

    private val _erro = MutableLiveData<String?>()
    val erro: LiveData<String?> = _erro

    fun carregar() = viewModelScope.launch {
        val token = Sessao.token
        if (token == null) {
            _erro.value = "Faça login para carregar seus dados"
            return@launch
        }
        _erro.value = null
        try {
            val (lista, cats) = withContext(Dispatchers.IO) {
                Api.listar(token) to Api.listarCategorias(token)
            }
            todos = lista.map { lancamento ->
                val categoria = cats.firstOrNull { it.id == lancamento.categoriaId }
                lancamento.copy(categoriaNome = lancamento.categoriaNome ?: categoria?.nome)
            }
            _categorias.value = cats
            publicar()
        } catch (e: Exception) {
            _erro.value = "Não foi possível carregar os dados. Verifique sua conexão e tente novamente."
        }
    }

    fun filtrar(categoriaId: Int?) {
        filtroCategoriaId = categoriaId
        publicar()
    }

    fun adicionar(descricao: String, valor: Double, categoriaId: Int?) = viewModelScope.launch {
        val token = Sessao.token ?: return@launch
        if (descricao.isBlank()) return@launch
        try {
            withContext(Dispatchers.IO) { Api.inserir(token, descricao, valor, categoriaId) }
            carregar()
        } catch (e: Exception) {
            _erro.value = "Não foi possível adicionar"
        }
    }

    fun adicionarCategoria(nome: String) = viewModelScope.launch {
        val token = Sessao.token ?: return@launch
        if (nome.isBlank()) return@launch
        try {
            withContext(Dispatchers.IO) { Api.inserirCategoria(token, nome) }
            carregar()
        } catch (e: Exception) {
            _erro.value = "Não foi possível adicionar categoria"
        }
    }

    fun remover(lancamento: Lancamento) = viewModelScope.launch {
        val token = Sessao.token ?: return@launch
        try {
            withContext(Dispatchers.IO) { Api.apagar(token, lancamento.id) }
            carregar()
        } catch (e: Exception) {
            _erro.value = "Não foi possível remover"
        }
    }

    private fun publicar() {
        val filtrados = filtroCategoriaId?.let { id -> todos.filter { it.categoriaId == id } } ?: todos
        _lancamentos.value = filtrados
        _saldo.value = todos.sumOf { it.valor }

        _relatorio.value = todos
            .groupBy { it.categoriaNome ?: "Sem categoria" }
            .map { (categoria, itens) ->
                ItemRelatorio(categoria, itens.sumOf { kotlin.math.abs(it.valor) })
            }
            .sortedByDescending { it.total }
    }
}
