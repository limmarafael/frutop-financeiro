package com.frutop.financeiro

data class Lancamento(
    val id: String = "",
    val descricao: String = "",
    val valor: Double = 0.0,
    val tipo: String = "",      // "ENTRADA" ou "SAIDA"
    val data: String = "",
    val cliente: String = ""
)