package com.example.mydespensa;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    private List<Item> listaItens;
    private ItemDAO itemDAO;

    public ItemAdapter(List<Item> listaItens, ItemDAO itemDAO) {
        this.listaItens = listaItens;
        this.itemDAO = itemDAO;
    }

    // Método para atualizar a lista quando o usuário pesquisar algo
    public void filtrarLista(List<Item> listaFiltrada) {
        this.listaItens = listaFiltrada;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.component_item_view, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        Item item = listaItens.get(position);

        //Preenche os campos pedidos
        holder.textNome.setText(item.getNome());
        holder.textValidade.setText("Validade: " + item.getValidade());
        holder.textQuantidade.setText(String.format("%02d", item.getQuantidade()));

        // Busca a cor do item baseado na categoria em segundo plano
        AppDatabase db = AppDatabase.getInstance(holder.itemView.getContext());

        new Thread(() -> {
            // Busca a categoria vinculada ao item atual usando o ID salvo nele
            Category categoria = db.categoryDAO().buscarPorId(item.getCategoryId());

            // Retorna para a Thread principal do celular para pintar o componente visual
            holder.itemView.post(() -> {
                // Se o item tiver uma categoria válida e ela tiver uma cor cadastrada
                if (categoria != null && categoria.getCorHex() != 0) {
                    try {
                        // Transforma a String Hexadecimal da cor (ex: "#FF5733") em um formato que o Android entende
                        int corHex = categoria.getCorHex();

                        // Aplica a cor como uma "tintura" por cima do seu fundo arredondado original
                        holder.layoutItemContainer.getBackground().setTint(corHex);
                    } catch (Exception e) {
                        // Caso a String de cor esteja mal formatada no banco, usa a cor padrão de segurança
                        int corPadrao = ContextCompat.getColor(holder.itemView.getContext(), R.color.Primary_2);
                        holder.layoutItemContainer.getBackground().setTint(corPadrao);
                    }
                } else {
                    // SE NÃO TIVER CATEGORIA: Aplica a cor padrão (primary_2)
                    int corPadrao = ContextCompat.getColor(holder.itemView.getContext(), R.color.Primary_2);
                    holder.layoutItemContainer.getBackground().setTint(corPadrao);
                }
            });
        }).start();

        // Clique para Diminuir (-)
        holder.btnDiminuir.setOnClickListener(v -> {
            int qtdAtual = item.getQuantidade();

            if (qtdAtual > 0) {
                int novaQtd = qtdAtual - 1;

                if (novaQtd == 1){
                    android.content.Context context = holder.itemView.getContext();

                    View viewAviso = LayoutInflater.from(context).inflate(R.layout.dialog_aviso_add_list, null);
                    TextView textAviso = viewAviso.findViewById(R.id.textAviso);
                    textAviso.setText("O " + item.getNome() + " está com apenas 1 unidade.");

                    // Cria o AlertDialog do aviso
                    androidx.appcompat.app.AlertDialog dialogAviso = new androidx.appcompat.app.AlertDialog.Builder(context)
                            .setView(viewAviso)
                            .create();

                    if (dialogAviso.getWindow() != null) {
                        dialogAviso.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                    }

                    // Configura o botão "Não" (Apenas atualiza para 1 no banco e na tela)
                    viewAviso.findViewById(R.id.buttonNao).setOnClickListener(vNao -> {
                        item.setQuantidade(novaQtd);
                        holder.textQuantidade.setText(String.format("%02d", novaQtd));

                        new Thread(() -> {
                            itemDAO.atualizarQuantidade(item.getId(), novaQtd);
                        }).start();

                        dialogAviso.dismiss();
                    });

                    // Configura o botão "Sim" (Atualiza para 1 E joga na lista de compras)
                    viewAviso.findViewById(R.id.buttonSim).setOnClickListener(vSim -> {
                        item.setQuantidade(novaQtd);
                        holder.textQuantidade.setText(String.format("%02d", novaQtd));

                        new Thread(() -> {
                            itemDAO.atualizarQuantidade(item.getId(), novaQtd);
                            // Se você tiver uma lógica/DAO da lista de compras, chame-a aqui
                        }).start();

                        // Toast avisando o usuário
                        Toast.makeText(context, item.getNome() + " adicionado à lista de compras!", Toast.LENGTH_SHORT).show();
                        dialogAviso.dismiss();
                    });

                    dialogAviso.show();

                } else {

                    item.setQuantidade(qtdAtual - 1);
                    holder.textQuantidade.setText(String.format("%02d", item.getQuantidade()));

                    // SALVA AUTOMATICAMENTE NO BANCO DE DADOS
                    new Thread(() -> {
                        itemDAO.atualizarQuantidade(item.getId(), item.getQuantidade());
                    }).start();

                }
            }
        });

        // Clique para Aumentar (+)
        holder.btnAumentar.setOnClickListener(v -> {
            int qtdAtual = item.getQuantidade();
            item.setQuantidade(qtdAtual + 1);
            holder.textQuantidade.setText(String.format("%02d", item.getQuantidade()));

            new Thread(() -> {
                itemDAO.atualizarQuantidade(item.getId(), item.getQuantidade());
            }).start();
        });

        holder.layoutItemContainer.setOnClickListener(v -> {
            // Pega o contexto da tela e transforma em AppCompatActivity
            if (holder.itemView.getContext() instanceof androidx.appcompat.app.AppCompatActivity) {
                androidx.appcompat.app.AppCompatActivity activity =
                        (androidx.appcompat.app.AppCompatActivity) holder.itemView.getContext();

                // CHAMA NOVO POP-UP: Passando a activity, o DAO E o item atual
                NewItemDialog dialogEdicao = new NewItemDialog(activity, itemDAO, item);
                dialogEdicao.abrir();
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaItens.size();
    }

    public static class ItemViewHolder extends RecyclerView.ViewHolder {

        androidx.constraintlayout.widget.ConstraintLayout layoutItemContainer;

        TextView textNome, textValidade, textQuantidade;
        ImageView btnDiminuir, btnAumentar;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);

            layoutItemContainer = itemView.findViewById(R.id.layoutItemContainer);
            textNome = itemView.findViewById(R.id.textNomeItem);
            textValidade = itemView.findViewById(R.id.textValidadeItem);
            textQuantidade = itemView.findViewById(R.id.textContadorQuantidade);
            btnDiminuir = itemView.findViewById(R.id.btnDiminuirItem);
            btnAumentar = itemView.findViewById(R.id.btnAumentarItem);
        }
    }

}
