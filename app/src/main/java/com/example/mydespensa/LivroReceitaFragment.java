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

public class LivroReceitaFragment extends Fragment implements NavTop.Pesquisavel {

    private RecyclerView recyclerViewReceitas;
    private ReceitaAdapter adapter;
    private ReceitaDAO receitaDAO;

    // Lista única e global que comanda a tela de forma estável
    private final List<Receita> listaReceitas = new ArrayList<>();
    private String textoBuscaAtual = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        //Bloco para carregar a lista de receitas
        View view = inflater.inflate(R.layout.fragment_livro_receita, container, false);

        // Inicializa o DAO através do banco da MainActivity ou direto do AppDatabase
        AppDatabase db = AppDatabase.getInstance(requireContext());
        receitaDAO = db.receitaDAO();

        // Configura a RecyclerView
        recyclerViewReceitas = view.findViewById(R.id.recyclerViewLivroReceita);
        recyclerViewReceitas.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewReceitas.setHasFixedSize(true);

        // Instancia o Adapter passando a lista master e o listener de clique para edição
        adapter = new ReceitaAdapter(listaReceitas, receita -> {
            // Quando clicar em qualquer card da lista, abre o Pop-up em Modo Edição!
            new NewReceitaDialog((androidx.appcompat.app.AppCompatActivity) requireActivity(), receitaDAO, receita, this).abrir();
        });

        recyclerViewReceitas.setAdapter(adapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Garante que a lista atualize sempre que o fragmento reaparecer na tela
        carregarReceitasdoBanco(textoBuscaAtual);
    }

    /**
     * Busca as receitas no banco de dados Room em segundo plano
     */
    public void carregarReceitasdoBanco(String query) {
        this.textoBuscaAtual = query;
        if (receitaDAO == null) return;

        new Thread(() -> {
            //Busca os dados novos do banco em uma lista temporária
            List<Receita> dadosDoBanco;
            if (query.isEmpty()) {
                dadosDoBanco = receitaDAO.listarTodas();
            } else {
                dadosDoBanco = receitaDAO.pesquisarPorNome(query);
            }

            // Retorna para a Thread Principal para atualizar a lista de forma segura
            if (isAdded() && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    // Limpa a lista antiga e insere os novos dados sem quebrar o objeto final
                    listaReceitas.clear();
                    listaReceitas.addAll(dadosDoBanco);

                    // Como o adapter já foi criado no onCreateView, apenas notificamos a mudança
                    if (adapter != null) {
                        adapter.atualizarLista(listaReceitas);
                    }
                });
            }
        }).start();
    }

    //Chamado direto da MainActivity quando o usuário digita na Lupa
    @Override
    public void aplicarFiltro(String texto) {
        carregarReceitasdoBanco(texto);
    }
}
