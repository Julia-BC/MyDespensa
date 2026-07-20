package com.example.mydespensa;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface CardapioDAO {

    // =========================
    // CREATE
    // =========================
    @Insert
    void inserir(Cardapio cardapio);


    // =========================
    // READ
    // =========================


    // Busca um vinculo entre a receita e o dia da semana para poder retirar da lista do dia
    @Query("SELECT * FROM table_cardapio WHERE diaSemana = :dia AND receitaId = :receitaId LIMIT 1")
    Cardapio buscarVinculo(String dia, int receitaId);


    // =========================
    // DELETE
    // =========================

    @Delete
    void removerDoCardapio(Cardapio cardapio);

}
