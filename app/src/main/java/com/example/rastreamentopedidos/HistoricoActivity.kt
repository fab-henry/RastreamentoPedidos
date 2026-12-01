package com.example.rastreamentopedidos

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class HistoricoActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: PedidoAdapter
    private lateinit var rvHistorico: RecyclerView
    private lateinit var txtVazio: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historico)

        dbHelper = DatabaseHelper(this)

        val btnVoltar = findViewById<ImageButton>(R.id.btnVoltar)
        rvHistorico = findViewById(R.id.rvHistorico)
        txtVazio = findViewById(R.id.txtVazio)
        val fabAdicionar = findViewById<FloatingActionButton>(R.id.fabAdicionar)

        btnVoltar.setOnClickListener {
            finish()
        }

        adapter = PedidoAdapter(
            listaPedidos = emptyList(),
            onItemClick = { pedido ->
                val intent = Intent(this, RastreamentoActivity::class.java)
                intent.putExtra("codigoPedido", pedido.codigoPedido)
                startActivity(intent)
            },
            onEditClick = { pedido ->
                val intent = Intent(this, CadastroPedidoActivity::class.java)
                intent.putExtra("codigoPedido", pedido.codigoPedido)
                startActivity(intent)
            },
            onDeleteClick = { pedido ->
                confirmarExclusao(pedido)
            }
        )

        rvHistorico.adapter = adapter

        fabAdicionar.setOnClickListener {
            val intent = Intent(this, CadastroPedidoActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        carregarHistorico()
    }

    private fun carregarHistorico() {
        val lista = dbHelper.listarPedidos()
        if (lista.isEmpty()) {
            rvHistorico.visibility = View.GONE
            txtVazio.visibility = View.VISIBLE
        } else {
            rvHistorico.visibility = View.VISIBLE
            txtVazio.visibility = View.GONE
            adapter.atualizarLista(lista)
        }
    }

    private fun confirmarExclusao(pedido: Pedido) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar Exclusão")
            .setMessage("Deseja realmente excluir o pedido '${pedido.codigoPedido}'?")
            .setPositiveButton("Sim") { _, _ ->
                val deletado = dbHelper.excluirPedido(pedido.codigoPedido)
                if (deletado) {
                    Toast.makeText(this, "Pedido excluído com sucesso!", Toast.LENGTH_SHORT).show()
                    carregarHistorico()
                } else {
                    Toast.makeText(this, "Erro ao excluir o pedido.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Não", null)
            .show()
    }
}
