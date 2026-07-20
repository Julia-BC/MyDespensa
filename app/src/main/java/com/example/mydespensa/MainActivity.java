package com.example.mydespensa;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

public class MainActivity extends BaseActivity {

    private AppDatabase db;
    private ItemDAO itemDAO;

    //Identifica qual DAO deve o FAB vai usar
    @Override
    protected ItemDAO getItemDAO() {
        return this.itemDAO;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // INICIALIZAÇÃO DO BANCO DE DADOS ROOM
        db = androidx.room.Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "mydespensa_database").build();
        itemDAO = db.itemDAO();
        CategoryDAO categoryDAO = db.categoryDAO();

        configurarBottomNav(R.id.nav_home);

        //Carrega o HomeFragment por padrão ao abrir o app
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new HomeFragment())
                    .commit();
        }


        // LOGICA DA NAV SUPERIOR
        View topNav = findViewById(R.id.topNav);
        NavTop.configurar(this, topNav, categoryDAO);


        // LÓGICA DO BOTÃO ADICIONAR (FAB)
        View footer = findViewById(R.id.footerContainer);
        if (footer != null) {
            com.google.android.material.floatingactionbutton.FloatingActionButton fabAdd =
                    footer.findViewById(R.id.fabAdd);

            if (fabAdd != null) {
                fabAdd.setOnClickListener(v -> {
                    // Identifica o fragmento exibido por trás do clique
                    Fragment fragmentAtual = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);

                    // Se for a Home (Despensa), abre o pop-up de cadastrar novo item
                    if (fragmentAtual instanceof HomeFragment) {
                        NewItemDialog dialog = new NewItemDialog(MainActivity.this, itemDAO);
                        dialog.abrir();

                    // Se for a Lista de Compras
                    } else if (fragmentAtual instanceof ListaComprasFragment) {
                        ((ListaComprasFragment) fragmentAtual).adicionarCardDiretoNaLista();

                    // Se for o Livro de Receitas
                    } else if (fragmentAtual instanceof LivroReceitaFragment) {
                        NewReceitaDialog dialog = new NewReceitaDialog(
                                MainActivity.this,
                                db.receitaDAO(),
                                (LivroReceitaFragment) fragmentAtual
                        );
                        dialog.abrir();

                    // Se for o Cardápio
                    }else if (fragmentAtual instanceof CardapioFragment) {
                        NewReceitaDialog dialog = new NewReceitaDialog(
                                MainActivity.this,
                                db.receitaDAO(),
                                null
                        );
                        dialog.abrir();
                    }
                });
            }
        }
    }


    /**
     * Função utilitária opcional para fechar o teclado ao esconder a barra
     */
    private void ocultarTeclado(View view) {
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

}