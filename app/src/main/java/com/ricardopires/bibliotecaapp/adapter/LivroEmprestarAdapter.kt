package com.ricardopires.bibliotecaapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.ricardopires.bibliotecaapp.databinding.ItemLivroEmprestarBinding
import com.ricardopires.bibliotecaapp.model.Livro

class LivroEmprestarAdapter(
    private val aoClicarLivro: (Livro) -> Unit
) : RecyclerView.Adapter<LivroEmprestarAdapter.LivroViewHolder>() {

    private val differ = AsyncListDiffer(this, DiffCallback())

    // Lógica de ordenação: PRIMERIRO Disponíveis, DEPOIS A-Z
    fun submitList(lista: List<Livro>) {
        val listaOrdenada = lista.sortedWith(
            compareBy<Livro> { if (it.quantidadeDisponivel > 0) 0 else 1 } // Disponíveis primeiro
                .thenBy { it.titulo } // Depois pelo Título
        )
        differ.submitList(listaOrdenada)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LivroViewHolder {
        val binding = ItemLivroEmprestarBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LivroViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LivroViewHolder, position: Int) {
        val livro = differ.currentList[position]
        holder.bind(livro)

        // O click sobre o item inteiro, vai abrir a interface de empréstimo
        holder.binding.root.setOnClickListener { aoClicarLivro(livro) }
    }

    override fun getItemCount(): Int = differ.currentList.size

    inner class LivroViewHolder(val binding: ItemLivroEmprestarBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(livro: Livro) {
            binding.textTitulo.text = livro.titulo
            binding.textAutor.text = livro.autor
            binding.textDisponibilidade.text =
                "${livro.quantidadeDisponivel}/${livro.quantidadeTotal} disponíveis · ${livro.getEstado()}"

            // Lógica de Cores
            val context = binding.root.context
            val cor = when {
                livro.quantidadeDisponivel <= 0 -> ContextCompat.getColor(context, android.R.color.holo_red_dark) // Vermelho: indisponível
                livro.quantidadeDisponivel < livro.quantidadeTotal -> ContextCompat.getColor(context, android.R.color.holo_orange_dark) // Laranja: parcial
                else -> ContextCompat.getColor(context, android.R.color.holo_green_dark) // Verde: totalmente disponível
            }
            binding.textDisponibilidade.setTextColor(cor)
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<Livro>() {
        override fun areItemsTheSame(oldItem: Livro, newItem: Livro): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Livro, newItem: Livro): Boolean =
            oldItem == newItem
    }
}