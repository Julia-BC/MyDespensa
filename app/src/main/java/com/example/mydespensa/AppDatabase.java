package com.example.mydespensa;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(
        entities = {
                Item.class,
                Category.class,
                ItemCompra.class,
                Receita.class,
                Cardapio.class
        },
        version = 6,
        exportSchema = false
        )

public abstract class AppDatabase extends RoomDatabase {

        // DAO dos itens
        public abstract ItemDAO itemDAO();

        // DAO das categorias
        public abstract CategoryDAO categoryDAO();

        //DAO da lista de compras
        public abstract ItemCompraDAO itemCompraDAO();

        //DAO das receitas
        public abstract ReceitaDAO receitaDAO();

        //DAO do cardápio
        public abstract CardapioDAO cardapioDAO();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(final android.content.Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = androidx.room.Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "mydespensa_database"
                    )
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
