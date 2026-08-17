package com.ricardopires.bibliotecaapp.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.ricardopires.bibliotecaapp.adapter.LivroEmprestarAdapter
import com.ricardopires.bibliotecaapp.database.AppDatabase
import com.ricardopires.bibliotecaapp.databinding.ActivitySelecionarLivroBinding
import com.ricardopires.bibliotecaapp.model.Emprestimo
import com.ricardopires.bibliotecaapp.model.Leitor
import com.ricardopires.bibliotecaapp.model.Livro
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate

class LivroEmprestarActivity : BaseActivity() {

    private lateinit var binding: ActivitySelecionarLivroBinding
    private val dao by lazy { AppDatabase.getInstance(this).bibliotecaDao() }
    private lateinit var adapter: LivroEmprestarAdapter
    private var listaCompleta: List<Livro> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelecionarLivroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearch()
        observarLivros()
    }

    private fun observarLivros() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.observarLivros().collectLatest { lista ->
                    listaCompleta = lista
                    filtrarLista(binding.editPesquisaSelecao.text.toString())
                }
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = LivroEmprestarAdapter { livro ->
            if (livro.quantidadeDisponivel > 0) {
                mostrarDialogoEmprestimo(livro)
            } else {
                Toast.makeText(this, "Sem cópias disponíveis.", Toast.LENGTH_SHORT).show()
            }
        }
        binding.recyclerSelecaoLivros.layoutManager = LinearLayoutManager(this)
        binding.recyclerSelecaoLivros.adapter = adapter
    }

    private fun setupSearch() {
        binding.editPesquisaSelecao.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filtrarLista(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filtrarLista(query: String) {
        val termo = query.lowercase().trim()
        val filtrada = if (termo.isEmpty()) {
            binding.textAvisoPesquisa.visibility = View.VISIBLE
            emptyList()
        } else {
            binding.textAvisoPesquisa.visibility = View.GONE
            listaCompleta.filter { it.titulo.lowercase().contains(termo) || it.autor.lowercase().contains(termo) }
        }
        adapter.submitList(filtrada)
    }

    private fun mostrarDialogoEmprestimo(livro: Livro) {
        val container = FrameLayout(this)
        val editText = EditText(this).apply {
            hint = "Nome do Leitor"
            isSingleLine = true
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_DONE
        }
        val padding = (16 * resources.displayMetrics.density).toInt()
        container.setPadding(padding, padding, padding, 0)
        container.addView(editText)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Registar Empréstimo")
            .setMessage("Introduza o nome de quem irá requisitar o livro \"${livro.titulo}\":")
            .setView(container)
            .setPositiveButton("Emprestar", null)
            .setNegativeButton("Cancelar", null)
            .create()

        fun tentarConfirmar() {
            val nome = editText.text.toString().trim()
            if (nome.isNotEmpty()) {
                executarEmprestimo(livro, nome)
                dialog.dismiss()
            } else {
                Toast.makeText(this, "O nome do leitor é obrigatório", Toast.LENGTH_SHORT).show()
            }
        }

        editText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                tentarConfirmar(); true
            } else false
        }

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { tentarConfirmar() }
        }

        dialog.show()
    }

    private fun executarEmprestimo(livro: Livro, nomeLeitor: String) {
        lifecycleScope.launch {
            try {
                val leitorId = dao.inserirLeitor(Leitor(nome = nomeLeitor, identificador = "REF_${System.currentTimeMillis()}")).toInt()
                dao.inserirEmprestimo(Emprestimo(
                    livroId = livro.id,
                    leitorId = leitorId,
                    dataEmprestimo = LocalDate.now(),
                    dataDevolucaoPrevista = LocalDate.now().plusDays(14)
                ))
                dao.atualizarLivro(livro.copy(quantidadeDisponivel = livro.quantidadeDisponivel - 1))
                Toast.makeText(this@LivroEmprestarActivity, "Empréstimo registado!", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@LivroEmprestarActivity, "Erro: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}