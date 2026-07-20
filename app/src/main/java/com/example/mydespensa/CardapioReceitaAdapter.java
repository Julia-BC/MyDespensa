package com.example.mydespensa;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CardapioReceitaAdapter extends RecyclerView.Adapter<CardapioReceitaAdapter.ReceitaCardapioViewHolder>{

    private final List<Receita> receitas;
    private final Context context;

    public CardapioReceitaAdapter(List<Receita> receitas, Context context) {
        this.receitas = receitas;
        this.context = context;
    }
    @NonNull
    @Override
    public ReceitaCardapioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context).inflate(R.layout.component_cardapio_receita_item, parent, false);
        return new ReceitaCardapioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReceitaCardapioViewHolder holder, int position) {
        Receita receita = receitas.get(position);

        // Define o nome da receita no bloco vinho
        holder.textNomeReceitaCardapio.setText(receita.getNome());

        // Define a lista de ingredientes no bloco laranja
        holder.textIngredientesCardapio.setText(receita.getIngredientes());
    }

    @Override
    public int getItemCount() {
        return receitas != null ? receitas.size() : 0;
    }

    // VIEWHOLDER: Mapeia os componentes do XML interno da receita no cardápio
    public static class ReceitaCardapioViewHolder extends RecyclerView.ViewHolder {
        TextView textNomeReceitaCardapio;
        TextView textIngredientesCardapio;

        public ReceitaCardapioViewHolder(@NonNull View itemView) {
            super(itemView);
            textNomeReceitaCardapio = itemView.findViewById(R.id.textNomeReceitaCardapio);
            textIngredientesCardapio = itemView.findViewById(R.id.textIngredientesCardapio);
        }
    }
}