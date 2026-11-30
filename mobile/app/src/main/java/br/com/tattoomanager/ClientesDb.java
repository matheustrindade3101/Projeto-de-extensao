package br.com.tattoomanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

final class ClientesDb extends SQLiteOpenHelper {
    private static final String TABELA = "clientes";
    private static final String[] COLUNAS = {"_id", "nome", "telefone", "email", "nascimento", "ativo"};

    static final class Cliente {
        final long id;
        final String nome;
        final String telefone;
        final String email;
        final String nascimento;
        final boolean ativo;

        Cliente(Cursor cursor) {
            id = cursor.getLong(0);
            nome = cursor.getString(1);
            telefone = cursor.getString(2);
            email = cursor.getString(3);
            nascimento = cursor.getString(4);
            ativo = cursor.getInt(5) == 1;
        }
    }

    ClientesDb(Context context) {
        super(context, "tattoo_manager.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE clientes (_id INTEGER PRIMARY KEY, nome TEXT NOT NULL,"
                + " telefone TEXT NOT NULL, email TEXT NOT NULL, nascimento TEXT NOT NULL,"
                + " ativo INTEGER NOT NULL DEFAULT 1 CHECK (ativo IN (0, 1)))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int anterior, int atual) {
        throw new IllegalStateException("Migração do banco indisponível");
    }

    List<Cliente> listar() {
        List<Cliente> clientes = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(TABELA, COLUNAS,
                null, null, null, null, "nome COLLATE NOCASE, _id")) {
            while (cursor.moveToNext()) {
                clientes.add(new Cliente(cursor));
            }
        }
        return clientes;
    }

    Cliente buscar(long id) {
        try (Cursor cursor = getReadableDatabase().query(TABELA, COLUNAS,
                "_id = ?", new String[]{Long.toString(id)}, null, null, null)) {
            return cursor.moveToFirst() ? new Cliente(cursor) : null;
        }
    }

    boolean salvar(long id, String nome, String telefone, String email, String nascimento) {
        ContentValues valores = new ContentValues();
        valores.put("nome", nome);
        valores.put("telefone", telefone);
        valores.put("email", email);
        valores.put("nascimento", nascimento);
        SQLiteDatabase db = getWritableDatabase();
        if (id == 0) {
            return db.insertOrThrow(TABELA, null, valores) != -1;
        }
        return db.update(TABELA, valores, "_id = ?", new String[]{Long.toString(id)}) == 1;
    }

    void desativar(long id) {
        ContentValues valores = new ContentValues();
        valores.put("ativo", 0);
        getWritableDatabase().update(TABELA, valores, "_id = ? AND ativo = 1",
                new String[]{Long.toString(id)});
    }
}
