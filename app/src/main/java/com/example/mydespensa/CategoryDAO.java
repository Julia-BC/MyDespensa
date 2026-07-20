package com.example.mydespensa;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CategoryDAO {

    // =========================
    // CREATE
    // =========================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void inserir(Category category);

    // =========================
    // READ
    // =========================

    //Lista todas as categorias
    @Query("SELECT * FROM categories")
    List<Category> listarTodas();

    @Query("SELECT * FROM categories WHERE id = :id")
    Category buscarPorId(int id);

    // =========================
    // UPDATE
    // =========================

    @Update
    void atualizar(Category category);

    // =========================
    // DELETE
    // =========================

    @Delete
    void deletar(Category category);

    // Deleta por ID
    @Query("DELETE FROM items WHERE id = :id")
    void deletarPorId(int id);

    // Remove todos os itens
    @Query("DELETE FROM items")
    void deletarTodos();
}
