package maa.enset.tp10.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import maa.enset.tp10.R;
import maa.enset.tp10.model.Compte;

public class ComptesAdapter extends RecyclerView.Adapter<ComptesAdapter.CompteViewHolder> {

    private List<Compte> comptes;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(Compte compte);

        void onDeleteClick(Compte compte);
    }

    public ComptesAdapter(List<Compte> comptes, OnItemClickListener listener) {
        this.comptes = comptes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CompteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_compte, parent, false);
        return new CompteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CompteViewHolder holder, int position) {
        Compte compte = comptes.get(position);
        holder.bind(compte, listener);
    }

    @Override
    public int getItemCount() {
        return comptes.size();
    }

    public void setComptes(List<Compte> comptes) {
        this.comptes = comptes;
        notifyDataSetChanged();
    }

    static class CompteViewHolder extends RecyclerView.ViewHolder {
        private final TextView idTextView;
        private final TextView soldeTextView;
        private final TextView typeTextView;
        private final TextView dateTextView;
        private final Button editButton;
        private final Button deleteButton;

        public CompteViewHolder(@NonNull View itemView) {
            super(itemView);
            idTextView = itemView.findViewById(R.id.idTextView);
            soldeTextView = itemView.findViewById(R.id.soldeTextView);
            typeTextView = itemView.findViewById(R.id.typeTextView);
            dateTextView = itemView.findViewById(R.id.dateTextView);
            editButton = itemView.findViewById(R.id.editItemButton);
            deleteButton = itemView.findViewById(R.id.deleteItemButton);
        }

        public void bind(final Compte compte, final OnItemClickListener listener) {
            idTextView.setText("ID: " + compte.getId());
            soldeTextView.setText("Solde: " + compte.getSolde());
            typeTextView.setText("Type: " + compte.getType());
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            if (compte.getCreatedAt() != null) {
                dateTextView.setText("Date: " + sdf.format(compte.getCreatedAt()));
            }
            editButton.setOnClickListener(v -> listener.onEditClick(compte));
            deleteButton.setOnClickListener(v -> listener.onDeleteClick(compte));
        }
    }
}
