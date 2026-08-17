package com.ricardopires.bibliotecaapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "livros")
data class Livro(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String,
    val autor: String,
    val isbn: String,
    val quantidadeTotal: Int,
    var quantidadeDisponivel: Int
) {
    fun getEstado(): String = when {
        quantidadeDisponivel <= 0 -> "Totalmente Emprestado"
        quantidadeDisponivel == quantidadeTotal -> "Disponível"
        else -> "Parcialmente Emprestado"
    }
}