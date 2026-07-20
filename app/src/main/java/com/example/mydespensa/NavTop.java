package com.example.mydespensa;

import android.app.Activity;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class NavTop {

    public interface Pesquisavel {
        void aplicarFiltro(String searchText);
    }

    // Método estático para configurar todo o comportamento do NavTop de uma vez só
    public static void configurar(AppCompatActivity activity, View topNavView, CategoryDAO categoryDAO) {

        ImageView btnLupaPesquisa = activity.findViewById(R.id.buttonSearch);
        EditText inputPesquisa = activity.findViewById(R.id.inputPesquisa);

        if (btnLupaPesquisa != null && inputPesquisa != null) {
            // 1. Configura o clique para abrir/esconder o campo de texto igual você tinha
            btnLupaPesquisa.setOnClickListener(v -> {
                if (inputPesquisa.getVisibility() == View.GONE) {
                    inputPesquisa.setVisibility(View.VISIBLE);
                    inputPesquisa.requestFocus();
                    // Abre o teclado
                    android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.showSoftInput(inputPesquisa, 0);
                } else {
                    inputPesquisa.setVisibility(View.GONE);
                    inputPesquisa.setText(""); // Reseta a busca ao fechar
                    // Oculta o teclado
                    android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.hideSoftInputFromWindow(inputPesquisa.getWindowToken(), 0);
                }
            });

            // 2. Escuta o que está sendo digitado para filtrar a lista
            inputPesquisa.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String textoDigitado = s.toString().trim();
                    Fragment fragmentAtual = activity.getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);

                    if (fragmentAtual instanceof Pesquisavel) {
                        ((Pesquisavel) fragmentAtual).aplicarFiltro(textoDigitado);
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        // LOGICA DA BARRA DE PESQUISA
        EditText editPesquisa = topNavView.findViewById(R.id.inputPesquisa);
        if (editPesquisa != null) {
            editPesquisa.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String texto = s.toString();

                    // Encontra qual fragmento está aberto no meio do aplicativo agora
                    Fragment fragmentAtual = activity.getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);

                    // Se o fragmento aceitar pesquisa, passa o texto para ele filtrar
                    if (fragmentAtual instanceof Pesquisavel) {
                        ((Pesquisavel) fragmentAtual).aplicarFiltro(texto);
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }


        // LÓGICA DO POPUP MENU (CATEGORIAS)
        ImageView btnMenu = topNavView.findViewById(R.id.buttonMenu);
        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> {
                PopupMenu popup = new PopupMenu(activity, btnMenu);
                popup.getMenuInflater().inflate(R.menu.menu_top_functions, popup.getMenu());

                popup.setOnMenuItemClickListener(item -> {
                    if (item.getItemId() == R.id.menu_categorias) {
                        // Abre a listagem de categorias dinâmica (sem criar arquivo novo)
                        abrirDialogCategorias(activity, categoryDAO);
                        return true;
                    }
                    return false;
                });
                popup.show();
            });
        }
    }

    // Método auxiliar privado para desenhar a lista de categorias na tela
    private static void abrirDialogCategorias(AppCompatActivity activity, CategoryDAO categoryDAO) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        View dialogView = activity.getLayoutInflater().inflate(R.layout.dialog_list_category, null);
        builder.setView(dialogView);

        AlertDialog listDialog = builder.create();

        // Botão Nova Categoria
        com.google.android.material.button.MaterialButton btnNova = dialogView.findViewById(R.id.buttonNewCategory);
        btnNova.setOnClickListener(v -> {
            listDialog.dismiss();
            new NewCategoryDialog(activity, categoryDAO).exibir();
        });

        // Configura a lista (RecyclerView)
        RecyclerView rv = dialogView.findViewById(R.id.recyclerViewCategoriasDialog);
        rv.setLayoutManager(new LinearLayoutManager(activity));

        // Busca dados no banco Room em segundo plano
        new Thread(() -> {
            List<Category> lista = categoryDAO.listarTodas();
            activity.runOnUiThread(() -> {
                rv.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                    @androidx.annotation.NonNull
                    @Override
                    public RecyclerView.ViewHolder onCreateViewHolder(@androidx.annotation.NonNull android.view.ViewGroup parent, int viewType) {
                        View itemView = activity.getLayoutInflater().inflate(R.layout.component_category_view, parent, false);
                        return new RecyclerView.ViewHolder(itemView) {};
                    }

                    @Override
                    public void onBindViewHolder(@androidx.annotation.NonNull RecyclerView.ViewHolder holder, int position) {
                        Category cat = lista.get(position);
                        android.widget.TextView txt = holder.itemView.findViewById(R.id.textNomeCategory);
                        View cor = holder.itemView.findViewById(R.id.viewCorCategoria);

                        txt.setText(cat.getNome());
                        if (cor != null && cor.getBackground() != null) {
                            cor.getBackground().setTint(cat.getCorHex());
                        }


                        // CLIQUE NA LINHA DA LISTA: Abre para editar os dados da categoria!
                        holder.itemView.setOnClickListener(v -> {
                            listDialog.dismiss(); // 1. Fecha o pop-up de listagem atual

                            // Abre o pop-up de cadastro passando a categoria selecionada para o construtor!
                            NewCategoryDialog editDialog = new NewCategoryDialog(activity, categoryDAO, cat);
                            editDialog.exibir();
                        });
                    }

                    @Override
                    public int getItemCount() { return lista.size(); }
                });
            });
        }).start();

        listDialog.show();
    }
}