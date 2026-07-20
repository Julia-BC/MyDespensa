package com.example.mydespensa;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ItemDAO {

    //REPRESETAÇÃO DO BANCO DE DADOS -> ITENS

    // =========================
    // CREATE
    // =========================

    @Insert
    void inserir(Item item);

    // =========================
    // READ
    // =========================

    // Lista todos os itens
    @Query("SELECT * FROM items")
    List<Item> listarTodos();

    // Busca item por ID
    @Query("SELECT * FROM items WHERE id = :id")
    Item buscarPorId(int id);

    // Lista itens por categoria
    @Query("SELECT * FROM items WHERE categoryId = :categoriaId")
    List<Item> listarPorCategoria(int categoriaId);

    // Ordenação por validade
    @Query("SELECT * FROM items ORDER BY validade ASC")
    List<Item> listarPorValidade();

    // Ordenação por nome
    @Query("SELECT * FROM items ORDER BY nome ASC")
    List<Item> listarPorNome();

    // Ordenação por quantidade
    @Query("SELECT * FROM items ORDER BY quantidade ASC")
    List<Item> listarPorQuantidade();

    // =========================
    // SEARCH
    // =========================

    // Pesquisa global
    @Query(
            "SELECT * FROM items " +
                    "WHERE nome LIKE '%' || :texto || '%' " +
                    "OR validade LIKE '%' || :texto || '%' " +
                    "OR CAST(quantidade AS TEXT) LIKE '%' || :texto || '%'"
    )
    List<Item> pesquisarTudo(String texto);

    // Pesquisa apenas por nome
    @Query(
            "SELECT * FROM items " +
                    "WHERE nome LIKE '%' || :texto || '%'"
    )
    List<Item> pesquisarPorNome(String texto);

    // Pesquisa apenas por validade
    @Query(
            "SELECT * FROM items " +
                    "WHERE validade LIKE '%' || :texto || '%'"
    )
    List<Item> pesquisarPorValidade(String texto);

    // Pesquisa itens para comprar
    @Query("SELECT * FROM items WHERE quantidade = 0 " +
            "AND (nome LIKE '%' || :texto || '%' " +
            "OR CAST(quantidade AS TEXT) LIKE '%' || :texto || '%')")
    List<Item> pesquisarItensCompra(String texto);

    // Pesquisar itens com baixo estoque
    @Query("SELECT * FROM items WHERE quantidade = 0")
    List<Item> listarTodosItensCompra();

    // =========================
    // QUANTIDADE
    // =========================

    // Atualiza a quantidade exata calculada pelo Adapter
    @Query("UPDATE items SET quantidade = :novaQuantidade WHERE id = :itemId")
    void atualizarQuantidade(int itemId, int novaQuantidade);

    // Aumenta quantidade nativamente no banco
    @Query("UPDATE items SET quantidade = quantidade + 1 WHERE id = :itemId")
    void aumentarQuantidade(int itemId);

    // Diminui quantidade nativamente no banco (com trava de segurança)
    @Query("UPDATE items SET quantidade = quantidade - 1 WHERE id = :itemId AND quantidade > 0")
    void diminuirQuantidade(int itemId);

    // =========================
    // ALERTAS
    // =========================

    // Itens com baixo estoque
    @Query(
            "SELECT * FROM items " +
                    "WHERE quantidade <= 1"
    )
    List<Item> listarItensBaixoEstoque();

    // Próximos vencimentos
    @Query(
            "SELECT * FROM items " +
                    "ORDER BY validade ASC " +
                    "LIMIT 5"
    )
    List<Item> proximosVencimentos();

    // Itens vencendo hoje
    @Query(
            "SELECT * FROM items " +
                    "WHERE validade = :data"
    )
    List<Item> itensVencendoHoje(String data);

    // =========================
    // ESTATÍSTICAS
    // =========================

    // Quantidade de itens cadastrados
    @Query("SELECT COUNT(*) FROM items")
    int contarItens();

    // Soma total das quantidades
    @Query("SELECT SUM(quantidade) FROM items")
    int totalProdutos();

    // =========================
    // UPDATE
    // =========================

    @Update
    void atualizar(Item item);

    // =========================
    // DELETE
    // =========================

    @Delete
    void deletar(Item item);

    // Deleta por ID
    @Query("DELETE FROM items WHERE id = :id")
    void deletarPorId(int id);

    // Remove todos os itens
    @Query("DELETE FROM items")
    void deletarTodos();
}