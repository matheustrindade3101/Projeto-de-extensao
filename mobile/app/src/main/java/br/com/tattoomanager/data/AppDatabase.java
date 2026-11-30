package br.com.tattoomanager.data;

import android.content.Context;
import android.database.Cursor;

import androidx.annotation.NonNull;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {Cliente.class},
        version = 2,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "tattoo_manager.db";
    private static volatile AppDatabase instance;

    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            // The SQLite prototype used the same file with different column names.
            boolean legacySchema = false;
            try (Cursor columns = db.query("PRAGMA table_info(clientes)")) {
                int name = columns.getColumnIndexOrThrow("name");
                while (columns.moveToNext()) {
                    if ("_id".equals(columns.getString(name))) {
                        legacySchema = true;
                        break;
                    }
                }
            }
            if (!legacySchema) {
                return;
            }

            db.execSQL("CREATE TABLE clientes_room (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
                    + " nome TEXT, telefone TEXT, email TEXT, dataNascimento TEXT, ativo INTEGER NOT NULL)");
            db.execSQL("INSERT INTO clientes_room (id, nome, telefone, email, dataNascimento, ativo)"
                    + " SELECT _id, nome, telefone, email, nascimento, ativo FROM clientes");
            db.execSQL("DROP TABLE clientes");
            db.execSQL("ALTER TABLE clientes_room RENAME TO clientes");
        }
    };

    public static final ExecutorService databaseExecutor =
            Executors.newSingleThreadExecutor();

    public abstract ClienteDao clienteDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME
                            )
                            .addMigrations(MIGRATION_1_2)
                            .build();
                }
            }
        }

        return instance;
    }
}
