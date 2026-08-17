package com.ricardopires.bibliotecaapp.exceptions

// Lançada quando um formulário tem dados inválidos (ISBN mal formatado, campo vazio, etc.)
class DadosInvalidosException(message: String) : Exception(message)

// Lançada quando se tenta emprestar um livro sem cópias disponíveis
class LivroIndisponivelException(message: String) : Exception(message)

// Lançada quando se tenta apagar um Livro ou Leitor que ainda tem empréstimos ativos
class RegistoComEmprestimoAtivoException(message: String) : Exception(message)