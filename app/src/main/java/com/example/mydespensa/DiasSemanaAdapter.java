package com.example.mydespensa;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class DiasSemanaAdapter extends RecyclerView.Adapter<DiasSemanaAdapter.DiaViewHolder> {

    private final List<String> listaDiasOriginal;
    private List<String> listaDiasFiltrados;
    private final Context context;

    // Controla o texto digitado na lupa para filtrar as receitas de cada bloco
    private String textoBusca = "";

    public DiasSemanaAdapter(List<String> listaDias, Context context) {
        this.listaDiasOriginal = listaDias;
        this.listaDiasFiltrados = new ArrayList<>(listaDias);
        this.context = context;
    }

    @NonNull
    @Override
    public DiaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.component_cardapio_dia_view, parent, false);
        return new DiaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DiaViewHolder holder, int position) {
        String dia = listaDiasFiltrados.get(position);
        holder.textDia.setText(dia);

        AppDatabase db = AppDatabase.getInstance(context);
        List<Receita> receitasDoDia = new ArrayList<>();

        // Vetor estável de uma posição para evitar erros de inicialização escopo dentro das Threads
        final CardapioAdapter[] cardapioAdapterRef = new CardapioAdapter[1];

        cardapioAdapterRef[0] = new CardapioAdapter(receitasDoDia, new CardapioAdapter.OnCardapioClickListener() {
            @Override
            public void onReceitaClick(Receita receita) {
                //Infla o layout customizado para a visualização completa
                View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_receita_view, null);

                // Mapeia os componentes
                TextView textNome = dialogView.findViewById(R.id.textVisualizarNome);
                TextView textIngredientes = dialogView.findViewById(R.id.textVisualizarIngredientes);
                TextView textModoPreparo = dialogView.findViewById(R.id.textVisualizarModoPreparo);
                TextView labelIngredientes = dialogView.findViewById(R.id.labelVisualizarIngredientes);
                TextView labelModo = dialogView.findViewById(R.id.labelVisualizarModo);
                android.widget.Button buttonFechar = dialogView.findViewById(R.id.buttonFecharVisualizacao);

                // Alimenta com os dados reais do banco
                textNome.setText(receita.getNome());

                // Validação inteligente para Ingredientes
                if (receita.getIngredientes() != null && !receita.getIngredientes().trim().isEmpty()) {
                    textIngredientes.setText(receita.getIngredientes());
                    textIngredientes.setVisibility(View.VISIBLE);
                    labelIngredientes.setVisibility(View.VISIBLE);
                } else {
                    textIngredientes.setVisibility(View.GONE);
                    labelIngredientes.setVisibility(View.GONE);
                }

                // Validação inteligente para Modo de Preparo
                if (receita.getModoPreparo() != null && !receita.getModoPreparo().trim().isEmpty()) {
                    textModoPreparo.setText(receita.getModoPreparo());
                    textModoPreparo.setVisibility(View.VISIBLE);
                    labelModo.setVisibility(View.VISIBLE);
                } else {
                    textModoPreparo.setVisibility(View.GONE);
                    labelModo.setVisibility(View.GONE);
                }

                // Cria o diálogo com fundo transparente para destacar os cantos arredondados do seu card
                androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(context)
                        .setView(dialogView)
                        .create();


                // Ação do botão fechar
                buttonFechar.setOnClickListener(vClose -> dialog.dismiss());

                dialog.show();

                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                }
            }

            @Override
            public void onReceitaLongClick(Receita receita) {
                // Clique Longo: Remove o vínculo do cardápio sem excluir a receita do livro
                new Thread(() -> {
                    Cardapio vinculo = db.cardapioDAO().buscarVinculo(dia, receita.getId());
                    if (vinculo != null) {
                        db.cardapioDAO().removerDoCardapio(vinculo);

                        // Recarrega a lista do dia atualizada direto do banco
                        List<Receita> listaAtualizada = db.receitaDAO().listarReceitasDoDia(dia);

                        // Notifica o adapter filho na Thread Principal para atualizar o visual
                        holder.itemView.post(() -> {
                            if (cardapioAdapterRef[0] != null) {
                                cardapioAdapterRef[0].atualizarLista(listaAtualizada);
                            }
                            Toast.makeText(context, receita.getNome() + " removido do cardápio!", Toast.LENGTH_SHORT).show();
                        });
                    }
                }).start();
            }
        });

        holder.recyclerViewReceitasDoDia.setLayoutManager(new LinearLayoutManager(context));
        holder.recyclerViewReceitasDoDia.setAdapter(cardapioAdapterRef[0]);

        // Carrega e filtra em background as receitas que pertencem a este bloco de dia
        new Thread(() -> {
            List<Receita> doBanco = db.receitaDAO().listarReceitasDoDia(dia);
            List<Receita> filtradas = new ArrayList<>();

            // Verifica se o usuário digitou o nome ou parte do dia da semana (ex: "quarta")
            boolean digitouNomeDoDia = dia.toLowerCase().contains(textoBusca.toLowerCase());

            for (Receita r : doBanco) {
                // Condição nova: se a busca estiver vazia, OU se bater com o dia, OU se o prato contiver o termo
                if (textoBusca.isEmpty() || digitouNomeDoDia || r.getNome().toLowerCase().contains(textoBusca.toLowerCase())) {
                    filtradas.add(r);
                }
            }

            if (context != null) {
                holder.itemView.post(() -> {
                    if (cardapioAdapterRef[0] != null) {
                        cardapioAdapterRef[0].atualizarLista(filtradas);
                    }
                });
            }
        }).start();

        // Clique no bloco do dia: Abre o seletor para adicionar novas receitas ao cardápio daquele dia
        holder.itemView.setOnClickListener(v -> {
            new Thread(() -> {
                // Busca todas as receitas do Livro Principal
                List<Receita> todasAsReceitas = db.receitaDAO().listarTodas();

                holder.itemView.post(() -> {
                    if (todasAsReceitas.isEmpty()) {
                        Toast.makeText(context, "Seu Livro de Receitas está vazio! Cadastre uma receita primeiro.", Toast.LENGTH_LONG).show();
                        return;
                    }

                    // Prepara o vetor de strings com os nomes das receitas
                    String[] nomesReceitas = new String[todasAsReceitas.size()];
                    for (int i = 0; i < todasAsReceitas.size(); i++) {
                        nomesReceitas[i] = todasAsReceitas.get(i).getNome();
                    }

                    // Monta a caixa de seleção rápida
                    androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(context);
                    builder.setTitle("Adicionar receita para " + dia);

                    builder.setItems(nomesReceitas, (dialog, index) -> {
                        Receita receitaEscolhida = todasAsReceitas.get(index);

                        // Cria e insere o vínculo no banco
                        new Thread(() -> {
                            Cardapio novoVinculo = new Cardapio(dia, receitaEscolhida.getId());
                            db.cardapioDAO().inserir(novoVinculo);

                            // Puxa as receitas do dia atualizadas
                            List<Receita> listaAtualizada = db.receitaDAO().listarReceitasDoDia(dia);

                            // Atualiza a RecyclerView interna imediatamente
                            holder.itemView.post(() -> {
                                if (cardapioAdapterRef[0] != null) {
                                    cardapioAdapterRef[0].atualizarLista(listaAtualizada);
                                }
                                Toast.makeText(context, receitaEscolhida.getNome() + " adicionado à " + dia + "!", Toast.LENGTH_SHORT).show();
                            });
                        }).start();
                    });

                    builder.setNegativeButton("Cancelar", null);
                    builder.show();
                });
            }).start();
        });
    }

    @Override
    public int getItemCount() {
        return listaDiasFiltrados.size();
    }

    public static class DiaViewHolder extends RecyclerView.ViewHolder {
        TextView textDia;
        RecyclerView recyclerViewReceitasDoDia;

        public DiaViewHolder(@NonNull View itemView) {
            super(itemView);
            textDia = itemView.findViewById(R.id.textDiaSemana);
            recyclerViewReceitasDoDia = itemView.findViewById(R.id.recyclerViewReceitasDoDia);
        }
    }

    // Recebe a string de filtro enviada pela barra de pesquisa
    public void aplicarFiltroDeBusca(String texto) {
        this.textoBusca = texto.trim().toLowerCase();

        // Roda a busca estruturada em background para não travar a interface
        new Thread(() -> {
            List<String> locaisFiltrados = new ArrayList<>();

            if (textoBusca.isEmpty()) {
                // Se a lupa estiver vazia, exibe os 7 dias normalmente
                locaisFiltrados.addAll(listaDiasOriginal);
            } else {
                AppDatabase db = AppDatabase.getInstance(context);

                for (String dia : listaDiasOriginal) {
                    // Condição 1: O nome do dia bate com o filtro? (Ex: "qu" em "quarta")
                    boolean bateComDia = dia.toLowerCase().contains(textoBusca);

                    // Condição 2: Alguma receita salva desse dia bate com o filtro?
                    List<Receita> receitasDoDia = db.receitaDAO().listarReceitasDoDia(dia);
                    boolean bateComReceita = false;

                    for (Receita r : receitasDoDia) {
                        if (r.getNome().toLowerCase().contains(textoBusca)) {
                            bateComReceita = true;
                            break; // Se achou uma, não precisa olhar o resto das receitas desse dia
                        }
                    }

                    // Se bater com o dia OU com o prato, joga o dia na lista temporária
                    if (bateComDia || bateComReceita) {
                        locaisFiltrados.add(dia);
                    }
                }
            }

            // Devolve a lista final calculada para a Thread Principal atualizar a tela
            if (context != null) {
                // holder.itemView.post ou um handler funciona. Como estamos no adapter, usamos o truque da main thread estável:
                new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                    listaDiasFiltrados = locaisFiltrados;
                    notifyDataSetChanged(); // Redesenha mudando o tamanho dos blocos na tela!
                });
            }
        }).start();
    }
}