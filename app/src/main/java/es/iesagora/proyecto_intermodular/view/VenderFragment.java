package es.iesagora.proyecto_intermodular.view;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;

import es.iesagora.proyecto_intermodular.R;
import es.iesagora.proyecto_intermodular.model.Coche;
import es.iesagora.proyecto_intermodular.databinding.FragmentVenderBinding;
import es.iesagora.proyecto_intermodular.viewmodel.CocheViewModel;

public class VenderFragment extends Fragment {
    private FragmentVenderBinding binding;
    private CocheAdapter adapter;
    private CocheViewModel viewModel;

    // URI para almacenar la imagen seleccionada de la galería
    private Uri imagenSeleccionadaUri = null;

    // 1. DEFINICIÓN DEL LANZADOR PARA LA GALERÍA
    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    imagenSeleccionadaUri = uri;
                    // Mostramos la miniatura en el ImageView del formulario
                    binding.ivSeleccionarFoto.setImageURI(uri);
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentVenderBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(CocheViewModel.class);

        configurarRecyclerView();
        configurarSpinners();

        // Al pulsar el FAB, mostramos el formulario
        binding.fabAniadirAnuncio.setOnClickListener(v -> {
            binding.layoutListaAnuncios.setVisibility(View.GONE);
            binding.layoutFormularioVender.setVisibility(View.VISIBLE);
        });

        // 2. CLIC PARA ABRIR LA GALERÍA
        // Asegúrate de que en tu XML el ImageView o botón tenga el ID ivSeleccionarFoto
        binding.ivSeleccionarFoto.setOnClickListener(v -> {
            galleryLauncher.launch("image/*");
        });

        binding.btnBackFormulario.setOnClickListener(v -> volverALista());
        binding.btnPublicarAnuncio.setOnClickListener(v -> publicarAnuncio());

        viewModel.getAnunciosPublicadosSesion().observe(getViewLifecycleOwner(), lista -> {
            if (lista != null) {
                adapter.filtrarLista(lista);
                if (lista.isEmpty()) {
                    binding.tvSinAnuncios.setVisibility(View.VISIBLE);
                    binding.rvMisAnuncios.setVisibility(View.GONE);
                } else {
                    binding.tvSinAnuncios.setVisibility(View.GONE);
                    binding.rvMisAnuncios.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void configurarRecyclerView() {
        binding.rvMisAnuncios.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new CocheAdapter(
                new ArrayList<>(),
                viewModel,
                c -> {
                    Bundle b = new Bundle();
                    b.putSerializable("coche", c);
                    androidx.navigation.Navigation.findNavController(requireView()).navigate(R.id.detalleFragment, b);
                },
                c -> {
                    if (c.getId() != null) {
                        viewModel.eliminarCocheAdmin(String.valueOf(c.getId()));
                    }
                }
        );

        binding.rvMisAnuncios.setAdapter(adapter);
    }

    private void publicarAnuncio() {
        String marca = binding.spinnerVenderMarca.getSelectedItem().toString();
        String kmStr = binding.etVenderKm.getText().toString().trim();
        String precioStr = binding.etVenderPrecio.getText().toString().trim();
        String combustible = binding.spinnerVenderCombustible.getSelectedItem().toString();

        if (marca.equals("Selecciona Marca") || kmStr.isEmpty() || precioStr.isEmpty()) {
            Toast.makeText(getContext(), "Por favor, rellena todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Coche nuevo = new Coche();
            nuevo.setMarca(marca);
            nuevo.setModelo("Vehículo Anunciado");
            nuevo.setPrecio(Integer.parseInt(precioStr));
            nuevo.setKm(Integer.parseInt(kmStr));
            nuevo.setAnio("2026");
            nuevo.setCombustible(combustible);
            nuevo.setProvincia("Cáceres");

            // 3. LÓGICA DE LA IMAGEN
            if (imagenSeleccionadaUri != null) {
                // En un caso real, aquí subirías la imagen a Supabase Storage y obtendrías la URL.
                // Por ahora, pasamos la URI local como String para previsualizar.
                nuevo.setImagenUrl(imagenSeleccionadaUri.toString());
            } else {
                // Imagen por defecto si el usuario no elige ninguna
                nuevo.setImagenUrl("https://images.unsplash.com/photo-1503376780353-7e6692767b70?w=500");
            }

            nuevo.setPuntuacion(5.0f);
            nuevo.setFavorito(false);
            nuevo.setVistoRecientemente(false);

            viewModel.publicarAnuncioEnSupabase(nuevo);

            Toast.makeText(getContext(), "Anuncio publicado correctamente", Toast.LENGTH_SHORT).show();
            reiniciarFormulario();
            volverALista();

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Error: Introduce números válidos en Precio y KM", Toast.LENGTH_SHORT).show();
        }
    }

    private void reiniciarFormulario() {
        binding.etVenderKm.setText("");
        binding.etVenderPrecio.setText("");
        binding.spinnerVenderMarca.setSelection(0);
        binding.spinnerVenderCambio.setSelection(0);
        binding.spinnerVenderCombustible.setSelection(0);
        // Resetear la imagen a la de por defecto
        binding.ivSeleccionarFoto.setImageResource(android.R.drawable.ic_menu_gallery);
        imagenSeleccionadaUri = null;
    }

    private void volverALista() {
        binding.layoutFormularioVender.setVisibility(View.GONE);
        binding.layoutListaAnuncios.setVisibility(View.VISIBLE);
    }

    private void configurarSpinners() {
        String[] marcas = {"Selecciona Marca", "Volkswagen", "Audi", "Seat", "Cupra", "Skoda", "Porsche", "Lamborghini", "Bentley", "Bugatti"};
        String[] cambios = {"Selecciona Cambio", "Manual", "Automático"};
        String[] combs = {"Selecciona Combustible", "Gasolina", "Diésel", "Híbrido", "Eléctrico"};

        if (getContext() != null) {
            ArrayAdapter<String> adapterM = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, marcas);
            ArrayAdapter<String> adapterC = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, cambios);
            ArrayAdapter<String> adapterComb = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, combs);

            binding.spinnerVenderMarca.setAdapter(adapterM);
            binding.spinnerVenderCambio.setAdapter(adapterC);
            binding.spinnerVenderCombustible.setAdapter(adapterComb);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}