package com.frutop.financeiro

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.frutop.financeiro.databinding.ActivityNovoLancamentoBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NovoLancamentoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNovoLancamentoBinding
    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNovoLancamentoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Preenche a data atual automaticamente
        val dataAtual = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(Date())
        binding.etData.setText(dataAtual)

        binding.btnSalvar.setOnClickListener {
            salvarLancamento()
        }

        binding.btnVoltar.setOnClickListener {
            finish()
        }
    }

    private fun salvarLancamento() {
        val descricao = binding.etDescricao.text.toString().trim()
        val valorStr  = binding.etValor.text.toString().trim()
        val cliente   = binding.etCliente.text.toString().trim()
        val data      = binding.etData.text.toString().trim()

        // Validações
        if (descricao.isEmpty()) {
            binding.etDescricao.error = "Informe a descrição"
            return
        }
        if (valorStr.isEmpty()) {
            binding.etValor.error = "Informe o valor"
            return
        }
        if (cliente.isEmpty()) {
            binding.etCliente.error = "Informe o cliente"
            return
        }
        if (binding.rgTipo.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Selecione o tipo: Entrada ou Saída!", Toast.LENGTH_SHORT).show()
            return
        }

        val valor = valorStr.toDoubleOrNull()
        if (valor == null || valor <= 0) {
            binding.etValor.error = "Valor inválido"
            return
        }

        val tipo = if (binding.rbEntrada.isChecked) "ENTRADA" else "SAIDA"
        val uid  = auth.currentUser?.uid ?: return
        val id   = database.push().key ?: return

        val lancamento = Lancamento(
            id        = id,
            descricao = descricao,
            valor     = valor,
            tipo      = tipo,
            data      = data,
            cliente   = cliente
        )

        database.child("lancamentos").child(uid).child(id)
            .setValue(lancamento)
            .addOnSuccessListener {
                Toast.makeText(this, "Lançamento salvo!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Erro ao salvar: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }
}