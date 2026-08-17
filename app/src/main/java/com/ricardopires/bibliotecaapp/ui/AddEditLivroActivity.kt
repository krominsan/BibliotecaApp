package com.ricardopires.bibliotecaapp.ui

import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.ricardopires.bibliotecaapp.database.AppDatabase
import com.ricardopires.bibliotecaapp.databinding.ActivityAddEditLivroBinding
import com.ricardopires.bibliotecaapp.exceptions.DadosInvalidosException
import com.ricardopires.bibliotecaapp.model.Livro
import kotlinx.coroutines.launch

class AddEditLivroActivity : BaseActivity() {

    private lateinit var binding: ActivityAddEditLivroBinding
    private val dao by lazy { AppDatabase.getInstance(this).bibliotecaDao() }
    private var livroId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditLivroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        livroId = intent.getIntExtra("LIVRO_ID", 0)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        if (livroId > 0) {
            // Edição: carregar dados do livro
            supportActionBar?.title = "Editar Livro"
            carregarLivro()
        } else {
            supportActionBar?.title = "Adicionar Livro"
        }

        binding.btnGuardar.setOnClickListener {
            guardarLivro()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun carregarLivro() {
        lifecycleScope.launch {
            // O Room executa em background e devolve o resultado diretamente
            val livro = dao.pesquisarLivroPorId(livroId)
            livro?.let {
                binding.editTitulo.setText(it.titulo)
                binding.editAutor.setText(it.autor)
                binding.editIsbn.setText(it.isbn)
                binding.editQuantidade.setText(it.quantidadeTotal.toString())

                // Bloqueia edição do ISBN, é um identificador único e estável
                binding.editIsbn.isEnabled = false
                binding.layoutIsbn.isHelperTextEnabled = true
                binding.layoutIsbn.helperText = "O ISBN não pode ser alterado após o registo do livro"
            }
        }
    }

    private fun guardarLivro() {
        val titulo = binding.editTitulo.text.toString().trim()
        val autor = binding.editAutor.text.toString().trim()
        val isbn = binding.editIsbn.text.toString().trim().uppercase()
        val quantidadeStr = binding.editQuantidade.text.toString().trim()

        try {
            if (titulo.isEmpty()) throw DadosInvalidosException("O título é obrigatório")
            if (autor.isEmpty()) throw DadosInvalidosException("O autor é obrigatório")
            if (isbn.isEmpty()) throw DadosInvalidosException("O ISBN é obrigatório")
            if (isbn.length != 10) throw DadosInvalidosException("O ISBN deve ter 10 caracteres")
            if (quantidadeStr.isEmpty()) throw DadosInvalidosException("A quantidade é obrigatória")

            val quantidade = quantidadeStr.toInt()
            if (quantidade <= 0) throw DadosInvalidosException("A quantidade deve ser superior a zero")

            lifecycleScope.launch {
                val count = dao.verificarIsbnExistente(isbn)

                if (livroId > 0) {
                    val livroExistente = dao.pesquisarLivroPorId(livroId)
                    livroExistente?.let {
                        if (it.isbn != isbn && count > 0) {
                            binding.layoutIsbn.error = "Este ISBN já está registado noutro livro"
                            return@launch
                        }

                        val livrosEmprestados = it.quantidadeTotal - it.quantidadeDisponivel
                        if (quantidade < livrosEmprestados) {
                            binding.layoutQuantidade.error = "Existem $livrosEmprestados cópias emprestadas. Não podes reduzir o total para $quantidade."
                            return@launch
                        }

                        val livroAtualizado = it.copy(
                            titulo = titulo,
                            autor = autor,
                            isbn = isbn,
                            quantidadeTotal = quantidade,
                            quantidadeDisponivel = quantidade - livrosEmprestados
                        )
                        dao.atualizarLivro(livroAtualizado)
                    }
                } else {
                    if (count > 0) {
                        Toast.makeText(this@AddEditLivroActivity, "Já existe um livro com este ISBN", Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    val novoLivro = Livro(
                        titulo = titulo,
                        autor = autor,
                        isbn = isbn,
                        quantidadeTotal = quantidade,
                        quantidadeDisponivel = quantidade
                    )
                    dao.inserirLivro(novoLivro)
                }

                Toast.makeText(this@AddEditLivroActivity, "Livro guardado com sucesso!", Toast.LENGTH_SHORT).show()
                finish()
            }
        } catch (e: DadosInvalidosException) {
            when {
                e.message?.contains("ISBN") == true -> binding.layoutIsbn.error = e.message
                e.message?.contains("quantidade") == true -> binding.layoutQuantidade.error = e.message
                e.message?.contains("título") == true -> binding.layoutTitulo.error = e.message
                e.message?.contains("autor") == true -> binding.layoutAutor.error = e.message
                else -> Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
            }
        } catch (e: NumberFormatException) {
            binding.layoutQuantidade.error = "A quantidade deve ser um número válido"
        }
    }
}