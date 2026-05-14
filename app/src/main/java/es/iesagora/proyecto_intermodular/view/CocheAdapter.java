package es.iesagora.proyecto_intermodular.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import es.iesagora.proyecto_intermodular.model.Coche;
import es.iesagora.proyecto_intermodular.databinding.ViewholderCocheBinding;
import es.iesagora.proyecto_intermodular.viewmodel.CocheViewModel;

public class CocheAdapter extends RecyclerView.Adapter<CocheAdapter.ViewHolderCoche> {

    private List<Coche> listaCoches;
    private CocheViewModel viewModel;
    private OnCocheClickListener cocheClickListener;
    private OnBorrarClickListener borrarClickListener;
    private boolean isAdminMode = false;

    public interface OnCocheClickListener { void onCocheClick(Coche coche); }
    public interface OnBorrarClickListener { void onBorrarClick(Coche coche); }

    public CocheAdapter(List<Coche> listaCoches,
                        CocheViewModel viewModel,
                        OnCocheClickListener cocheClickListener,
                        OnBorrarClickListener borrarClickListener) {
        this.listaCoches = listaCoches;
        this.viewModel = viewModel;
        this.cocheClickListener = cocheClickListener;
        this.borrarClickListener = borrarClickListener;
    }

    public void setAdminMode(boolean adminMode) {
        this.isAdminMode = adminMode;
        notifyDataSetChanged();
    }

    public void filtrarLista(List<Coche> nuevaLista) {
        this.listaCoches = nuevaLista;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolderCoche onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ViewholderCocheBinding binding = ViewholderCocheBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolderCoche(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderCoche holder, int position) {
        Coche coche = listaCoches.get(position);
        if (coche != null) {
            holder.binding.tvModeloCoche.setText(coche.getNombreCompleto());
            holder.binding.tvPrecioCoche.setText(coche.getPrecioFormateado());

            if (coche.getDescripcion() != null && !coche.getDescripcion().isEmpty()) {
                holder.binding.tvDescripcionCoche.setText(coche.getDescripcion());
                holder.binding.tvDescripcionCoche.setVisibility(View.VISIBLE);
            } else {
                holder.binding.tvDescripcionCoche.setVisibility(View.GONE);
            }

            holder.binding.rbValoracionCoche.setRating(coche.getPuntuacion());
            holder.binding.rbValoracionCoche.setOnRatingBarChangeListener((RatingBar ratingBar, float rating, boolean fromUser) -> {
                if (fromUser) {
                    viewModel.actualizarPuntuacion(coche, rating);
                }
            });

            holder.binding.btnBorrarCoche.setVisibility(isAdminMode ? View.VISIBLE : View.GONE);
            holder.binding.btnBorrarCoche.setOnClickListener(v -> {
                if (borrarClickListener != null) borrarClickListener.onBorrarClick(coche);
            });

            holder.binding.ivFavoritoCard.setImageResource(coche.isFavorito() ?
                    android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);

            holder.binding.ivFavoritoCard.setOnClickListener(v -> {
                boolean nuevoEstado = !coche.isFavorito();
                coche.setFavorito(nuevoEstado);

                if (nuevoEstado) {
                    viewModel.agregarAFavoritos(coche);
                } else {
                    viewModel.eliminarFavoritoIndependiente(coche);
                }
                notifyItemChanged(holder.getAdapterPosition());
            });

            // Clic en la carta
            holder.itemView.setOnClickListener(v -> cocheClickListener.onCocheClick(coche));

            // Imagen con Glide
            Glide.with(holder.itemView.getContext())
                    .load(coche.getImagenUrl())
                    .placeholder(android.R.color.darker_gray)
                    .into(holder.binding.ivCoche);
        }
    }

    @Override
    public int getItemCount() { return (listaCoches != null) ? listaCoches.size() : 0; }

    public static class ViewHolderCoche extends RecyclerView.ViewHolder {
        final ViewholderCocheBinding binding;
        public ViewHolderCoche(ViewholderCocheBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}