package com.example.mydespensa;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "itens_compra")
public class ItemCompra {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String nome;
    private boolean comprado;

    public ItemCompra(String nome, boolean comprado) {
        this.nome = nome;
        this.comprado = comprado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public boolean getComprado() {
        return comprado;
    }
    public void setComprado(boolean comprado) {
        this.comprado = comprado;
    }
}
