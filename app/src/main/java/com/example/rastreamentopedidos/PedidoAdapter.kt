package com.example.rastreamentopedidos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PedidoAdapter(
    private var listaPedidos: List<Pedido>,
    private val onItemClick: (Pedido) -> Unit,
    private val onEditClick: (Pedido) -> Unit,
    private val onDeleteClick: (Pedido) -> Unit
) : RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder>() {

    class PedidoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtCodigo: TextView = itemView.findViewById(R.id.txtCodigoItem)
        val txtDestinatario: TextView = itemView.findViewById(R.id.txtDestinatarioItem)
        val txtDestino: TextView = itemView.findViewById(R.id.txtDestinoItem)
        val txtStatus: TextView = itemView.findViewById(R.id.txtStatusItem)
        val txtData: TextView = itemView.findViewById(R.id.txtDataItem)
        val btnEditar: ImageButton = itemView.findViewById(R.id.btnEditarItem)
        val btnExcluir: ImageButton = itemView.findViewById(R.id.btnExcluirItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pedido, parent, false)
        return PedidoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PedidoViewHolder, position: Int) {
        val pedido = listaPedidos[position]

        holder.txtCodigo.text = pedido.codigoPedido
        holder.txtDestinatario.text = "Destinatário: ${pedido.nomeDestinatario}"
        holder.txtDestino.text = "Destino: ${pedido.destino}"
        holder.txtStatus.text = pedido.status
        holder.txtData.text = pedido.dataAtualizacao

        if (pedido.status == "Pedido entregue") {
            holder.txtStatus.setTextColor(0xFF2E7D32.toInt())
            holder.txtStatus.setBackgroundColor(0xFFE8F5E9.toInt())
        } else {
            holder.txtStatus.setTextColor(0xFF1565C0.toInt())
            holder.txtStatus.setBackgroundColor(0xFFE3F2FD.toInt())
        }

        holder.itemView.setOnClickListener { onItemClick(pedido) }
        holder.btnEditar.setOnClickListener { onEditClick(pedido) }
        holder.btnExcluir.setOnClickListener { onDeleteClick(pedido) }
    }

    override fun getItemCount(): Int = listaPedidos.size

    fun atualizarLista(novaLista: List<Pedido>) {
        listaPedidos = novaLista
        notifyDataSetChanged()
    }
}
