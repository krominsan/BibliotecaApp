package com.ricardopires.bibliotecaapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.ricardopires.bibliotecaapp.adapter.EmprestimoAdapter
import com.ricardopires.bibliotecaapp.database.AppDatabase
import com.ricardopires.bibliotecaapp.databinding.ActivityEmprestimosBinding
import com.ricardopires.bibliotecaapp.model.Emprestimo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate

class EmprestimosActivity : BaseActivity() {

    private lateinit var binding: ActivityEmprestimosBinding
    private val dao by lazy { AppDatabase.getInstance(this).bibliotecaDao() }
    private lateinit var adapter: EmprestimoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmprestimosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.apply {
            title = "Empréstimos Ativos"
            setDisplayHomeAsUpEnabled(true)
        }

        adapter = EmprestimoAdapter { emprestimo ->
            confirmarDevolucao(emprestimo)
        }

        binding.textRealizarNovoEmprestimo.setOnClickListener {
            startActivity(Intent(this, LivroEmprestarActivity::class.java))
        }

        binding.recyclerEmprestimos.layoutManager = LinearLayoutManager(this)
        binding.recyclerEmprestimos.adapter = adapter

        observarEmprestimos()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish() // Fecha esta activity e volta para a MainActivity
        return true
    }

    private fun observarEmprestimos() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.observarEmprestimosAtivos().collectLatest { listaEmprestimos ->
                    if (listaEmprestimos.isEmpty()) {
                        adapter.submitList(emptyList())
                        binding.recyclerEmprestimos.visibility = View.GONE
                        binding.textSemEmprestimos.visibility = View.VISIBLE
                    } else {
                        binding.recyclerEmprestimos.visibility = View.VISIBLE
                        binding.textSemEmprestimos.visibility = View.GONE

                        // Executa as pesquisas em paralelo async-awaitAll
                        val itens = coroutineScope {
                            listaEmprestimos.map { emp ->
                                async(Dispatchers.IO) {
                                    val livro = dao.pesquisarLivroPorId(emp.livroId)
                                    val leitor = dao.pesquisarLeitorPorId(emp.leitorId)
                                    val titulo = livro?.titulo ?: "Livro desconhecido"
                                    val nome = leitor?.nome ?: "Leitor desconhecido"

                                    EmprestimoAdapter.EmprestimoComDetalhes(emp, titulo, nome)
                                }
                            }.awaitAll()
                        }
                        adapter.submitList(itens)
                    }
                }
            }
        }
    }

    private fun confirmarDevolucao(emprestimo: Emprestimo) {
        AlertDialog.Builder(this)
            .setTitle("Devolver Livro")
            .setMessage("Tens a certeza que queres registar a devolução?")
            .setPositiveButton("Sim") { _, _ ->
                realizarDevolucao(emprestimo)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun realizarDevolucao(emprestimo: Emprestimo) {
        lifecycleScope.launch {
            try {
                // 1. Atualizar empréstimo com data de devolução real
                val devolvido = emprestimo.copy(dataDevolucaoReal = LocalDate.now())
                dao.atualizarEmprestimo(devolvido)

                // 2. Repor disponibilidade do livro
                val livro = dao.pesquisarLivroPorId(emprestimo.livroId)
                livro?.let {
                    val atualizado = it.copy(quantidadeDisponivel = it.quantidadeDisponivel + 1)
                    dao.atualizarLivro(atualizado)
                }

                Toast.makeText(this@EmprestimosActivity, "Devolução registada com sucesso!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@EmprestimosActivity, "Erro ao registar devolução: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}