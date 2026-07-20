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

import java.util.List;

public class HomeFragment extends Fragment implements NavTop.Pesquisavel {

    private RecyclerView recyclerViewItens;
    private ItemAdapter adapter;
    private ItemDAO itemDAO;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        // Infla apenas o miolo da lista (Crie um XML simples com o seu RecyclerView e campo de busca se desejar)
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Obtém o DAO da Activity
        MainActivity activity = (MainActivity) getActivity();
        if (activity != null) {
            itemDAO = activity.getItemDAO();
        }

        recyclerViewItens = view.findViewById(R.id.recyclerViewItens);
        recyclerViewItens.setLayoutManager(new LinearLayoutManager(getContext()));

        // Carrega todos os itens sem filtro ao abrir a tela
        carregarItens("");

        return view;
    }

    /**
     * Busca os itens na Thread secundária baseando-se no texto digitado
     */
    public void carregarItens(String query) {
        // Proteção caso o Fragment seja iniciado antes do banco estar pronto
        if (itemDAO == null) return;

        new Thread(() -> {
            // Executa a query de busca global (Se vazio traz tudo, se tiver texto filtra)
            List<Item> itens = itemDAO.pesquisarTudo(query);

            // Retorna para a Thread principal garantindo que o Fragment ainda existe na tela
            if (isAdded() && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    // Se o adapter já existe, só atualiza os dados para não pesar a tela
                    if (adapter == null) {
                        adapter = new ItemAdapter(itens, itemDAO);
                        recyclerViewItens.setAdapter(adapter);
                    } else {
                        adapter.filtrarLista(itens);
                    }
                });
            }
        }).start();
    }

    @Override
    public void aplicarFiltro(String texto) {
        carregarItens(texto);
    }
}

