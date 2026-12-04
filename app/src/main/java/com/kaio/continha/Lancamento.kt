package com.kaio.continha

data class Lancamento(
    val id: Int,
    val descricao: String,
    val valor: Double,
    val categoriaId: Int? = null,
    val categoriaNome: String? = null
)
