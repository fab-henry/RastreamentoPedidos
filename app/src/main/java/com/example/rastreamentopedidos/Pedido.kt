package com.example.rastreamentopedidos

import java.io.Serializable

data class Pedido(
    val codigoPedido: String,
    val nomeDestinatario: String,
    val descricao: String,
    val origem: String,
    val destino: String,
    val status: String,
    val dataAtualizacao: String
) : Serializable {
    companion object {
        val STATUS_LIST = listOf(
            "Pedido criado",
            "Pedido em preparação",
            "Pedido postado",
            "Em trânsito",
            "Saiu para entrega",
            "Pedido entregue"
        )
    }
}
