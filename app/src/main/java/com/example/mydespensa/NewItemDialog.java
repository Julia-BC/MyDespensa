package com.example.mydespensa;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import java.util.List;

public class NewItemDialog {

    private final AppCompatActivity activity;
    private final ItemDAO itemDAO;
    private int idCategoriaSelecionada = 1;

    // MODO EDIÇÃO
    private Item itemParaEditar = null;
    private boolean modoEdicao = false;

    public NewItemDialog(AppCompatActivity activity, ItemDAO itemDAO) {
        this.activity = activity;
        this.itemDAO = itemDAO;
    }

    public NewItemDialog(AppCompatActivity activity, ItemDAO itemDAO, Item item) {
        this.activity = activity;
        this.itemDAO = itemDAO;
        this.itemParaEditar = item;
        this.modoEdicao = true;
        this.idCategoriaSelecionada = item.getCategoryId();
    }

    public void abrir() {
        // INFLA A VIEW DO LAYOUT CUSTOMIZADO
        View view = activity.getLayoutInflater().inflate(R.layout.dialog_new_item, null);

        // MAPEIA OS COMPONENTES
        EditText editNome = view.findViewById(R.id.editNome);
        EditText editQuantidade = view.findViewById(R.id.editQuantidade);
        EditText editValidade = view.findViewById(R.id.editValidade);
        aplicarMascaraData(editValidade);
        ImageView btnExcluir = view.findViewById(R.id.btnExcluir);

        ImageView btnDiminuir = view.findViewById(R.id.btnDiminuir);
        ImageView btnAumentar = view.findViewById(R.id.btnAumentar);
        RelativeLayout layoutCategoria = view.findViewById(R.id.layoutCategoria);
        TextView textCategoria = view.findViewById(R.id.textCategoria);
        AppCompatButton buttonCancelar = view.findViewById(R.id.buttonCancelar);
        AppCompatButton buttonSalvar = view.findViewById(R.id.buttonSalvar);

        // Se NÃO for modo edição, força o reset total para o padrão!
        if (!modoEdicao) {
            this.idCategoriaSelecionada = 0;
        }

        // SE FOR MODO EDIÇÃO: Preenche os dados salvos e exibe a lixeira
        if (modoEdicao && itemParaEditar != null) {
            editNome.setText(itemParaEditar.getNome());
            editQuantidade.setText(String.valueOf(itemParaEditar.getQuantidade()));
            editValidade.setText(itemParaEditar.getValidade());

            if (btnExcluir != null) {
                btnExcluir.setVisibility(View.VISIBLE);
            }
            buttonCancelar.setText("Excluir");
            buttonSalvar.setText("Atualizar");

            // Busca o nome da categoria no banco para preencher o campo de texto
            AppDatabase db = AppDatabase.getInstance(activity);
            new Thread(() -> {
                Category cat = db.categoryDAO().buscarPorId(itemParaEditar.getCategoryId());
                if (cat != null) {
                    activity.runOnUiThread(() -> textCategoria.setText(cat.getNome()));
                }
            }).start();
        }

        // CRIA O ALERTDIALOG PRINCIPAL
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(view)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // PROGRAMAÇÃO DAS SETAS DE QUANTIDADE
        if (btnDiminuir != null && btnAumentar != null) {
            btnDiminuir.setOnClickListener(v -> {
                String atual = editQuantidade.getText().toString();
                int qtd = atual.isEmpty() ? 0 : Integer.parseInt(atual);
                if (qtd > 0) editQuantidade.setText(String.valueOf(qtd - 1));
            });

            btnAumentar.setOnClickListener(v -> {
                String atual = editQuantidade.getText().toString();
                int qtd = atual.isEmpty() ? 0 : Integer.parseInt(atual);
                editQuantidade.setText(String.valueOf(qtd + 1));
            });
        }

        // CORREÇÃO: Apenas um clique mapeado de forma limpa
        layoutCategoria.setOnClickListener(v -> abrirSeletorDeCategorias(textCategoria));

        // AÇÃO DO BOTÃO CANCELAR / EXCLUIR
        buttonCancelar.setOnClickListener(v -> {
            if (modoEdicao) {
                new AlertDialog.Builder(activity)
                        .setTitle("Excluir Item")
                        .setMessage("Tem certeza que deseja apagar " + itemParaEditar.getNome() + "?")
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Excluir", (d, w) -> {
                            new Thread(() -> {
                                itemDAO.deletar(itemParaEditar);
                                activity.runOnUiThread(() -> {
                                    Toast.makeText(activity, "Item excluído!", Toast.LENGTH_SHORT).show();
                                    notificarFragmentoAtual();
                                    dialog.dismiss();
                                });
                            }).start();
                        }).show();
            } else {
                dialog.dismiss();
            }
        });

        // AÇÃO DO BOTÃO SALVAR
        buttonSalvar.setOnClickListener(v -> {
            final String nome = editNome.getText().toString().trim();
            final String validade = editValidade.getText().toString().trim();
            String quantidadeTexto = editQuantidade.getText().toString().trim();

            if (nome.isEmpty()) {
                editNome.setError("O nome do item é obrigatório!");
                return;
            }

            final int quantidade = quantidadeTexto.isEmpty() ? 0 : Integer.parseInt(quantidadeTexto);

            if (modoEdicao) {
                itemParaEditar.setNome(nome);
                itemParaEditar.setQuantidade(quantidade);
                itemParaEditar.setValidade(validade);
                itemParaEditar.setCategoryId(idCategoriaSelecionada);

                new Thread(() -> {
                    itemDAO.atualizar(itemParaEditar);
                    activity.runOnUiThread(() -> {
                        Toast.makeText(activity, "Item atualizado com sucesso!", Toast.LENGTH_SHORT).show();
                        notificarFragmentoAtual();
                        dialog.dismiss();
                    });
                }).start();

            } else {
                if (quantidade == 1) {
                    // CHAMA O POP-UP DE AVISO
                    View viewAviso = activity.getLayoutInflater().inflate(R.layout.dialog_aviso_add_list, null);

                    TextView textAviso = viewAviso.findViewById(R.id.textAviso);
                    textAviso.setText("O " + nome + " está com apenas 1 unidade.");

                    AlertDialog dialogAviso = new AlertDialog.Builder(activity)
                            .setView(viewAviso)
                            .create();

                    if (dialogAviso.getWindow() != null) {
                        dialogAviso.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                    }

                    viewAviso.findViewById(R.id.buttonNao).setOnClickListener(vNao -> {
                        salvarNoBancoDeDados(nome, quantidade, validade);
                        dialogAviso.dismiss();
                        dialog.dismiss();
                        notificarFragmentoAtual();
                    });

                    viewAviso.findViewById(R.id.buttonSim).setOnClickListener(vSim -> {
                        // Adiciona o item na lista de compras
                        salvarNoBancoDeDados(nome, quantidade, validade);
                        adicionarNaListaDeCompras(nome);

                        Toast.makeText(activity, "Adicionado à lista de compras!", Toast.LENGTH_SHORT).show();

                        // Fecha os pop-ups
                        dialogAviso.dismiss();
                        dialog.dismiss();

                        // Espera um milissegundo para o banco salvar e força a atualização de quem estiver aberto
                        view.postDelayed(() -> {
                            if (activity instanceof MainActivity) {
                                androidx.fragment.app.Fragment fragmentAtual =
                                        ((MainActivity) activity).getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);

                                // Se a Home estiver aberta, atualiza ela
                                if (fragmentAtual instanceof HomeFragment) {
                                    ((HomeFragment) fragmentAtual).carregarItens("");
                                }
                                // Se a Lista de compras estiver ativa, aciona o carregamento forçado do banco
                                else if (fragmentAtual instanceof ListaComprasFragment) {
                                    ((ListaComprasFragment) fragmentAtual).carregarItensDaLista("");
                                }
                            }
                        }, 250);
                    });

                    dialogAviso.show();

                } else {
                    salvarNoBancoDeDados(nome, quantidade, validade);
                    Toast.makeText(activity, nome + " adicionado com sucesso!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    notificarFragmentoAtual();
                }
            }
        });

        dialog.show();
    }

    // Atualiza de forma inteligente qualquer tela que esteja aberta por baixo do Pop-up
    private void notificarFragmentoAtual() {
        if (activity instanceof MainActivity) {
            // Pega todos os fragmentos que a MainActivity já criou e guardou na memória
            List<androidx.fragment.app.Fragment> todosFragments =
                    ((MainActivity) activity).getSupportFragmentManager().getFragments();

            // Avisa TODO MUNDO que o banco mudou!
            for (androidx.fragment.app.Fragment frag : todosFragments) {
                if (frag instanceof HomeFragment && frag.isAdded()) {
                    ((HomeFragment) frag).carregarItens("");
                }
                if (frag instanceof ListaComprasFragment && frag.isAdded()) {
                    ((ListaComprasFragment) frag).carregarItensDaLista("");
                }
            }
        }
    }

    private void abrirSeletorDeCategorias(TextView textCategoria) {
        AppDatabase db = AppDatabase.getInstance(activity);
        new Thread(() -> {
            final List<Category> listaCategorias = db.categoryDAO().listarTodas();

            if (listaCategorias.isEmpty()) {
                activity.runOnUiThread(() -> Toast.makeText(activity, "Nenhuma categoria cadastrada!", Toast.LENGTH_SHORT).show());
                return;
            }

            final CharSequence[] nomesCategorias = new CharSequence[listaCategorias.size()];
            for (int i = 0; i < listaCategorias.size(); i++) {
                nomesCategorias[i] = listaCategorias.get(i).getNome();
            }

            activity.runOnUiThread(() -> {
                new AlertDialog.Builder(activity)
                        .setTitle("Selecione uma Categoria")
                        .setItems(nomesCategorias, (dialogInterface, index) -> {
                            Category categoriaEscolhida = listaCategorias.get(index);
                            this.idCategoriaSelecionada = categoriaEscolhida.getId();
                            textCategoria.setText(categoriaEscolhida.getNome());
                            textCategoria.setTextColor(activity.getResources().getColor(R.color.White));
                        })
                        .show();
            });
        }).start();
    }

    private void adicionarNaListaDeCompras(String nome) {
        AppDatabase db = AppDatabase.getInstance(activity);
        ItemCompraDAO itemCompraDAO = db.itemCompraDAO();

        if (itemCompraDAO != null) {
            new Thread(() -> {
                ItemCompra novoItem = new ItemCompra(nome, false);

                // 🟢 Captura o ID sequencial que o SQLite gerou na tabela
                long idGeradoDoBanco = itemCompraDAO.inserir(novoItem);

                // Imprime no painel do Logcat para podermos auditar
                android.util.Log.d("MEU_APP", "==============================");
                android.util.Log.d("MEU_APP", "ITEM ENVIADO: " + nome);
                android.util.Log.d("MEU_APP", "ID GERADO PELO ROOM: " + idGeradoDoBanco);
                android.util.Log.d("MEU_APP", "==============================");
            }).start();
        }
    }

    private void salvarNoBancoDeDados(String nome, int quantidade, String validade) {
        Item novoItem = new Item(idCategoriaSelecionada, nome, quantidade, validade);
        new Thread(() -> itemDAO.inserir(novoItem)).start();
    }

    private void aplicarMascaraData(final EditText editText) {
        editText.addTextChangedListener(new android.text.TextWatcher() {
            private String atual = "";
            private final java.util.Calendar cal = java.util.Calendar.getInstance();

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().equals(atual)) return;

                String limpo = s.toString().replaceAll("[^\\d]", "");
                String armazenado = atual.replaceAll("[^\\d]", "");

                int sel = limpo.length();
                for (int i = 2; i <= sel && i <= 6; i += 2) { sel++; }
                if (limpo.equals(armazenado)) sel--;

                if (limpo.length() < 8) {
                    String mask = "DDMMYYYY";
                    limpo = limpo + mask.substring(limpo.length());
                } else {
                    int dia = Integer.parseInt(limpo.substring(0, 2));
                    int mes = Integer.parseInt(limpo.substring(2, 4));
                    int ano = Integer.parseInt(limpo.substring(4, 8));

                    mes = mes < 1 ? 1 : Math.min(mes, 12);
                    cal.set(java.util.Calendar.MONTH, mes - 1);
                    ano = (ano < 1900) ? 1900 : Math.min(ano, 2100);
                    cal.set(java.util.Calendar.YEAR, ano);

                    dia = Math.min(dia, cal.getActualMaximum(java.util.Calendar.DATE));
                    limpo = String.format(java.util.Locale.US, "%02d%02d%02d", dia, mes, ano);
                }

                limpo = String.format("%s/%s/%s", limpo.substring(0, 2), limpo.substring(2, 4), limpo.substring(4, 8));

                atual = limpo;
                editText.setText(atual);
                editText.setSelection(Math.min(sel, atual.length()));
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }
}