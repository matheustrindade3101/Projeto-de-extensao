package br.com.tattoomanager;

import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowCompat;

import java.util.List;

public class ClientesActivity extends AppCompatActivity {
    private TableLayout tabela;
    private TextView mensagem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_clientes);
        tabela = findViewById(R.id.tabelaClientes);
        mensagem = findViewById(R.id.mensagemClientes);
        findViewById(R.id.botaoVoltarInicio).setOnClickListener(view -> finish());
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);

        findViewById(R.id.botaoNovoCliente).setOnClickListener(view ->
                startActivity(new Intent(this, CadastroClienteActivity.class)));
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int margem = dp(16);
            v.setPadding(barras.left + margem, barras.top + margem,
                    barras.right + margem, barras.bottom + margem);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarTabela();
    }

    private void atualizarTabela() {
        tabela.removeAllViews();
        tabela.setBackground(null);
        mensagem.setVisibility(View.VISIBLE);
        try (ClientesDb banco = new ClientesDb(this)) {
            List<ClientesDb.Cliente> clientes = banco.listar();
            if (clientes.isEmpty()) {
                mensagem.setText(R.string.sem_clientes);
                return;
            }
            mensagem.setText(R.string.dica_tabela_clientes);
            tabela.setBackgroundResource(R.drawable.background_tabela_clientes);
            tabela.setClipToOutline(true);
            TableRow cabecalho = new TableRow(this);
            cabecalho.setBackgroundColor(ContextCompat.getColor(this, R.color.deep_teal));
            for (int coluna : new int[]{R.string.cliente_nome, R.string.cliente_telefone,
                    R.string.cliente_email, R.string.cliente_nascimento,
                    R.string.cliente_situacao, R.string.cliente_acoes}) {
                adicionarCelula(cabecalho, getString(coluna), true);
            }
            tabela.addView(cabecalho);
            for (ClientesDb.Cliente cliente : clientes) {
                adicionarCliente(cliente);
            }
        } catch (SQLiteException erro) {
            mensagem.setText(R.string.erro_lista_clientes);
        }
    }

    private void adicionarCliente(ClientesDb.Cliente cliente) {
        TableRow linha = new TableRow(this);
        if (tabela.getChildCount() % 2 == 0) {
            linha.setBackgroundColor(ContextCompat.getColor(this, R.color.surface_input));
        }
        adicionarCelula(linha, cliente.nome, false);
        adicionarCelula(linha, cliente.telefone, false);
        adicionarCelula(linha, cliente.email, false);
        adicionarCelula(linha, cliente.nascimento, false);
        adicionarCelula(linha, getString(cliente.ativo ? R.string.cliente_ativo
                : R.string.cliente_inativo), false);

        Button editar = new Button(this);
        editar.setText(R.string.editar_cliente);
        editar.setOnClickListener(view -> {
            Intent intent = new Intent(this, CadastroClienteActivity.class);
            intent.putExtra(CadastroClienteActivity.EXTRA_CLIENTE_ID, cliente.id);
            startActivity(intent);
        });
        linha.addView(editar);
        if (cliente.ativo) {
            Button desativar = new Button(this);
            desativar.setText(R.string.desativar_cliente);
            desativar.setOnClickListener(view -> confirmarDesativacao(cliente));
            linha.addView(desativar);
        }
        tabela.addView(linha);
    }

    private void confirmarDesativacao(ClientesDb.Cliente cliente) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.desativar_cliente)
                .setMessage(getString(R.string.confirmar_desativacao_cliente, cliente.nome))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.desativar_cliente, (dialog, qual) -> {
                    try (ClientesDb banco = new ClientesDb(this)) {
                        banco.desativar(cliente.id);
                    } catch (SQLiteException erro) {
                        Toast.makeText(this, R.string.erro_salvar_cliente, Toast.LENGTH_LONG).show();
                    }
                    atualizarTabela();
                })
                .show();
    }

    private void adicionarCelula(TableRow linha, String valor, boolean cabecalho) {
        TextView celula = new TextView(this);
        celula.setText(valor);
        celula.setTextSize(14);
        celula.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        celula.setPadding(dp(12), dp(12), dp(12), dp(12));
        if (cabecalho) {
            celula.setTypeface(null, Typeface.BOLD);
        }
        linha.addView(celula);
    }

    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }
}
