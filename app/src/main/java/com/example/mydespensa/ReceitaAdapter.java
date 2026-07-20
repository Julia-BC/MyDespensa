package com.example.mydespensa;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ReceitaAdapter extends RecyclerView.Adapter<ReceitaAdapter.ViewHolder> {

    private List<Receita> listaReceitas;
    private final OnReceitaClickListener listener;

    public interface OnReceitaClickListener {
        void onReceitaClick(Receita receita);
    }

    public ReceitaAdapter(List<Receita> listaReceitas, OnReceitaClickListener listener) {
        this.listaReceitas = listaReceitas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.component_receita_view, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Receita receita = listaReceitas.get(position);

        // Preencha aqui com os IDs corretos do seu fragmento fragment_list_receita.xml
        holder.textNomeReceita.setText(receita.getNome());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onReceitaClick(receita);
        });
    }

    @Override
    public int getItemCount() {
        return listaReceitas.size();
    }

    public void atualizarLista(List<Receita> novaLista) {
        if (this.listaReceitas != novaLista) {
            this.listaReceitas.clear();
            this.listaReceitas.addAll(novaLista);
        }
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textNomeReceita;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Mapeie os componentes internos do card da receita aqui
            textNomeReceita = itemView.findViewById(R.id.textNomeReceita);

        }
    }
}