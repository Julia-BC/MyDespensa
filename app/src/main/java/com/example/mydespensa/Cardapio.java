package com.example.mydespensa;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "table_cardapio")
public class Cardapio {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String diaSemana;
    private int receitaId;

    public Cardapio(String diaSemana, int receitaId) {
        this.diaSemana = diaSemana;
        this.receitaId = receitaId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(String diaSemana) {
        this.diaSemana = diaSemana;
    }

    public int getReceitaId() {
        return receitaId;
    }

    public void setReceitaId(int receitaId) {
        this.receitaId = receitaId;
    }
}
