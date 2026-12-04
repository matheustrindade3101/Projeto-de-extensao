package br.com.tattoomanager.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ClienteDao {

    @Insert
    long inserir(Cliente cliente);

    @Update
    int atualizar(Cliente cliente);

    @Query("SELECT * FROM clientes ORDER BY nome COLLATE NOCASE")
    List<Cliente> listarTodos();

    @Query("SELECT COUNT(*) FROM clientes")
    int contarTodos();

    @Query("SELECT * FROM clientes WHERE id = :clienteId LIMIT 1")
    Cliente buscarPorId(long clienteId);
    @Query("UPDATE clientes SET nome = :nome, telefone = :telefone, email = :email, "
            + "dataNascimento = :nascimento WHERE id = :id")
    int alterarDados(long id, String nome, String telefone, String email, String nascimento);

    @Query("UPDATE clientes SET ativo = 0 WHERE id = :id AND ativo = 1")
    int desativar(long id);

    @Query("DELETE FROM clientes WHERE id = :id AND ativo = 0")
    int excluirInativo(long id);
}
