package com.example.rastreamentopedidos

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val edtCodigo = findViewById<EditText>(R.id.edtCodigo)
        val btnAvancar = findViewById<Button>(R.id.btnAvancar)
        val btnHistorico = findViewById<Button>(R.id.btnHistorico)

        btnAvancar.setOnClickListener {
            val codigo = edtCodigo.text.toString().trim()
            if (codigo.isEmpty()) {
                Toast.makeText(
                    this,
                    "Digite um código de pedido ou CPF",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val intent = Intent(this, TermosActivity::class.java)
                intent.putExtra("codigoPedido", codigo)
                startActivity(intent)
            }
        }

        btnHistorico.setOnClickListener {
            val intent = Intent(this, HistoricoActivity::class.java)
            startActivity(intent)
        }
    }
}
