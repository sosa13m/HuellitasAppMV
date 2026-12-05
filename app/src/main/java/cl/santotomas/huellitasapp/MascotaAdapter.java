package cl.santotomas.huellitasapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** Adapter propio del RecyclerView que pinta cada mascota en una CardView. */
public class MascotaAdapter extends RecyclerView.Adapter<MascotaAdapter.MascotaViewHolder> {

    public interface OnMascotaClickListener {
        void onMascotaClick(Mascota mascota);
    }

    private final List<Mascota> lista;
    private final OnMascotaClickListener listener;

    public MascotaAdapter(List<Mascota> lista, OnMascotaClickListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MascotaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mascota, parent, false);
        return new MascotaViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MascotaViewHolder h, int position) {
        Mascota m = lista.get(position);
        Context c = h.itemView.getContext();

        h.tvAvatar.setText(UiUtils.emojiEspecie(m.getEspecie()));
        UiUtils.pintarCirculo(h.tvAvatar, UiUtils.colorAvatar(c, m.getEspecie()));

        h.tvNombre.setText(m.getNombre());
        h.tvDetalle.setText(m.getEspecie() + " · " + UiUtils.textoEdad(m.getEdad()));

        if (m.isVacunado()) {
            h.tvVacuna.setText("💉 Vacunado");
            h.tvVacuna.setTextColor(ContextCompat.getColor(c, R.color.estado_disponible));
        } else {
            h.tvVacuna.setText("⚠️ Sin vacunar");
            h.tvVacuna.setTextColor(ContextCompat.getColor(c, R.color.red));
        }

        h.tvEstado.setText(m.getEstado());
        UiUtils.pintarChip(h.tvEstado, UiUtils.colorEstado(c, m.getEstado()));

        // Al presionar un elemento se avisa a ListarActivity
        h.itemView.setOnClickListener(v -> listener.onMascotaClick(m));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class MascotaViewHolder extends RecyclerView.ViewHolder {
        final TextView tvAvatar, tvNombre, tvDetalle, tvVacuna, tvEstado;

        MascotaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tv_avatar);
            tvNombre = itemView.findViewById(R.id.tv_nombre);
            tvDetalle = itemView.findViewById(R.id.tv_detalle);
            tvVacuna = itemView.findViewById(R.id.tv_vacuna);
            tvEstado = itemView.findViewById(R.id.tv_estado);
        }
    }
}
