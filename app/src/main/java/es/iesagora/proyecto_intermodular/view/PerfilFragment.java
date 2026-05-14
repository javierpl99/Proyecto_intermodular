package es.iesagora.proyecto_intermodular.view;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.bumptech.glide.Glide;
import java.util.HashMap;
import java.util.Map;
import es.iesagora.proyecto_intermodular.R;
import es.iesagora.proyecto_intermodular.databinding.FragmentPerfilBinding;
import es.iesagora.proyecto_intermodular.viewmodel.CocheViewModel;

public class PerfilFragment extends Fragment {
    private FragmentPerfilBinding binding;
    private CocheViewModel viewModel;
    private final ActivityResultLauncher<String> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    binding.ivFotoPerfil.setImageTintList(null);
                    Glide.with(this)
                            .load(uri)
                            .circleCrop()
                            .into(binding.ivFotoPerfil);
                    Toast.makeText(getContext(), "Foto actualizada", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPerfilBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(CocheViewModel.class);

        configurarObservadores();
        configurarClickListeners();
    }

    private void configurarObservadores() {
        viewModel.getEmailUsuario().observe(getViewLifecycleOwner(), email -> {
            if (email != null && !email.isEmpty()) {
                binding.tvPerfilEmail.setText(email);
            }
        });

        viewModel.getNombreUsuario().observe(getViewLifecycleOwner(), nombre -> {
            if (nombre != null && !nombre.isEmpty() && !nombre.equalsIgnoreCase("Usuario Nuevo")) {
                binding.etPerfilNombre.setText(nombre);
            }
        });

        viewModel.getApellidosUsuario().observe(getViewLifecycleOwner(), apellidos -> {
            if (apellidos != null) binding.etPerfilApellidos.setText(apellidos);
        });

        viewModel.getTelefonoUsuario().observe(getViewLifecycleOwner(), telefono -> {
            if (telefono != null) binding.etPerfilTelefono.setText(telefono);
        });

        viewModel.getCpUsuario().observe(getViewLifecycleOwner(), cp -> {
            if (cp != null) binding.etPerfilCp.setText(cp);
        });

        viewModel.getRolUsuario().observe(getViewLifecycleOwner(), rol -> {
            if (rol != null && rol.equalsIgnoreCase("admin")) {
                binding.btnPanelAdmin.setVisibility(View.VISIBLE);
            } else {
                binding.btnPanelAdmin.setVisibility(View.GONE);
            }
        });
    }

    private void configurarClickListeners() {
        binding.tvGuardarPerfil.setOnClickListener(v -> {
            String nombre = binding.etPerfilNombre.getText().toString().trim();
            if (nombre.isEmpty()) {
                Toast.makeText(getContext(), "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> datos = new HashMap<>();
            datos.put("nombre", nombre);
            datos.put("apellidos", binding.etPerfilApellidos.getText().toString().trim());
            datos.put("telefono", binding.etPerfilTelefono.getText().toString().trim());
            datos.put("codigo_postal", binding.etPerfilCp.getText().toString().trim());

            viewModel.guardarPerfilEnSupabase(datos);
            Toast.makeText(getContext(), "Datos actualizados correctamente", Toast.LENGTH_SHORT).show();
        });

        binding.layoutModificarPass.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.restablecerPassFragment);
        });

        binding.btnPanelAdmin.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.adminUsuariosFragment));

        binding.tvModificarFoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        binding.btnCerrarSesion.setOnClickListener(v -> {
            viewModel.limpiarDatosSesion();
            Navigation.findNavController(v).navigate(R.id.loginFragment);
        });

        binding.btnBackPerfil.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}