package tn.isim.carnetstage.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import java.util.Objects;

import tn.isim.carnetstage.data.entity.Entreprise;
import tn.isim.carnetstage.databinding.ItemEntrepriseBinding;

public class EntrepriseAdapter extends ListAdapter<Entreprise, EntrepriseAdapter.VH> {

    // interface pour remonter les clics à l'Activity
    public interface OnEntrepriseClickListener {
        void onEntrepriseClick(Entreprise e);
    }
    private boolean admin;

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }
    private final OnEntrepriseClickListener listener;

    public EntrepriseAdapter(OnEntrepriseClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }
    public interface OnEntrepriseActionListener {
        void onAction(Entreprise e);
    }

    private OnEntrepriseActionListener editListener;
    private OnEntrepriseActionListener deleteListener;

    public void setOnEditClickListener(OnEntrepriseActionListener l) {
        this.editListener = l;
    }

    public void setOnDeleteClickListener(OnEntrepriseActionListener l) {
        this.deleteListener = l;
    }
    public interface OnEntrepriseLongClickListener {
        void onEntrepriseLongClick(Entreprise e);
    }

    private OnEntrepriseLongClickListener longListener;

    public void setOnLongClickListener(OnEntrepriseLongClickListener l) {
        this.longListener = l;
    }

    private static final DiffUtil.ItemCallback<Entreprise> DIFF =
            new DiffUtil.ItemCallback<Entreprise>() {
                @Override
                public boolean areItemsTheSame(@NonNull Entreprise a, @NonNull Entreprise b) {
                    return a.id == b.id; // même ligne en base
                }

                @Override
                public boolean areContentsTheSame(@NonNull Entreprise a, @NonNull Entreprise b) {
                    return a.nom.equals(b.nom)
                            && Objects.equals(a.secteur, b.secteur)
                            && Objects.equals(a.ville, b.ville);
                }
            };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEntrepriseBinding b = ItemEntrepriseBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(getItem(position));
    }

    class VH extends RecyclerView.ViewHolder {
        private final ItemEntrepriseBinding b;

        VH(ItemEntrepriseBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(Entreprise e) {
            b.txtNom.setText(e.nom);
            String secteur = e.secteur == null ? "" : e.secteur;
            String ville = e.ville == null ? "" : e.ville;
            b.txtDetails.setText((secteur + " " + ville).trim());
            b.getRoot().setOnClickListener(v -> listener.onEntrepriseClick(e));
            b.getRoot().setOnLongClickListener(v -> {
                if (longListener != null) longListener.onEntrepriseLongClick(e);
                return true;
            });
            b.btnModifier.setOnClickListener(v -> {
                if (editListener != null) editListener.onAction(e);
            });
            b.btnSupprimer.setOnClickListener(v -> {
                if (deleteListener != null) deleteListener.onAction(e);
            });
            int visibilite = admin ? android.view.View.VISIBLE : android.view.View.GONE;
            b.btnModifier.setVisibility(visibilite);
            b.btnSupprimer.setVisibility(visibilite);
        }
    }
}