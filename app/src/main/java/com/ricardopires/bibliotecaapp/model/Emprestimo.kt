package com.ricardopires.bibliotecaapp.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "emprestimos",
    foreignKeys = [
        ForeignKey(
            entity = Livro::class,
            parentColumns = ["id"],
            childColumns = ["livroId"],
            onDelete = ForeignKey.CASCADE // Garante que o histórico é limpo em cascata
        ),
        ForeignKey(entity = Leitor::class, parentColumns = ["id"], childColumns = ["leitorId"])
    ],
    indices = [Index("livroId"), Index("leitorId")]
)

data class Emprestimo(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val livroId: Int,
    val leitorId: Int,
    val dataEmprestimo: LocalDate,
    val dataDevolucaoPrevista: LocalDate,
    var dataDevolucaoReal: LocalDate? = null
)