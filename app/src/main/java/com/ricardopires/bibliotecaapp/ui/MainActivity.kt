package com.ricardopires.bibliotecaapp.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.ricardopires.bibliotecaapp.adapter.LivroAdapter
import com.ricardopires.bibliotecaapp.database.AppDatabase
import com.ricardopires.bibliotecaapp.databinding.ActivityMainBinding
import com.ricardopires.bibliotecaapp.exceptions.RegistoComEmprestimoAtivoException
import com.ricardopires.bibliotecaapp.model.Livro
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding
    private val dao by lazy { AppDatabase.getInstance(this).bibliotecaDao() }
    private lateinit var adapter: LivroAdapter
    private var listaCompleta: List<Livro> = emptyList()
    private var ordemAtual: Int = 0 // 0 = título, 1 = autor, 2 = disponibilidade

    private var estadoAtualFiltrado: String = "Todos" // Controla o filtro de estado selecionado

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configurar RecyclerView
        adapter = LivroAdapter(
            aoClicarEditar = { livro -> abrirEdicao(livro.id) },          // Botão Overflow
            aoClicarApagar = { livro -> confirmarApagar(livro) },        // Botão Apagar
            aoClicarEmprestar = { livro -> mostrarDialogoEmprestimo(livro) }, // Botão Emprestar abre direto o pop-up
            aoClicarDetalhes = { livro -> mostrarDetalhesLivro(livro) }
        )
        binding.recyclerLivros.layoutManager = LinearLayoutManager(this)
        binding.recyclerLivros.adapter = adapter

        // Configurar FAB
        binding.fabAdicionarLivro.setOnClickListener {
            startActivity(Intent(this, AddEditLivroActivity::class.java))
        }

        // Botões inferiores
        binding.btnEmprestimos.setOnClickListener {
            startActivity(Intent(this, EmprestimosActivity::class.java))
        }
        binding.btnDefinicoes.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // Pesquisa em tempo real
        binding.editPesquisa.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filtrar(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Spinners de ordenação e filtragem
        configurarSpinner()
        configurarSpinnerFiltroEstado()

        // Observar livros
        observarLivros()
    }

    private fun configurarSpinner() {
        binding.spinnerOrdenar.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                ordemAtual = position
                filtrar(binding.editPesquisa.text.toString())
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun configurarSpinnerFiltroEstado() {
        binding.spinnerFiltrarEstado.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val estados = arrayOf("Todos", "Disponível", "Parcialmente Emprestado", "Totalmente Emprestado")
                estadoAtualFiltrado = estados[position]
                filtrar(binding.editPesquisa.text.toString())
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun observarLivros() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.observarLivros().collectLatest { lista ->
                    listaCompleta = lista
                    filtrar(binding.editPesquisa.text.toString())
                }
            }
        }
    }

    private fun filtrar(termo: String) {
        val termoMin = termo.trim().lowercase()

        // 1: Filtrar por Texto (Título ou Autor)
        val filtradaPorTexto = if (termoMin.isEmpty()) {
            listaCompleta
        } else {
            listaCompleta.filter {
                it.titulo.lowercase().contains(termoMin) || it.autor.lowercase().contains(termoMin)
            }
        }

        // 2: Filtrar por Estado
        val filtradaTotal = if (estadoAtualFiltrado == "Todos") {
            filtradaPorTexto
        } else {
            filtradaPorTexto.filter { it.getEstado() == estadoAtualFiltrado }
        }

        // 3: Ordenar conforme a opção do primeiro spinner
        val ordenada = when (ordemAtual) {
            0 -> filtradaTotal.sortedBy { it.titulo }
            1 -> filtradaTotal.sortedBy { it.autor }
            2 -> filtradaTotal.sortedByDescending { it.quantidadeDisponivel }
            else -> filtradaTotal
        }

        adapter.submitList(ordenada)
    }
    private fun mostrarDetalhesLivro(livro: Livro) {
        val mensagem = """
        Autor: ${livro.autor}
        ISBN: ${livro.isbn}
        Disponibilidade: ${livro.quantidadeDisponivel}/${livro.quantidadeTotal} (${livro.getEstado()})
    """.trimIndent()

        AlertDialog.Builder(this)  // mostra os detalhes de 1 livro ao clicar, através de um AlertDialog
            .setTitle(livro.titulo)
            .setMessage(mensagem)
            .setPositiveButton("Fechar", null)
            .show()
    }
    private fun abrirEdicao(livroId: Int) {
        val intent = Intent(this, AddEditLivroActivity::class.java)
        intent.putExtra("LIVRO_ID", livroId)
        startActivity(intent)
    }

    private fun confirmarApagar(livro: Livro) {
        AlertDialog.Builder(this)
            .setTitle("Apagar Livro")
            .setMessage("Tens a certeza que queres apagar \"${livro.titulo}\"?")
            .setPositiveButton("Apagar") { _, _ -> apagarLivro(livro) }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarDialogoEmprestimo(livro: Livro) {
        // Verificação de segurança: há stock?
        if (livro.quantidadeDisponivel <= 0) {
            Toast.makeText(this, "Não há cópias disponíveis deste livro!", Toast.LENGTH_SHORT)
                .show()
            return
        }

        // Criar um campo de texto dinâmico para o Pop-up
        val container = android.widget.FrameLayout(this)
        val editText = android.widget.EditText(this).apply {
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
            val nomeLeitor = editText.text.toString().trim()
            if (nomeLeitor.isNotEmpty()) {
                executarEmprestimo(livro, nomeLeitor)
                dialog.dismiss()
            } else {
                Toast.makeText(this, "O nome do leitor é obrigatório", Toast.LENGTH_SHORT).show()
            }
        }

        editText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                tentarConfirmar()
                true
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
                // 1. Cria e insere o leitor na tabela para gerar o ID automático
                val novoLeitor = com.ricardopires.bibliotecaapp.model.Leitor(
                    nome = nomeLeitor,
                    identificador = "REF_${System.currentTimeMillis()}"
                )
                val leitorIdLong = dao.inserirLeitor(novoLeitor)
                val leitorId = leitorIdLong.toInt()

                // 2. Cria o empréstimo associando o livro e o leitor (devolução em 14 dias)
                val hoje = java.time.LocalDate.now()
                val dataPrevista = hoje.plusDays(14)
                val novoEmprestimo = com.ricardopires.bibliotecaapp.model.Emprestimo(
                    livroId = livro.id,
                    leitorId = leitorId,
                    dataEmprestimo = hoje,
                    dataDevolucaoPrevista = dataPrevista
                )
                dao.inserirEmprestimo(novoEmprestimo)

                // 3. Atualiza o stock disponível do livro no catálogo
                val livroAtualizado = livro.copy(
                    quantidadeDisponivel = livro.quantidadeDisponivel - 1
                )
                dao.atualizarLivro(livroAtualizado)

                Toast.makeText(
                    this@MainActivity,
                    "Empréstimo de \"${livro.titulo}\" registado para $nomeLeitor!",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Erro ao processar empréstimo: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun apagarLivro(livro: Livro) {
        lifecycleScope.launch {
            try {
                if (livro.quantidadeDisponivel < livro.quantidadeTotal) {
                    val emprestadas = livro.quantidadeTotal - livro.quantidadeDisponivel
                    throw RegistoComEmprestimoAtivoException(
                        "Não é possível apagar: este livro tem $emprestadas cópia(s) emprestada(s)."
                    )
                }
                dao.deletarLivro(livro)
                Toast.makeText(this@MainActivity, "Livro apagado com sucesso", Toast.LENGTH_SHORT).show()
            } catch (e: RegistoComEmprestimoAtivoException) {
                Toast.makeText(this@MainActivity, e.message, Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Erro ao eliminar da base de dados: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}