package com.example.mydespensa;

import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class NewReceitaDialog {

    private final AppCompatActivity activity;
    private final ReceitaDAO receitaDAO;
    private final LivroReceitaFragment fragment;

    private Receita receitaParaEditar = null;
    private boolean modoEdicao = false;

    // Construtor 1: Modo Cadastro
    public NewReceitaDialog(AppCompatActivity activity, ReceitaDAO receitaDAO, LivroReceitaFragment fragment) {
        this.activity = activity;
        this.receitaDAO = receitaDAO;
        this.fragment = fragment;
    }

    // Construtor 2: Modo Edição
    public NewReceitaDialog(AppCompatActivity activity, ReceitaDAO receitaDAO, Receita receita, LivroReceitaFragment fragment) {
        this.activity = activity;
        this.receitaDAO = receitaDAO;
        this.receitaParaEditar = receita;
        this.fragment = fragment;
        this.modoEdicao = true;
    }

    public void abrir() {
        View view = activity.getLayoutInflater().inflate(R.layout.dialog_new_receita, null);

        // Mapeia os componentes do layout
        EditText editNomeReceita = view.findViewById(R.id.editNomeReceita);
        EditText editIngredientes = view.findViewById(R.id.editIngredientes);
        EditText editModoPreparo = view.findViewById(R.id.editModoPreparo);
        AppCompatButton buttonCancelar = view.findViewById(R.id.buttonCancelar);
        AppCompatButton buttonSalvar = view.findViewById(R.id.buttonSalvar);

        // Se for Modo Edição, preenche os campos e altera os textos
        if (modoEdicao && receitaParaEditar != null) {
            editNomeReceita.setText(receitaParaEditar.getNome());
            editIngredientes.setText(receitaParaEditar.getIngredientes());
            editModoPreparo.setText(receitaParaEditar.getModoPreparo());
            buttonCancelar.setText("Excluir");
            buttonSalvar.setText("Atualizar");
        }

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(view)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Botão Cancelar / Excluir
        buttonCancelar.setOnClickListener(v -> {
            if (modoEdicao) {
                new AlertDialog.Builder(activity)
                        .setTitle("Excluir Receita")
                        .setMessage("Deseja apagar a receita de " + receitaParaEditar.getNome() + "?")
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Excluir", (d, w) -> {
                            new Thread(() -> {
                                receitaDAO.deletar(receitaParaEditar);
                                activity.runOnUiThread(() -> {
                                    Toast.makeText(activity, "Receita excluída!", Toast.LENGTH_SHORT).show();
                                    fragment.carregarReceitasdoBanco("");
                                    dialog.dismiss();
                                });
                            }).start();
                        }).show();
            } else {
                dialog.dismiss();
            }
        });

        // Botão Salvar / Atualizar
        buttonSalvar.setOnClickListener(v -> {
            String nome = editNomeReceita.getText().toString().trim();

            if (nome.isEmpty()) {
                editNomeReceita.setError("O nome da receita é obrigatório!");
                return;
            }

            String ingredientes = editIngredientes.getText().toString().trim();
            String modoPreparo = editModoPreparo.getText().toString().trim();

            if (modoEdicao) {
                receitaParaEditar.setNome(nome);
                receitaParaEditar.setIngredientes(ingredientes);
                receitaParaEditar.setModoPreparo(modoPreparo);

                new Thread(() -> {
                    receitaDAO.atualizar(receitaParaEditar);
                    activity.runOnUiThread(() -> {
                        Toast.makeText(activity, "Receita atualizada!", Toast.LENGTH_SHORT).show();
                        fragment.carregarReceitasdoBanco("");
                        dialog.dismiss();
                    });
                }).start();
            } else {
                final String finalIngredientes = ingredientes;
                final String finalModoPreparo = modoPreparo;

                new Thread(() -> {
                    Receita novaReceita = new Receita(nome, finalIngredientes, finalModoPreparo);
                    receitaDAO.inserir(novaReceita);
                    activity.runOnUiThread(() -> {
                        Toast.makeText(activity, "Receita salva com sucesso!", Toast.LENGTH_SHORT).show();
                        fragment.carregarReceitasdoBanco("");
                        dialog.dismiss();
                    });
                }).start();
            }
        });

        dialog.show();
    }
}