package com.ricardopires.bibliotecaapp.adapter

import android.view.LayoutInflater
import android.view.Menu
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.ricardopires.bibliotecaapp.databinding.ItemLivroBinding
import com.ricardopires.bibliotecaapp.model.Livro

class LivroAdapter(
    private val aoClicarEditar: (Livro) -> Unit, // Abrir Edição
    private val aoClicarApagar: (Livro) -> Unit, // Botão de Apagar
    private val aoClicarEmprestar: (Livro) -> Unit, // Botão de Emprestar
    private val aoClicarDetalhes: (Livro) -> Unit // Clicar sobre o Livro: detalhes
) : RecyclerView.Adapter<LivroAdapter.LivroViewHolder>() {

    private val differ = AsyncListDiffer(this, DiffCallback())

    fun submitList(lista: List<Livro>) {
        differ.submitList(lista)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LivroViewHolder {
        val binding = ItemLivroBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LivroViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LivroViewHolder, position: Int) {
        val livro = differ.currentList[position]
        holder.bind(livro)
        holder.binding.btnEmprestar.setOnClickListener { aoClicarEmprestar(livro) } // Binding do Toast para Emprestar
        holder.binding.btnApagar.setOnClickListener { aoClicarApagar(livro) } // Binding do Toast para Apagar
        holder.binding.root.setOnClickListener { aoClicarDetalhes(livro) } // Binding do Onclick sobre o "root" element
        holder.binding.btnOpcoes.setOnClickListener { view -> // Binding do Botão Overflow
            // Cria o menu pop-up ancorado ao botão clicado
            val popup = PopupMenu(view.context, view)

            // Adiciona a opção de editar dinamicamente
            popup.menu.add(Menu.NONE, 1, 1, "Editar Livro")

            // Define o que acontece quando clicas na opção do menu
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    1 -> {
                        aoClicarEditar(livro)
                        true
                    }
                    else -> false
                }
            }
            // Mostra o menu no no ecrã com o metodo show()
            popup.show()
        }
    }

    override fun getItemCount(): Int = differ.currentList.size

    inner class LivroViewHolder(val binding: ItemLivroBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(livro: Livro) {
            binding.textTitulo.text = livro.titulo
            binding.textAutor.text = livro.autor
            binding.textDisponibilidade.text =
                "${livro.quantidadeDisponivel}/${livro.quantidadeTotal} disponíveis · ${livro.getEstado()}"
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<Livro>() {
        override fun areItemsTheSame(oldItem: Livro, newItem: Livro): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Livro, newItem: Livro): Boolean =
            oldItem == newItem
    }
}