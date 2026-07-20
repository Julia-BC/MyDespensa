package com.example.mydespensa;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ListaComprasFragment extends Fragment implements NavTop.Pesquisavel {

    private RecyclerView recyclerViewListaCompras;
    private ItemCompraAdapter adapter;
    private ItemCompraDAO itemCompraDAO;

    // Lista única e global que comanda a tela de forma estável
    private final List<ItemCompra> itensCompraOrdenados = new ArrayList<>();
    private String textoBuscaAtual = "";
    private boolean estáAdicionandoItem = false; // TRAVA DE SEGURANÇA

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Infla a View mestre da tela
        View view = inflater.inflate(R.layout.fragment_list_compra, container, false);

        // Inicializa o Banco Room
        AppDatabase db = AppDatabase.getInstance(requireContext());
        itemCompraDAO = db.itemCompraDAO();

        // Captura o componente visual
        recyclerViewListaCompras = view.findViewById(R.id.recyclerViewListaCompras);

        // Força o gerenciador de layout linear direto no componente
        recyclerViewListaCompras.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewListaCompras.setHasFixedSize(true);

        // Cria o adapter vinculando a lista unificada global
        adapter = new ItemCompraAdapter(itensCompraOrdenados, itemCompraDAO, new ItemCompraAdapter.OnItemInteractionListener() {
            @Override
            public void onItemDeleted(int position, ItemCompra item) {
                new Thread(() -> {
                    itemCompraDAO.deletar(item);
                    if (isAdded() && getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            int indiceReal = itensCompraOrdenados.indexOf(item);
                            if (indiceReal != -1) {
                                itensCompraOrdenados.remove(indiceReal);
                                adapter.atualizarLista(itensCompraOrdenados);
                            }
                        });
                    }
                }).start();
            }

            @Override
            public void onItemCheckChanged(ItemCompra item) {
                carregarItensDaLista(textoBuscaAtual);
            }
        });

        // Tranca o acoplamento físico ANTES do retorno da view
        recyclerViewListaCompras.setAdapter(adapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        this.estáAdicionandoItem = false;
        carregarItensDaLista("");
    }

    // Chamado pelo clique do botão + na MainActivity
    public void adicionarCardDiretoNaLista() {
        if (itemCompraDAO == null || estáAdicionandoItem) return;

        estáAdicionandoItem = true; // Ativa a trava para o carregarLista não estragar a digitação

        new Thread(() -> {
            // Garante que ele nasce limpo.
            ItemCompra novoItem = new ItemCompra("", false);
            long id = itemCompraDAO.inserir(novoItem);
            novoItem.setId((int) id);

            if (getActivity() != null && isAdded()) {
                getActivity().runOnUiThread(() -> {
                    int posicaoInsercao = 0;

                    // Insere na primeira posição da nossa lista de memória
                    itensCompraOrdenados.add(posicaoInsercao, novoItem);

                    if (adapter != null) {
                        // Avisa o RecyclerView para renderizar o card vermelho do XML na hora!
                        adapter.notifyItemInserted(posicaoInsercao);
                    }

                    recyclerViewListaCompras.scrollToPosition(posicaoInsercao);

                    // Aguarda o card inflar na tela e força a abertura estável do teclado
                    recyclerViewListaCompras.postDelayed(() -> {
                        RecyclerView.ViewHolder holder = recyclerViewListaCompras.findViewHolderForAdapterPosition(posicaoInsercao);
                        if (holder instanceof ItemCompraAdapter.ViewHolder) {
                            ItemCompraAdapter.ViewHolder vh = (ItemCompraAdapter.ViewHolder) holder;
                            vh.editNome.requestFocus();

                            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                            if (imm != null) {
                                imm.showSoftInput(vh.editNome, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
                            }
                        }
                        estáAdicionandoItem = false; // Libera a trava de segurança
                    }, 180);
                });
            }
        }).start();
    }

    public void carregarItensDaLista(String query) {
        this.textoBuscaAtual = query;
        if (itemCompraDAO == null || estáAdicionandoItem) return;

        new Thread(() -> {
            List<ItemCompra> dadosDoBanco = query.isEmpty() ? itemCompraDAO.listarTodos() : itemCompraDAO.pesquisarPorNome(query);

            List<ItemCompra> ativos = new ArrayList<>();
            List<ItemCompra> concluidos = new ArrayList<>();

            for (ItemCompra item : dadosDoBanco) {
                if (item.getComprado()) concluidos.add(item);
                else ativos.add(item);
            }

            // Bloqueia o container visual para que nenhuma outra Thread mexa nele simultaneamente
            synchronized (itensCompraOrdenados) {
                if (isAdded() && getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        itensCompraOrdenados.clear();
                        itensCompraOrdenados.addAll(ativos);
                        itensCompraOrdenados.addAll(concluidos);

                        if (adapter != null) {
                            adapter.atualizarLista(itensCompraOrdenados);
                        }
                    });
                }
            }
        }).start();
    }

    private void configurarNovoAdapter() {
        if (recyclerViewListaCompras != null && adapter != null) {
            recyclerViewListaCompras.setAdapter(adapter);
        }
    }

    @Override
    public void aplicarFiltro(String texto) { carregarItensDaLista(texto); }
}