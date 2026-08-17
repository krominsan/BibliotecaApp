package com.ricardopires.bibliotecaapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.ricardopires.bibliotecaapp.databinding.ItemEmprestimoBinding
import com.ricardopires.bibliotecaapp.model.Emprestimo
import java.time.format.DateTimeFormatter

class EmprestimoAdapter(
    private val aoClicarDevolver: (Emprestimo) -> Unit
) : RecyclerView.Adapter<EmprestimoAdapter.EmprestimoViewHolder>() {

    data class EmprestimoComDetalhes(
        val emprestimo: Emprestimo,
        val tituloLivro: String,
        val nomeLeitor: String
    )

    private val differ = AsyncListDiffer(this, DiffCallback())

    fun submitList(lista: List<EmprestimoComDetalhes>) {
        differ.submitList(lista)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmprestimoViewHolder {
        val binding = ItemEmprestimoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EmprestimoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EmprestimoViewHolder, position: Int) {
        val item = differ.currentList[position]
        holder.bind(item, aoClicarDevolver)
    }

    override fun getItemCount(): Int = differ.currentList.size

    inner class EmprestimoViewHolder(val binding: ItemEmprestimoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

        fun bind(item: EmprestimoComDetalhes, aoClicarDevolver: (Emprestimo) -> Unit) {
            binding.textLivroTitulo.text = item.tituloLivro
            binding.textLeitorNome.text = "Leitor: ${item.nomeLeitor}"
            binding.textDataEmprestimo.text = "Empréstimo em: ${item.emprestimo.dataEmprestimo.format(formatter)}"
            binding.textDataDevolucao.text = "Devolução prevista: ${item.emprestimo.dataDevolucaoPrevista.format(formatter)}"
            binding.btnDevolver.setOnClickListener { aoClicarDevolver(item.emprestimo) }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<EmprestimoComDetalhes>() {
        override fun areItemsTheSame(oldItem: EmprestimoComDetalhes, newItem: EmprestimoComDetalhes): Boolean =
            oldItem.emprestimo.id == newItem.emprestimo.id

        override fun areContentsTheSame(oldItem: EmprestimoComDetalhes, newItem: EmprestimoComDetalhes): Boolean =
            oldItem == newItem
    }
}