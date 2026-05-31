package com.frutop.financeiro

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.frutop.financeiro.databinding.ActivityHomeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        carregarResumo()

        binding.btnNovoLancamento.setOnClickListener {
            startActivity(Intent(this, NovoLancamentoActivity::class.java))
        }

        binding.btnHistorico.setOnClickListener {
            startActivity(Intent(this, HistoricoActivity::class.java))
        }

        binding.btnSair.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        carregarResumo()
    }

    private fun carregarResumo() {
        val uid = auth.currentUser?.uid ?: return

        database.child("lancamentos").child(uid)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    var totalEntradas = 0.0
                    var totalSaidas = 0.0

                    for (item in snapshot.children) {
                        val lancamento = item.getValue(Lancamento::class.java)
                        lancamento?.let {
                            if (it.tipo == "ENTRADA") {
                                totalEntradas += it.valor
                            } else {
                                totalSaidas += it.valor
                            }
                        }
                    }

                    val saldo = totalEntradas - totalSaidas

                    binding.tvTotalEntradas.text = "R$ %.2f".format(totalEntradas)
                    binding.tvTotalSaidas.text = "R$ %.2f".format(totalSaidas)
                    binding.tvSaldo.text = "R$ %.2f".format(saldo)

                    if (saldo >= 0) {
                        binding.tvSaldo.setTextColor(
                            android.graphics.Color.WHITE
                        )
                    } else {
                        binding.tvSaldo.setTextColor(
                            android.graphics.Color.parseColor("#FF5252")
                        )
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }
}