package com.example.mydespensa;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CardapioAdapter extends RecyclerView.Adapter<CardapioAdapter.CardapioViewHolder> {

    private final List<Receita> listaReceitas;
    private final OnCardapioClickListener listener;

    public interface OnCardapioClickListener {
        void onReceitaClick(Receita receita);       // Clique curto
        void onReceitaLongClick(Receita receita);   // Clique longo (Segurar)
    }

    public CardapioAdapter(List<Receita> listaReceitas, OnCardapioClickListener listener) {
        this.listaReceitas = listaReceitas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CardapioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.component_cardapio_receita_item, parent, false);
        return new CardapioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CardapioViewHolder holder, int position) {
        Receita receita = listaReceitas.get(position);

        // Alinhe o ID com o TextView do component
        holder.textNome.setText(receita.getNome());

        // Se a receita tiver ingredientes, exibe eles. Se estiver vazia, limpa o texto do modelo!
        if (receita.getIngredientes() != null && !receita.getIngredientes().trim().isEmpty()) {
            holder.textIngredientesCardapio.setText(receita.getIngredientes());
            holder.textIngredientesCardapio.setVisibility(View.VISIBLE);
            holder.labelIngredientes.setVisibility(View.VISIBLE);
            if (holder.labelIngredientes != null) holder.labelIngredientes.setVisibility(View.VISIBLE);
        } else {
                // Se o usuário não salvou ingredientes, limpa o texto fixo do modelo
            holder.textIngredientesCardapio.setText("");
            // Oculta a seção inteira para o card laranja ficar menor e elegante
            holder.textIngredientesCardapio.setVisibility(View.GONE);
            holder.labelIngredientes.setVisibility(View.GONE);
        }

        // Configura os Cliques
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onReceitaClick(receita);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onReceitaLongClick(receita);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return listaReceitas.size();
    }

    // Método utilitário para atualizar os mini cards de um dia quando uma receita for adicionada/removida
    public void atualizarLista(List<Receita> novaLista) {
        if (this.listaReceitas != novaLista) {
            this.listaReceitas.clear();
            this.listaReceitas.addAll(novaLista);
        }
        notifyDataSetChanged();
    }

    public static class CardapioViewHolder extends RecyclerView.ViewHolder {
        TextView textNome;
        TextView textIngredientesCardapio;
        TextView labelIngredientes;


        public CardapioViewHolder(@NonNull View itemView) {
            super(itemView);
            textNome = itemView.findViewById(R.id.textNomeReceitaCardapio);
            textIngredientesCardapio = itemView.findViewById(R.id.textIngredientesCardapio);
            labelIngredientes = itemView.findViewById(R.id.labelIngredientes);
        }
    }
}