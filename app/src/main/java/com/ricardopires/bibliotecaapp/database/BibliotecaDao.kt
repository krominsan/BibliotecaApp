package com.ricardopires.bibliotecaapp.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.ricardopires.bibliotecaapp.model.Emprestimo
import com.ricardopires.bibliotecaapp.model.Leitor
import com.ricardopires.bibliotecaapp.model.Livro
import kotlinx.coroutines.flow.Flow

@Dao
interface BibliotecaDao {

    // ---- Livros ----
    @Insert
    suspend fun inserirLivro(livro: Livro)

    @Update
    suspend fun atualizarLivro(livro: Livro)

    @Delete
    suspend fun deletarLivro(livro: Livro)

    // O Flow atualiza a interface automaticamente sempre que a tabela muda
    @Query("SELECT * FROM livros ORDER BY titulo")
    fun observarLivros(): Flow<List<Livro>>

    @Query("SELECT * FROM livros WHERE id = :id")
    suspend fun pesquisarLivroPorId(id: Int): Livro?

    @Query("SELECT COUNT(*) FROM livros WHERE isbn = :isbn")
    suspend fun verificarIsbnExistente(isbn: String): Int

    // ---- Leitores ----
    @Insert
    suspend fun inserirLeitor(leitor: Leitor): Long

    @Query("SELECT * FROM leitores WHERE identificador = :identificador")
    suspend fun pesquisarLeitorPorIdentificador(identificador: String): Leitor?

    @Query("SELECT * FROM leitores WHERE id = :id")
    suspend fun pesquisarLeitorPorId(id: Int): Leitor?

    // ---- Empréstimos ----
    @Insert
    suspend fun inserirEmprestimo(emprestimo: Emprestimo)

    @Update
    suspend fun atualizarEmprestimo(emprestimo: Emprestimo)

    @Query("SELECT * FROM emprestimos WHERE dataDevolucaoReal IS NULL ORDER BY dataDevolucaoPrevista")
    fun observarEmprestimosAtivos(): Flow<List<Emprestimo>>

    @Query("SELECT * FROM emprestimos WHERE livroId = :livroId AND dataDevolucaoReal IS NULL")
    suspend fun listarEmprestimosAtivosPorLivro(livroId: Int): List<Emprestimo>

    @Query("SELECT * FROM emprestimos WHERE leitorId = :leitorId AND dataDevolucaoReal IS NULL")
    suspend fun listarEmprestimosAtivosPorLeitor(leitorId: Int): List<Emprestimo>
}