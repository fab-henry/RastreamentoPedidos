package com.example.rastreamentopedidos

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CadastroPedidoActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var codigoEdicao: String? = null
    private var modoEdicao: Boolean = false

    private lateinit var txtTituloCadastro: TextView
    private lateinit var edtCodigo: EditText
    private lateinit var edtNome: EditText
    private lateinit var edtDescricao: EditText
    private lateinit var edtOrigem: EditText
    private lateinit var edtDestino: EditText
    private lateinit var spnStatus: Spinner
    private lateinit var edtData: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro_pedido)

        dbHelper = DatabaseHelper(this)

        val btnVoltar = findViewById<ImageButton>(R.id.btnVoltarCadastro)
        txtTituloCadastro = findViewById(R.id.txtTituloCadastro)
        edtCodigo = findViewById(R.id.edtCodigoCadastro)
        edtNome = findViewById(R.id.edtNomeCadastro)
        edtDescricao = findViewById(R.id.edtDescricaoCadastro)
        edtOrigem = findViewById(R.id.edtOrigemCadastro)
        edtDestino = findViewById(R.id.edtDestinoCadastro)
        spnStatus = findViewById(R.id.spnStatusCadastro)
        edtData = findViewById(R.id.edtDataCadastro)
        val btnSalvar = findViewById<Button>(R.id.btnSalvarCadastro)

        btnVoltar.setOnClickListener { finish() }

        val statusAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            Pedido.STATUS_LIST
        )
        spnStatus.adapter = statusAdapter

        codigoEdicao = intent.getStringExtra("codigoPedido")
        if (!codigoEdicao.isNullOrEmpty()) {
            modoEdicao = true
            txtTituloCadastro.text = "Editar Pedido"
            edtCodigo.isEnabled = false
            carregarDadosPedido(codigoEdicao!!)
        } else {
            modoEdicao = false
            txtTituloCadastro.text = "Cadastrar Pedido"
            edtCodigo.isEnabled = true
            val dataAtual = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            edtData.setText(dataAtual)
        }

        btnSalvar.setOnClickListener {
            salvarPedido()
        }
    }

    private fun carregarDadosPedido(codigo: String) {
        val pedido = dbHelper.buscarPedidoPorCodigo(codigo)
        if (pedido != null) {
            edtCodigo.setText(pedido.codigoPedido)
            edtNome.setText(pedido.nomeDestinatario)
            edtDescricao.setText(pedido.descricao)
            edtOrigem.setText(pedido.origem)
            edtDestino.setText(pedido.destino)
            edtData.setText(pedido.dataAtualizacao)

            val indexStatus = Pedido.STATUS_LIST.indexOf(pedido.status)
            if (indexStatus >= 0) {
                spnStatus.setSelection(indexStatus)
            }
        }
    }

    private fun salvarPedido() {
        val codigo = edtCodigo.text.toString().trim()
        val nome = edtNome.text.toString().trim()
        val descricao = edtDescricao.text.toString().trim()
        val origem = edtOrigem.text.toString().trim()
        val destino = edtDestino.text.toString().trim()
        val status = spnStatus.selectedItem?.toString() ?: Pedido.STATUS_LIST[0]
        var data = edtData.text.toString().trim()

        if (codigo.isEmpty() || nome.isEmpty() || destino.isEmpty()) {
            Toast.makeText(this, "Preencha os campos obrigatórios (*)", Toast.LENGTH_SHORT).show()
            return
        }

        if (data.isEmpty()) {
            data = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        }

        val pedido = Pedido(
            codigoPedido = codigo,
            nomeDestinatario = nome,
            descricao = descricao,
            origem = origem,
            destino = destino,
            status = status,
            dataAtualizacao = data
        )

        if (modoEdicao) {
            val atualizado = dbHelper.atualizarPedido(pedido)
            if (atualizado) {
                Toast.makeText(this, "Pedido atualizado com sucesso!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Erro ao atualizar o pedido.", Toast.LENGTH_SHORT).show()
            }
        } else {
            val existe = dbHelper.buscarPedidoPorCodigo(codigo)
            if (existe != null) {
                Toast.makeText(this, "Já existe um pedido cadastrado com este código!", Toast.LENGTH_LONG).show()
                return
            }

            val inserido = dbHelper.inserirPedido(pedido)
            if (inserido) {
                Toast.makeText(this, "Pedido cadastrado com sucesso!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Erro ao cadastrar o pedido.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
