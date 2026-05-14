package es.iesagora.proyecto_intermodular.view;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.bumptech.glide.Glide;
import es.iesagora.proyecto_intermodular.R;
import es.iesagora.proyecto_intermodular.model.Coche;
import es.iesagora.proyecto_intermodular.databinding.FragmentDetalleBinding;
import es.iesagora.proyecto_intermodular.viewmodel.CocheViewModel;

public class DetalleFragment extends Fragment {
    private FragmentDetalleBinding binding;
    private CocheViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDetalleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(CocheViewModel.class);

        Coche coche = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ?
                getArguments().getSerializable("coche", Coche.class) : (Coche) getArguments().getSerializable("coche");

        if (coche != null) {
            mostrarDetalles(coche);
            configurarValoracion(coche);
            configurarModoAdmin(coche);
            configurarBotonContacto(coche);
        }

        binding.btnVolverDetalle.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
    }

    private void mostrarDetalles(Coche coche) {
        binding.tvDetalleTitulo.setText(coche.getNombreCompleto());
        binding.tvDetallePrecio.setText(coche.getPrecioFormateado());
        binding.tvDetalleKm.setText(coche.getKmFormateado());
        binding.tvDetalleAnio.setText(String.valueOf(coche.getAnio()));
        binding.tvDetalleCombustible.setText(coche.getCombustible());
        binding.tvDetalleProvincia.setText(coche.getProvincia());

        if (coche.getDescripcion() != null && !coche.getDescripcion().isEmpty()) {
            binding.tvDetalleDescripcion.setText(coche.getDescripcion());
        } else {
            binding.tvDetalleDescripcion.setText("Espectacular unidad en perfecto estado de conservación. Este vehículo destaca por su equilibrio entre deportividad y confort, ofreciendo un equipamiento tecnológico de última generación y un consumo eficiente. Totalmente revisado y listo para disfrutar.");
        }

        if (binding.rbDetallePuntos != null) {
            binding.rbDetallePuntos.setRating(coche.getPuntuacion());
        }

        Glide.with(this)
                .load(coche.getImagenUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(binding.ivDetalleImagen);
    }

    private void configurarBotonContacto(Coche coche) {
        binding.btnContactar.setOnClickListener(v -> {
            String tel = coche.getTelefonoContacto(); // Asegúrate de que este método existe en tu modelo Coche
            if (tel != null && !tel.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + tel));
                startActivity(intent);
            } else {
                Toast.makeText(getContext(), "El vendedor no ha facilitado teléfono de contacto", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarValoracion(Coche coche) {
        if (binding.rbDetallePuntos != null) {
            binding.rbDetallePuntos.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
                @Override
                public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                    if (fromUser) {
                        viewModel.actualizarPuntuacion(coche, rating);
                        Toast.makeText(getContext(), "Valoración guardada: " + rating, Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    private void configurarModoAdmin(Coche coche) {
        viewModel.getRolUsuario().observe(getViewLifecycleOwner(), rol -> {
            if ("admin".equalsIgnoreCase(rol)) {
                binding.btnEliminarAnuncio.setVisibility(View.VISIBLE);
                binding.btnEliminarAnuncio.setOnClickListener(v -> {
                    viewModel.eliminarCocheAdmin(String.valueOf(coche.getId()));
                    Toast.makeText(getContext(), "Eliminado por Administrador", Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(v).navigateUp();
                });
            } else {
                binding.btnEliminarAnuncio.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}