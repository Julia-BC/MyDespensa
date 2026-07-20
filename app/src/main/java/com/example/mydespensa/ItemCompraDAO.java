package com.example.mydespensa;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ItemCompraDAO {

    //REPRESETAÇÃO DO BANCO DE DADOS -> ITENS COMPRA

    // =========================
    // CREATE
    // =========================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long inserir(ItemCompra item);

    // =========================
    // READ
    // =========================

    @Query("SELECT * FROM itens_compra ORDER BY comprado ASC, nome ASC")
    List<ItemCompra> listarTodos();

    // =========================
    // SEARCH
    // =========================

    // Pesquisa apenas por nome
    @Query(
            "SELECT * FROM itens_compra " +
                    "WHERE nome LIKE '%' || :texto || '%'"
    )
    List<ItemCompra > pesquisarPorNome(String texto);


    // =========================
    // UPDATE
    // =========================

    @Update
    void atualizar(ItemCompra item);

    //MARCA / DESMARCA CHECKLIST
    @Query("UPDATE itens_compra SET comprado = :status WHERE id = :id")
    void atualizarStatusComprado(int id, boolean status);

    // =========================
    // DELETE
    // =========================

    @Delete
    void deletar(ItemCompra item);

    @Query("DELETE FROM itens_compra")
    void deletarTodos();

}
