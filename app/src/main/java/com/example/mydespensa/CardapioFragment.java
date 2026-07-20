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

import java.util.Arrays;
import java.util.List;

public class CardapioFragment extends Fragment implements NavTop.Pesquisavel {



    private RecyclerView recyclerViewCardapio;
    private CardapioAdapter adapter;
    private List<String> diasDaSemana;
    private DiasSemanaAdapter diasAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cardapio, container, false);

        recyclerViewCardapio = view.findViewById(R.id.recyclerViewCardapio);
        recyclerViewCardapio.setLayoutManager(new LinearLayoutManager(getContext()));

        // Lista fixa com os dias da semana que vão virar os blocos vinhos/rosados
        List<String> diasDaSemana = java.util.Arrays.asList(
                "DOMINGO", "SEGUNDA", "TERÇA", "QUARTA", "QUINTA", "SEXTA", "SÁBADO");

        // Inicializa o adapter passando os dias fixos
        diasAdapter = new DiasSemanaAdapter(diasDaSemana, requireContext());
        recyclerViewCardapio.setAdapter(diasAdapter);

        return view;
    }

    //  Filtra os itens dentro dos dias da semana
    @Override
    public void aplicarFiltro(String texto) {
        if (diasAdapter != null) {
            diasAdapter.aplicarFiltroDeBusca(texto);
        }
    }
}
