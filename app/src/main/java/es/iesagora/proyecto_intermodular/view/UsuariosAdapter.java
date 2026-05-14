package es.iesagora.proyecto_intermodular.view;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Map;
import es.iesagora.proyecto_intermodular.databinding.ViewholderUsuariosBinding;

public class UsuariosAdapter extends RecyclerView.Adapter<UsuariosAdapter.UsuarioViewHolder> {

    private List<Map<String, Object>> listaUsuarios;
    private final OnUsuarioClickListener listener;

    public interface OnUsuarioClickListener {
        void onUsuarioClick(Map<String, Object> usuario);
    }

    public UsuariosAdapter(List<Map<String, Object>> lista, OnUsuarioClickListener listener) {
        this.listaUsuarios = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UsuarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ViewholderUsuariosBinding binding = ViewholderUsuariosBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new UsuarioViewHolder(binding);
    }


    @Override
    public void onBindViewHolder(@NonNull UsuarioViewHolder holder, int position) {
        Map<String, Object> usuario = listaUsuarios.get(position);

        Object nombreObj = usuario.get("nombre");
        String nombreAMostrar = (nombreObj != null) ? nombreObj.toString() : "Sin nombre registrado";

        holder.binding.tvNombreUsuario.setText(nombreAMostrar);
        holder.binding.tvEmailUsuario.setText(String.valueOf(usuario.get("email")));
        holder.binding.tvRolUsuario.setText("Rol: " + String.valueOf(usuario.get("role")));

        holder.itemView.setOnClickListener(v -> listener.onUsuarioClick(usuario));
    }

    @Override
    public int getItemCount() {
        return listaUsuarios != null ? listaUsuarios.size() : 0;
    }

    public void actualizarLista(List<Map<String, Object>> nuevaLista) {
        this.listaUsuarios = nuevaLista;
        notifyDataSetChanged();
    }

    static class UsuarioViewHolder extends RecyclerView.ViewHolder {
        final ViewholderUsuariosBinding binding;

        UsuarioViewHolder(ViewholderUsuariosBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}