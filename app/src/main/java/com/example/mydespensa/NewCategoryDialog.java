package com.example.mydespensa;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import yuku.ambilwarna.AmbilWarnaDialog;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;

public class NewCategoryDialog {
    private final Activity activity;
    private final CategoryDAO categoryDAO;
    private final Category categoriaParaEditar;
    private AlertDialog alertDialog;
    private int corSelecionadaHex = 0xFFFFFFFF;


    // Construtor 1: Usado para CRIAR nova categoria (Passa null na edição) recebendo a Activity e o DAO para salvar no Room
    public NewCategoryDialog(Activity activity, CategoryDAO categoryDAO) {
        this.activity = activity;
        this.categoryDAO = categoryDAO;
        this.categoriaParaEditar = null;
        this.corSelecionadaHex = 0xFFFFFFFF;

        builderDialog();
    }

    // Construtor 2: Usado para EDITAR uma categoria existente
    public NewCategoryDialog(Activity activity, CategoryDAO categoryDAO, Category categoria) {
        this.activity = activity;
        this.categoryDAO = categoryDAO;
        this.categoriaParaEditar = categoria;
        builderDialog();
    }


    private void builderDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);

        // Infla o layout do cadastro de nova categoria
        View view = LayoutInflater.from(activity).inflate(R.layout.dialog_new_category, null);
        builder.setView(view);

        // INICIALIZAÇÃO DOS COMPONENTES
        EditText editNomeCategoria = view.findViewById(R.id.editNomeCategoria);
        EditText editDescricao = view.findViewById(R.id.editDescricao);
        LinearLayout layoutMudarCor = view.findViewById(R.id.layoutMudarCor);
        View viewCorSelecionada = view.findViewById(R.id.viewCorSelecionada);
        AppCompatButton buttonCancelar = view.findViewById(R.id.buttonCancelar);
        AppCompatButton buttonSalvar = view.findViewById(R.id.buttonSalvar);

        // SE FOR EDIÇÃO: Preenche a tela com os dados antigos salvos no Room
        if (categoriaParaEditar != null) {
            // Preenche os campos
            editNomeCategoria.setText(categoriaParaEditar.getNome());
            editDescricao.setText(categoriaParaEditar.getDescricao());
            corSelecionadaHex = categoriaParaEditar.getCorHex();
            if (viewCorSelecionada.getBackground() != null) {
                viewCorSelecionada.getBackground().setTint(corSelecionadaHex);
            }

            // 🟢 MODIFICA O BOTÃO CANCELAR PARA VIRAR EXCLUIR
            buttonCancelar.setText("Excluir");
            buttonCancelar.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#FF3B30"))); // Vermelho Alerta
            buttonCancelar.setTextColor(Color.WHITE);

            // AÇÃO DO BOTÃO EXCLUIR
            buttonCancelar.setOnClickListener(v -> {
                new Thread(() -> {
                    categoryDAO.deletar(categoriaParaEditar);
                    activity.runOnUiThread(() -> {
                        Toast.makeText(activity, "Categoria excluída!", Toast.LENGTH_SHORT).show();
                        dismiss();
                    });
                }).start();
            });

        } else {
            // MODO CADASTRO NORMAL: Botão apenas fecha a tela
            buttonCancelar.setText("Cancelar");
            buttonCancelar.setOnClickListener(v -> dismiss());
        }

        // CLIQUE ABRE O SELETOR DE CORES
        layoutMudarCor.setOnClickListener(v -> {
            AmbilWarnaDialog colorPicker = new AmbilWarnaDialog(
                    activity,
                    corSelecionadaHex,
                    false,
                    new AmbilWarnaDialog.OnAmbilWarnaListener() {
                        @Override
                        public void onCancel(AmbilWarnaDialog dialog) {}

                        @Override
                        public void onOk(AmbilWarnaDialog dialog, int color) {
                            corSelecionadaHex = color;
                            viewCorSelecionada.getBackground().setTint(corSelecionadaHex);
                        }
                    }
            );
            colorPicker.show();
        });


        // BOTÃO SALVAR
        buttonSalvar.setOnClickListener(v -> {
                    String nome = editNomeCategoria.getText().toString().trim();
                    String descricao = editDescricao.getText().toString().trim();

                    if (nome.isEmpty()) {
                        editNomeCategoria.setError("O nome é obrigatório!");
                        return;
                    }

            // Copia o valor atual para uma variável local fixa
            int corFinal = this.corSelecionadaHex;

            new Thread(() -> {
                if (categoriaParaEditar == null) {
                    // Modo cadastro
                    Category novaCategoria = new Category(0, nome, descricao, corFinal);
                    categoryDAO.inserir(novaCategoria);
                } else {
                    // Modo edição: Mantém o ID antigo do banco para substituir o registro certo!
                    Category categoriaAtualizada = new Category(categoriaParaEditar.getId(), nome, descricao, corFinal);
                    categoryDAO.inserir(categoriaAtualizada);
                }

                activity.runOnUiThread(() -> {
                    Toast.makeText(activity, "Categoria " + nome + " salva!", Toast.LENGTH_SHORT).show();
                    dismiss();
                });
            }).start();
        });

        alertDialog = builder.create();
    }

    public void exibir() {
        if (alertDialog != null && !alertDialog.isShowing()) {
            alertDialog.show();
        }
    }

    public void dismiss() {
        if (alertDialog != null && alertDialog.isShowing()) {
            alertDialog.dismiss();
        }
    }
}