package com.frutop.financeiro

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.frutop.financeiro.databinding.ActivityHistoricoBinding
import com.frutop.financeiro.databinding.ItemLancamentoBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class HistoricoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoricoBinding
    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference
    private val listaLancamentos = mutableListOf<Lancamento>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoricoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.rvLancamentos.layoutManager = LinearLayoutManager(this)
        binding.rvLancamentos.adapter = LancamentoAdapter(listaLancamentos)

        carregarLancamentos()
    }

    private fun carregarLancamentos() {
        val uid = auth.currentUser?.uid ?: return

        database.child("lancamentos").child(uid)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    listaLancamentos.clear()
                    for (item in snapshot.children) {
                        val lancamento = item.getValue(Lancamento::class.java)
                        lancamento?.let { listaLancamentos.add(it) }
                    }
                    // Ordena do mais recente para o mais antigo
                    listaLancamentos.reverse()
                    binding.rvLancamentos.adapter?.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    // Adapter da lista
    inner class LancamentoAdapter(
        private val lista: List<Lancamento>
    ) : RecyclerView.Adapter<LancamentoAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemLancamentoBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemLancamentoBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val lancamento = lista[position]
            with(holder.binding) {
                tvDescricao.text = lancamento.descricao
                tvCliente.text   = lancamento.cliente
                tvData.text      = lancamento.data
                tvValor.text     = "R$ %.2f".format(lancamento.valor)
                tvTipo.text      = lancamento.tipo

                if (lancamento.tipo == "ENTRADA") {
                    tvValor.setTextColor(android.graphics.Color.parseColor("#2E7D32"))
                    tvTipo.setTextColor(android.graphics.Color.parseColor("#2E7D32"))
                } else {
                    tvValor.setTextColor(android.graphics.Color.parseColor("#C62828"))
                    tvTipo.setTextColor(android.graphics.Color.parseColor("#C62828"))
                }
            }
        }

        override fun getItemCount() = lista.size
    }
}