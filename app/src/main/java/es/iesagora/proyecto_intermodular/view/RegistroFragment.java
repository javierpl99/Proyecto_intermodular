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
import es.iesagora.proyecto_intermodular.R;
import es.iesagora.proyecto_intermodular.databinding.FragmentRegistroBinding;
import es.iesagora.proyecto_intermodular.viewmodel.CocheViewModel;

public class RegistroFragment extends Fragment {
    private FragmentRegistroBinding binding;
    private CocheViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRegistroBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(CocheViewModel.class);

        binding.btnBackRegistro.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        binding.btnFinalizarRegistro.setOnClickListener(v -> ejecutarRegistro());
    }

    private void ejecutarRegistro() {
        String nombre = binding.etRegistroNombre.getText().toString().trim();
        String email = binding.etRegistroEmail.getText().toString().trim();
        String pass = binding.etRegistroPass.getText().toString().trim();

        if (nombre.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(getContext(), "Rellena todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnFinalizarRegistro.setEnabled(false);

        viewModel.registrarUsuario(nombre, email, pass, () -> {
            Toast.makeText(getContext(), "¡Bienvenido, " + nombre + "!", Toast.LENGTH_LONG).show();
            Navigation.findNavController(requireView()).navigate(R.id.loginFragment);
        }, () -> {
            binding.btnFinalizarRegistro.setEnabled(true);
            Toast.makeText(getContext(), "Fallo en el registro", Toast.LENGTH_SHORT).show();
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}