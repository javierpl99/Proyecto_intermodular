package es.iesagora.proyecto_intermodular.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import es.iesagora.proyecto_intermodular.databinding.FragmentRestablecerPassBinding;
import es.iesagora.proyecto_intermodular.viewmodel.CocheViewModel;

public class RestablecerPassFragment extends Fragment {
    private FragmentRestablecerPassBinding binding;
    private CocheViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRestablecerPassBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(CocheViewModel.class);

        viewModel.getNombreUsuario().observe(getViewLifecycleOwner(), nombre -> {
            if (nombre != null && !nombre.isEmpty()) {
                binding.tvSaludoPass.setText("Hola " + nombre + ",\nindícanos tu nueva contraseña");
            }
        });

        binding.btnBackPass.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        binding.btnModificarPassFinal.setOnClickListener(v -> validarYCambiarPass());
    }

    private void validarYCambiarPass() {
        String nueva = binding.etPassNueva.getText().toString().trim();
        String repetir = binding.etPassRepetir.getText().toString().trim();

        if (nueva.isEmpty() || repetir.isEmpty()) {
            Toast.makeText(getContext(), "Por favor, completa los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nueva.length() < 8) {
            binding.tilPassNueva.setError("La contraseña debe tener al menos 8 caracteres");
            return;
        } else {
            binding.tilPassNueva.setError(null);
        }

        if (!nueva.equals(repetir)) {
            binding.tilPassRepetir.setError("Las contraseñas no coinciden");
            return;
        } else {
            binding.tilPassRepetir.setError(null);
        }
        viewModel.cambiarContrasena(nueva);

        Toast.makeText(getContext(), "Contraseña actualizada correctamente", Toast.LENGTH_SHORT).show();
        Navigation.findNavController(requireView()).navigateUp();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}