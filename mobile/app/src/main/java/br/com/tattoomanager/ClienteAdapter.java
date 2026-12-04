package br.com.tattoomanager;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import br.com.tattoomanager.data.Cliente;

public class ClienteAdapter extends RecyclerView.Adapter<ClienteAdapter.ClienteViewHolder> {

    public interface OnVisibleListChangedListener {
        void onVisibleListChanged(int visibleCount);
    }

    private final List<Cliente> allClients = new ArrayList<>();
    private final List<Cliente> visibleClients = new ArrayList<>();
    private final OnVisibleListChangedListener listChangedListener;

    private final Consumer<Cliente> editClient;
    private final Consumer<Cliente> changeClientStatus;

    private String searchQuery = "";
    private Boolean activeFilter = null;

    public ClienteAdapter(OnVisibleListChangedListener listChangedListener,
                          Consumer<Cliente> editClient, Consumer<Cliente> changeClientStatus) {
        this.listChangedListener = listChangedListener;
        this.editClient = editClient;
        this.changeClientStatus = changeClientStatus;
    }

    @NonNull
    @Override
    public ClienteViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cliente, parent, false);
        return new ClienteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ClienteViewHolder holder,
            int position
    ) {
        Cliente client = visibleClients.get(position);
        holder.bind(client);
        holder.itemView.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                position % 2 == 0 ? R.color.surface_card : R.color.surface_input));
        holder.edit.setOnClickListener(view -> editClient.accept(client));
        holder.statusAction.setOnClickListener(view -> changeClientStatus.accept(client));
        holder.statusAction.setText(client.isAtivo() ? R.string.desativar_cliente : R.string.excluir_cliente);
    }

    @Override
    public int getItemCount() {
        return visibleClients.size();
    }

    public void submitList(List<Cliente> clients) {
        allClients.clear();
        allClients.addAll(clients);
        applyFilters();
    }

    public void setSearchQuery(String query) {
        searchQuery = query == null
                ? ""
                : query.trim().toLowerCase(Locale.ROOT);
        applyFilters();
    }

    public void setActiveFilter(Boolean active) {
        activeFilter = active;
        applyFilters();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void applyFilters() {
        visibleClients.clear();

        for (Cliente client : allClients) {
            boolean matchesStatus = activeFilter == null
                    || client.isAtivo() == activeFilter;

            String searchableContent = (
                    client.getNome() + " "
                            + client.getTelefone() + " "
                            + client.getEmail()
            ).toLowerCase(Locale.ROOT);

            boolean matchesSearch = searchQuery.isEmpty()
                    || searchableContent.contains(searchQuery);

            if (matchesStatus && matchesSearch) {
                visibleClients.add(client);
            }
        }

        notifyDataSetChanged();
        listChangedListener.onVisibleListChanged(visibleClients.size());
    }

    static class ClienteViewHolder extends RecyclerView.ViewHolder {

        private final TextView name;
        private final TextView phone;
        private final TextView email;
        private final TextView status;
        private final TextView birth;
        private final View edit;
        private final TextView statusAction;

        ClienteViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.textClientName);
            phone = itemView.findViewById(R.id.textClientPhone);
            email = itemView.findViewById(R.id.textClientEmail);
            status = itemView.findViewById(R.id.textClientStatus);
            birth = itemView.findViewById(R.id.textClientBirth);
            edit = itemView.findViewById(R.id.buttonEditClient);
            statusAction = itemView.findViewById(R.id.buttonClientStatusAction);
        }

        void bind(Cliente client) {
            name.setText(client.getNome());
            phone.setText(client.getTelefone());
            email.setText(client.getEmail());

            birth.setText(client.getDataNascimento());
            status.setText(client.isAtivo() ? R.string.client_status_active
                    : R.string.client_status_inactive);
        }
    }
}
