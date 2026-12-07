package tn.isim.carnetstage.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import java.text.DateFormat;
import java.util.Date;
import java.util.Objects;

import tn.isim.carnetstage.R;
import tn.isim.carnetstage.data.entity.Candidature;
import tn.isim.carnetstage.databinding.ItemCandidatureBinding;
import tn.isim.carnetstage.util.Statuts;

public class CandidatureAdapter extends ListAdapter<Candidature, CandidatureAdapter.VH> {

    // clic court : remonté à l'Activity par interface
    public interface OnCandidatureClickListener {
        void onCandidatureClick(Candidature c);
    }

    // appui long : remonté à l'Activity par interface
    public interface OnCandidatureLongClickListener {
        void onCandidatureLongClick(Candidature c);
    }

    private final OnCandidatureClickListener listener;
    private OnCandidatureLongClickListener longListener;

    public CandidatureAdapter(OnCandidatureClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    public void setOnLongClickListener(OnCandidatureLongClickListener l) {
        this.longListener = l;
    }

    private static final DiffUtil.ItemCallback<Candidature> DIFF =
            new DiffUtil.ItemCallback<Candidature>() {
                @Override
                public boolean areItemsTheSame(@NonNull Candidature a, @NonNull Candidature b) {
                    return a.id == b.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull Candidature a, @NonNull Candidature b) {
                    return Objects.equals(a.poste, b.poste)
                            && Objects.equals(a.statut, b.statut)
                            && Objects.equals(a.notes, b.notes)
                            && Objects.equals(a.nomCandidat, b.nomCandidat)
                            && a.dateEnvoi == b.dateEnvoi;
                }
            };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemCandidatureBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(getItem(position));
    }

    class VH extends RecyclerView.ViewHolder {
        private final ItemCandidatureBinding b;

        VH(ItemCandidatureBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(Candidature c) {
            Context ctx = b.getRoot().getContext();
            b.txtPoste.setText(c.poste);

            // date d'envoi + nom du client qui a envoyé le stage
            String date = DateFormat.getDateInstance().format(new Date(c.dateEnvoi));
            String par = (c.nomCandidat == null || c.nomCandidat.isEmpty())
                    ? "" : " • " + c.nomCandidat;
            b.txtDateStatut.setText(ctx.getString(R.string.label_envoye_le, date) + par);

            // statut affiché en couleur
            b.txtStatut.setText(Statuts.libelle(ctx, c.statut));
            b.txtStatut.setTextColor(Statuts.couleur(ctx, c.statut));

            // les notes ne s'affichent que si elles existent
            boolean aNotes = c.notes != null && !c.notes.isEmpty();
            b.txtNotes.setText(aNotes ? c.notes : "");
            b.txtNotes.setVisibility(aNotes ? View.VISIBLE : View.GONE);

            b.getRoot().setOnClickListener(v -> listener.onCandidatureClick(c));
            b.getRoot().setOnLongClickListener(v -> {
                if (longListener != null) longListener.onCandidatureLongClick(c);
                return true;
            });
        }
    }
}