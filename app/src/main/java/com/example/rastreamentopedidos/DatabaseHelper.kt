package com.example.rastreamentopedidos

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "rastreamento_pedidos.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_PEDIDOS = "pedidos"
        const val COLUMN_CODIGO = "codigoPedido"
        const val COLUMN_NOME = "nomeDestinatario"
        const val COLUMN_DESCRICAO = "descricao"
        const val COLUMN_ORIGEM = "origem"
        const val COLUMN_DESTINO = "destino"
        const val COLUMN_STATUS = "status"
        const val COLUMN_DATA = "dataAtualizacao"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableSql = """
            CREATE TABLE $TABLE_PEDIDOS (
                $COLUMN_CODIGO TEXT PRIMARY KEY,
                $COLUMN_NOME TEXT NOT NULL,
                $COLUMN_DESCRICAO TEXT,
                $COLUMN_ORIGEM TEXT,
                $COLUMN_DESTINO TEXT,
                $COLUMN_STATUS TEXT NOT NULL,
                $COLUMN_DATA TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTableSql)
        inserirDadosIniciais(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PEDIDOS")
        onCreate(db)
    }

    private fun inserirDadosIniciais(db: SQLiteDatabase) {
        val pedidosIniciais = listOf(
            Pedido(
                codigoPedido = "#0847587",
                nomeDestinatario = "Maria Oliveira",
                descricao = "Notebook Dell Inspiron 15",
                origem = "Curitiba - PR",
                destino = "Ananindeua - PA",
                status = "Pedido entregue",
                dataAtualizacao = "25/05/2026 10:15"
            ),
            Pedido(
                codigoPedido = "BR123456789PT",
                nomeDestinatario = "João Silva",
                descricao = "Smartphone Galaxy S23",
                origem = "São Paulo - SP",
                destino = "Belém - PA",
                status = "Em trânsito",
                dataAtualizacao = "24/05/2026 14:30"
            ),
            Pedido(
                codigoPedido = "123456",
                nomeDestinatario = "Carlos Eduardo",
                descricao = "Fone de Ouvido Bluetooth",
                origem = "Rio de Janeiro - RJ",
                destino = "Castanhal - PA",
                status = "Pedido em preparação",
                dataAtualizacao = "26/05/2026 09:00"
            )
        )

        for (pedido in pedidosIniciais) {
            val values = ContentValues().apply {
                put(COLUMN_CODIGO, pedido.codigoPedido)
                put(COLUMN_NOME, pedido.nomeDestinatario)
                put(COLUMN_DESCRICAO, pedido.descricao)
                put(COLUMN_ORIGEM, pedido.origem)
                put(COLUMN_DESTINO, pedido.destino)
                put(COLUMN_STATUS, pedido.status)
                put(COLUMN_DATA, pedido.dataAtualizacao)
            }
            db.insert(TABLE_PEDIDOS, null, values)
        }
    }

    fun inserirPedido(pedido: Pedido): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CODIGO, pedido.codigoPedido)
            put(COLUMN_NOME, pedido.nomeDestinatario)
            put(COLUMN_DESCRICAO, pedido.descricao)
            put(COLUMN_ORIGEM, pedido.origem)
            put(COLUMN_DESTINO, pedido.destino)
            put(COLUMN_STATUS, pedido.status)
            put(COLUMN_DATA, pedido.dataAtualizacao)
        }
        val result = db.insert(TABLE_PEDIDOS, null, values)
        db.close()
        return result != -1L
    }

    fun listarPedidos(): List<Pedido> {
        val lista = mutableListOf<Pedido>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_PEDIDOS,
            null, null, null, null, null,
            "$COLUMN_DATA DESC"
        )

        cursor.use { c ->
            if (c.moveToFirst()) {
                do {
                    val codigo = c.getString(c.getColumnIndexOrThrow(COLUMN_CODIGO))
                    val nome = c.getString(c.getColumnIndexOrThrow(COLUMN_NOME))
                    val descricao = c.getString(c.getColumnIndexOrThrow(COLUMN_DESCRICAO))
                    val origem = c.getString(c.getColumnIndexOrThrow(COLUMN_ORIGEM))
                    val destino = c.getString(c.getColumnIndexOrThrow(COLUMN_DESTINO))
                    val status = c.getString(c.getColumnIndexOrThrow(COLUMN_STATUS))
                    val data = c.getString(c.getColumnIndexOrThrow(COLUMN_DATA))

                    lista.add(Pedido(codigo, nome, descricao, origem, destino, status, data))
                } while (c.moveToNext())
            }
        }
        db.close()
        return lista
    }

    fun buscarPedidoPorCodigo(codigo: String): Pedido? {
        val db = readableDatabase
        var pedido: Pedido? = null
        val cursor = db.query(
            TABLE_PEDIDOS,
            null,
            "$COLUMN_CODIGO = ?",
            arrayOf(codigo),
            null, null, null
        )

        cursor.use { c ->
            if (c.moveToFirst()) {
                val cod = c.getString(c.getColumnIndexOrThrow(COLUMN_CODIGO))
                val nome = c.getString(c.getColumnIndexOrThrow(COLUMN_NOME))
                val descricao = c.getString(c.getColumnIndexOrThrow(COLUMN_DESCRICAO))
                val origem = c.getString(c.getColumnIndexOrThrow(COLUMN_ORIGEM))
                val destino = c.getString(c.getColumnIndexOrThrow(COLUMN_DESTINO))
                val status = c.getString(c.getColumnIndexOrThrow(COLUMN_STATUS))
                val data = c.getString(c.getColumnIndexOrThrow(COLUMN_DATA))

                pedido = Pedido(cod, nome, descricao, origem, destino, status, data)
            }
        }
        db.close()
        return pedido
    }

    fun atualizarPedido(pedido: Pedido): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOME, pedido.nomeDestinatario)
            put(COLUMN_DESCRICAO, pedido.descricao)
            put(COLUMN_ORIGEM, pedido.origem)
            put(COLUMN_DESTINO, pedido.destino)
            put(COLUMN_STATUS, pedido.status)
            put(COLUMN_DATA, pedido.dataAtualizacao)
        }
        val rows = db.update(
            TABLE_PEDIDOS,
            values,
            "$COLUMN_CODIGO = ?",
            arrayOf(pedido.codigoPedido)
        )
        db.close()
        return rows > 0
    }

    fun excluirPedido(codigo: String): Boolean {
        val db = writableDatabase
        val rows = db.delete(
            TABLE_PEDIDOS,
            "$COLUMN_CODIGO = ?",
            arrayOf(codigo)
        )
        db.close()
        return rows > 0
    }
}
