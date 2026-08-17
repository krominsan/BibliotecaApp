package com.ricardopires.bibliotecaapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leitores")
data class Leitor(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nome: String,
    val identificador: String
)