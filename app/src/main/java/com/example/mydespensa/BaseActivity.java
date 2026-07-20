package com.example.mydespensa;

import android.content.Intent;

import androidx.annotation.IdRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public abstract class BaseActivity extends AppCompatActivity {

    protected abstract ItemDAO getItemDAO();

    /**
     * Configura a barra de navegação inferior para trocar os fragmentos no miolo da tela
     */
    protected void configurarBottomNav(int idItemSelecionado) {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNav);

        if (bottomNavigationView != null) {
            // Marca o ícone correto como selecionado visualmente
            bottomNavigationView.setSelectedItemId(idItemSelecionado);

            // Escuta os cliques nos ícones da barra inferior
            bottomNavigationView.setOnItemSelectedListener(item -> {
                Fragment fragmentSelecionado = null;
                int id = item.getItemId();

                if (id == R.id.nav_home) {
                    fragmentSelecionado = new HomeFragment();
                } else if (id == R.id.nav_lista) {
                    fragmentSelecionado = new ListaComprasFragment();
                } else if (id == R.id.nav_cardapio) {
                    fragmentSelecionado = new CardapioFragment();
                } else if (id == R.id.nav_receitas) {
                    fragmentSelecionado = new LivroReceitaFragment();
                }

                // Se um fragmento correspondente foi encontrado, faz a substituição no miolo
                if (fragmentSelecionado != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragmentContainer, fragmentSelecionado)
                            .commit();
                    return true;
                }

                return false;
            });
        }
    }
}