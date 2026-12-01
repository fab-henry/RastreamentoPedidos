package com.example.rastreamentopedidos

import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RastreamentoActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var codigoPedido: String? = null
    private var pedidoAtual: Pedido? = null

    private lateinit var txtPedido: TextView
    private lateinit var txtDestinatario: TextView
    private lateinit var txtDescricao: TextView
    private lateinit var txtRota: TextView
    private lateinit var txtDataAtualizacao: TextView

    private lateinit var step1: TextView
    private lateinit var step2: TextView
    private lateinit var step3: TextView
    private lateinit var step4: TextView
    private lateinit var step5: TextView
    private lateinit var step6: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rastreamento)

        dbHelper = DatabaseHelper(this)

        codigoPedido = intent.getStringExtra("codigoPedido")

        val btnVoltar = findViewById<ImageButton>(R.id.btnVoltarRastreamento)
        txtPedido = findViewById(R.id.txtPedido)
        txtDestinatario = findViewById(R.id.txtDestinatario)
        txtDescricao = findViewById(R.id.txtDescricao)
        txtRota = findViewById(R.id.txtRota)
        txtDataAtualizacao = findViewById(R.id.txtDataAtualizacao)

        step1 = findViewById(R.id.step1)
        step2 = findViewById(R.id.step2)
        step3 = findViewById(R.id.step3)
        step4 = findViewById(R.id.step4)
        step5 = findViewById(R.id.step5)
        step6 = findViewById(R.id.step6)

        val btnCompartilhar = findViewById<Button>(R.id.btnCompartilhar)
        val btnMapa = findViewById<Button>(R.id.btnMapa)
        val btnEditar = findViewById<Button>(R.id.btnEditarRastreamento)

        btnVoltar.setOnClickListener { finish() }

        btnCompartilhar.setOnClickListener {
            pedidoAtual?.let { p ->
                compartilharPedido(p)
            }
        }

        btnMapa.setOnClickListener {
            pedidoAtual?.let { p ->
                abrirLocalizacaoNoMapa(p.destino)
            }
        }

        btnEditar.setOnClickListener {
            pedidoAtual?.let { p ->
                val intent = Intent(this, CadastroPedidoActivity::class.java)
                intent.putExtra("codigoPedido", p.codigoPedido)
                startActivity(intent)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        carregarDados()
    }

    private fun carregarDados() {
        if (codigoPedido.isNullOrEmpty()) {
            Toast.makeText(this, "Código de pedido inválido", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val pedido = dbHelper.buscarPedidoPorCodigo(codigoPedido!!)
        if (pedido == null) {
            Toast.makeText(this, "Pedido não encontrado no banco de dados.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        pedidoAtual = pedido

        txtPedido.text = pedido.codigoPedido
        txtDestinatario.text = "Destinatário: ${pedido.nomeDestinatario}"
        txtDescricao.text = "Item: ${if (pedido.descricao.isNotEmpty()) pedido.descricao else "Não informada"}"
        txtRota.text = "Rota: ${pedido.origem} ➔ ${pedido.destino}"
        txtDataAtualizacao.text = "Atualizado em: ${pedido.dataAtualizacao}"

        atualizarLinhaDoTempo(pedido.status)
    }

    private fun atualizarLinhaDoTempo(statusAtual: String) {
        val steps = listOf(
            Pair(step1, "1. Pedido criado"),
            Pair(step2, "2. Pedido em preparação"),
            Pair(step3, "3. Pedido postado"),
            Pair(step4, "4. Em trânsito"),
            Pair(step5, "5. Saiu para entrega"),
            Pair(step6, "6. Pedido entregue")
        )

        val statusIndexMap = mapOf(
            "Pedido criado" to 1,
            "Pedido em preparação" to 2,
            "Pedido postado" to 3,
            "Em trânsito" to 4,
            "Saiu para entrega" to 5,
            "Pedido entregue" to 6
        )

        val currentIndex = statusIndexMap[statusAtual] ?: 1

        for ((idx, pair) in steps.withIndex()) {
            val stepNum = idx + 1
            val textView = pair.first
            val title = pair.second

            when {
                stepNum < currentIndex -> {
                    textView.text = "✓ $title"
                    textView.setTextColor(0xFF2E7D32.toInt())
                    textView.setTypeface(null, Typeface.NORMAL)
                }
                stepNum == currentIndex -> {
                    textView.text = "➔ $title (Atual)"
                    textView.setTextColor(0xFF1565C0.toInt())
                    textView.setTypeface(null, Typeface.BOLD)
                }
                else -> {
                    textView.text = "○ $title"
                    textView.setTextColor(0xFF999999.toInt())
                    textView.setTypeface(null, Typeface.NORMAL)
                }
            }
        }
    }

    private fun compartilharPedido(pedido: Pedido) {
        val texto = """
            📦 Rastreamento de Pedido
            Código: ${pedido.codigoPedido}
            Destinatário: ${pedido.nomeDestinatario}
            Descrição: ${pedido.descricao}
            Status Actual: ${pedido.status}
            Origem: ${pedido.origem}
            Destino: ${pedido.destino}
            Última Atualização: ${pedido.dataAtualizacao}
        """.trimIndent()

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Status do Pedido ${pedido.codigoPedido}")
            putExtra(Intent.EXTRA_TEXT, texto)
        }

        try {
            startActivity(Intent.createChooser(shareIntent, "Compartilhar rastreamento por:"))
        } catch (e: Exception) {
            Toast.makeText(this, "Nenhum aplicativo encontrado para compartilhar.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun abrirLocalizacaoNoMapa(destino: String) {
        if (destino.isEmpty()) {
            Toast.makeText(this, "Local de destino não informado.", Toast.LENGTH_SHORT).show()
            return
        }

        val geoUri = Uri.parse("geo:0,0?q=${Uri.encode(destino)}")
        val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)

        try {
            startActivity(mapIntent)
        } catch (e: Exception) {
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(destino)}")
            val webIntent = Intent(Intent.ACTION_VIEW, webUri)
            try {
                startActivity(webIntent)
            } catch (ex: Exception) {
                Toast.makeText(this, "Nenhum aplicativo de mapas ou navegador instalado.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
