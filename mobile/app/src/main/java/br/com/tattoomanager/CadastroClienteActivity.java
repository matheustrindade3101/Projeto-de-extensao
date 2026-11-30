
package br.com.tattoomanager;

import android.os.Bundle;
import android.database.sqlite.SQLiteException;
import android.widget.TextView;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import br.com.tattoomanager.data.AppDatabase;
import br.com.tattoomanager.data.Cliente;
import br.com.tattoomanager.data.ClienteDao;

public class CadastroClienteActivity extends AppCompatActivity {

    static final String EXTRA_CLIENTE_ID = "cliente_id";
    private long clienteId;
    private Button botaoSalvar;
    private boolean clienteCarregado;
    private ClienteDao clienteDao;

    // Campos do formulário
    private EditText campoNome;
    private EditText campoTelefone;
    private EditText campoEmail;
    private EditText campoNascimento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Abrir o layout do cadastro
        setContentView(R.layout.activity_cadastro_cliente);

        // Conectar os campos do XML ao Java
        campoNome = findViewById(R.id.campoNome);
        campoTelefone = findViewById(R.id.campoTelefone);
        campoEmail = findViewById(R.id.campoEmail);
        campoNascimento = findViewById(R.id.campoNascimento);

        // Conectar os botões
        Button botaoVoltar = findViewById(R.id.botaoVoltar);
        botaoSalvar = findViewById(R.id.botaoSalvar);
        clienteDao = AppDatabase.getInstance(this).clienteDao();
        clienteId = getIntent().getLongExtra(EXTRA_CLIENTE_ID, 0);
        if (clienteId != 0) {
            ((TextView) findViewById(R.id.tituloCadastroCliente)).setText(R.string.editar_cliente);
            clienteCarregado = savedInstanceState != null && savedInstanceState.getBoolean("clienteCarregado");
            if (!clienteCarregado) {
                carregarCliente();
            }
        }

        // Botão Voltar
        botaoVoltar.setOnClickListener(v -> {
            finish();
        });

        // Botão Salvar
        botaoSalvar.setOnClickListener(v -> {
            salvarCliente();
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("clienteCarregado", clienteCarregado);
    }

    private void carregarCliente() {
        botaoSalvar.setEnabled(false);
        AppDatabase.databaseExecutor.execute(() -> {
            try {
                Cliente cliente = clienteDao.buscarPorId(clienteId);
                runOnUiThread(() -> {
                    if (cliente == null) {
                        Toast.makeText(this, R.string.cliente_nao_encontrado,
                                Toast.LENGTH_LONG).show();
                        finish();
                        return;
                    }
                    campoNome.setText(cliente.getNome());
                    campoTelefone.setText(cliente.getTelefone());
                    campoEmail.setText(cliente.getEmail());
                    campoNascimento.setText(cliente.getDataNascimento());
                    clienteCarregado = true;
                    botaoSalvar.setEnabled(true);
                });
            } catch (SQLiteException erro) {
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.erro_lista_clientes, Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        });
    }

    private void salvarCliente() {

        // Pegar os dados digitados
        String nome = campoNome.getText().toString().trim();
        String telefone = campoTelefone.getText().toString().trim();
        String email = campoEmail.getText().toString().trim();
        String nascimento = campoNascimento.getText().toString().trim();

        boolean valido = true;

        // Limpar erros anteriores
        campoNome.setError(null);
        campoTelefone.setError(null);
        campoEmail.setError(null);
        campoNascimento.setError(null);

        // Validar nome
        if (nome.isEmpty()) {
            campoNome.setError("Informe o nome");
            valido = false;
        }

        // Validar telefone
        if (telefone.isEmpty()) {
            campoTelefone.setError("Informe o telefone");
            valido = false;
        } else if (telefone.replaceAll("\\D", "").length() < 10) {
            campoTelefone.setError("Telefone inválido");
            valido = false;
        }

        // Validar e-mail
        if (email.isEmpty()) {
            campoEmail.setError("Informe o e-mail");
            valido = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            campoEmail.setError("E-mail inválido");
            valido = false;
        }

        // Validar data de nascimento
        if (nascimento.isEmpty()) {
            campoNascimento.setError("Informe a data de nascimento");
            valido = false;
        } else if (!dataValida(nascimento)) {
            campoNascimento.setError("Use uma data válida: DD/MM/AAAA");
            valido = false;
        }

        if (!valido) {
            return;
        }

        botaoSalvar.setEnabled(false);
        AppDatabase.databaseExecutor.execute(() -> {
            int mensagem;
            boolean salvo;
            try {
                if (clienteId == 0) {
                    salvo = clienteDao.inserir(new Cliente(nome, telefone, email, nascimento, true)) > 0;
                    mensagem = salvo ? R.string.client_saved_success : R.string.erro_salvar_cliente;
                } else {
                    salvo = clienteDao.alterarDados(clienteId, nome, telefone, email, nascimento) == 1;
                    mensagem = salvo ? R.string.cliente_atualizado : R.string.cliente_nao_encontrado;
                }
            } catch (SQLiteException erro) {
                salvo = false;
                mensagem = R.string.erro_salvar_cliente;
            }
            boolean finalizar = salvo;
            int feedback = mensagem;
            runOnUiThread(() -> {
                Toast.makeText(this, feedback, Toast.LENGTH_SHORT).show();
                if (finalizar) {
                    finish();
                } else {
                    botaoSalvar.setEnabled(true);
                }
            });
        });
    }

    // Verificar se a data de nascimento é válida
    private boolean dataValida(String texto) {

        SimpleDateFormat formato = new SimpleDateFormat(
            "dd/MM/yyyy", Locale.getDefault()
        );

        formato.setLenient(false);

        ParsePosition posicao = new ParsePosition(0);
        Date data = formato.parse(texto, posicao);

        return data != null
                && posicao.getIndex() == texto.length()
                && !data.after(new Date());
    }
}
