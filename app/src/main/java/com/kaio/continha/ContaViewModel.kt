package com.kaio.continha

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

class ContaViewModel : ViewModel() {

    private var proximoId = 1

    val lancamentos = mutableStateListOf<Lancamento>()

    val saldo: Double
        get() = lancamentos.sumOf { it.valor }

    fun adicionar(descricao: String, valor: Double) {
        if (descricao.isBlank()) return
        lancamentos.add(Lancamento(proximoId++, descricao, valor))
    }

    fun remover(lancamento: Lancamento) {
        lancamentos.remove(lancamento)
    }
}
