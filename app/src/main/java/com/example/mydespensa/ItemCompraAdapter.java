package com.example.mydespensa;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import com.google.android.material.checkbox.MaterialCheckBox;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ItemCompraAdapter extends RecyclerView.Adapter<ItemCompraAdapter.ViewHolder> {

    private List<ItemCompra> listaItens;
    private final ItemCompraDAO itemCompraDAO;
    private final OnItemInteractionListener listener;

    public interface OnItemInteractionListener {
        void onItemDeleted(int position, ItemCompra item);
        void onItemCheckChanged(ItemCompra item);
    }

    public ItemCompraAdapter(List<ItemCompra> listaItens, ItemCompraDAO itemCompraDAO, OnItemInteractionListener listener) {
        this.listaItens = listaItens;
        this.itemCompraDAO = itemCompraDAO;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.component_item_compra_view, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, int position) {
        final ItemCompra item = listaItens.get(position);

        // Desvincula listeners antigos para evitar espelhamento ou reciclagem com bug
        holder.checkItem.setOnCheckedChangeListener(null);
        holder.editNome.setOnKeyListener(null);
        if (holder.textWatcher != null) {
            holder.editNome.removeTextChangedListener(holder.textWatcher);
        }

        // Coloca os dados puros do objeto nos elementos visuais
        holder.editNome.setText(item.getNome());
        holder.checkItem.setChecked(item.getComprado());

        // Aplica o desfoque/opacidade baixa se o checkbox estiver marcado (True)
        if (item.getComprado()) {
            holder.itemView.setAlpha(0.4f);
        } else {
            holder.itemView.setAlpha(1.0f);
        }

        // SALVA NO BANCO SILENCIOSAMENTE ENQUANTO DIGITA
        holder.textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String novoTexto = s.toString();

                // 🟢 SÓ ATUALIZA SE O USUÁRIO REALMENTE DIGITOU ALGO DIFERENTE
                // Isso impede o setText() do Android de disparar o banco em loop!
                if (!novoTexto.equals(item.getNome())) {
                    item.setNome(novoTexto);
                    new Thread(() -> itemCompraDAO.atualizar(item)).start();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };
        holder.editNome.addTextChangedListener(holder.textWatcher);

        // DELETA SE O USUÁRIO APAGAR ATÉ FICAR VAZIO
        holder.editNome.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                if (holder.editNome.getText().toString().isEmpty()) {
                    int posAtual = holder.getAdapterPosition();
                    if (posAtual != RecyclerView.NO_POSITION) {
                        listener.onItemDeleted(posAtual, item);
                        return true;
                    }
                }
            }
            return false;
        });

        // CLIQUE NO CHECKBOX: MOVE PARA O FINAL COM DESFOQUE
        holder.checkItem.setOnCheckedChangeListener((buttonView, isChecked) -> {
            item.setComprado(isChecked);
            new Thread(() -> {
                itemCompraDAO.atualizar(item);
                if (buttonView.getContext() instanceof android.app.Activity) {
                    ((android.app.Activity) buttonView.getContext()).runOnUiThread(() -> {
                        listener.onItemCheckChanged(item);
                    });
                }
            }).start();
        });
    }

    @Override
    public int getItemCount() { return listaItens.size(); }

    public void atualizarLista(List<ItemCompra> novaLista) {
        if (this.listaItens != novaLista) {
            this.listaItens.clear();
            this.listaItens.addAll(novaLista);
        }
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCheckBox checkItem;
        EditText editNome;
        TextWatcher textWatcher;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            checkItem = itemView.findViewById(R.id.checkItemCompra);
            editNome = itemView.findViewById(R.id.editNomeItemCompra);
        }
    }
}