package com.example.mydespensa;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ReceitaDAO {

    @Insert
    void inserir(Receita receita);

    @Query("SELECT * FROM receitas ORDER BY nome ASC")
    List<Receita> listarTodas();

    // Pesquisa de receitas por nome (usada na barra superior)
    @Query("SELECT * FROM receitas WHERE nome LIKE '%' || :texto || '%' ORDER BY nome ASC")
    List<Receita> pesquisarPorNome(String texto);

    // Lista de receitas do dia
    @Query("SELECT receitas.* FROM receitas " +
            "INNER JOIN table_cardapio ON receitas.id = table_cardapio.receitaId " +
            "WHERE table_cardapio.diaSemana = :dia")
    List<Receita> listarReceitasDoDia(String dia);

    @Update
    void atualizar(Receita receita);

    @Delete
    void deletar(Receita receita);
}
