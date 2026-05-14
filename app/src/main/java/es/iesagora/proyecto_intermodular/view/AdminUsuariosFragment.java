package es.iesagora.proyecto_intermodular.view;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import java.util.ArrayList;
import java.util.Map;
import es.iesagora.proyecto_intermodular.databinding.FragmentAdminUsuariosBinding;
import es.iesagora.proyecto_intermodular.viewmodel.CocheViewModel;

public class AdminUsuariosFragment extends Fragment {

    private FragmentAdminUsuariosBinding binding;
    private CocheViewModel viewModel;
    private UsuariosAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminUsuariosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(CocheViewModel.class);

        configurarRecyclerView();

        viewModel.getTodosLosPerfiles().observe(getViewLifecycleOwner(), usuarios -> {
            if (usuarios != null) adapter.actualizarLista(usuarios);
        });

        viewModel.cargarTodosLosUsuarios();
        binding.btnAniadirUsuario.setOnClickListener(v -> mostrarDialogoCrear());
    }

    private void configurarRecyclerView() {
        binding.rvUsuarios.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new UsuariosAdapter(new ArrayList<>(), usuario -> confirmarEliminacion(usuario));
        binding.rvUsuarios.setAdapter(adapter);
    }

    private void confirmarEliminacion(Map<String, Object> usuario) {
        new AlertDialog.Builder(getContext())
                .setTitle("Eliminar Usuario")
                .setMessage("¿Seguro que quieres eliminar a " + usuario.get("nombre") + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    viewModel.adminEliminarUsuario(String.valueOf(usuario.get("id")));
                    Toast.makeText(getContext(), "Eliminando...", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoCrear() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Nuevo Usuario con Acceso");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 40, 60, 10);

        final EditText inputNombre = new EditText(getContext());
        inputNombre.setHint("Nombre completo");

        final EditText inputEmail = new EditText(getContext());
        inputEmail.setHint("Email");

        final EditText inputPass = new EditText(getContext());
        inputPass.setHint("Contraseña");
        inputPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        layout.addView(inputNombre);
        layout.addView(inputEmail);
        layout.addView(inputPass);
        builder.setView(layout);

        builder.setPositiveButton("Crear", (dialog, which) -> {
            String nombreReal = inputNombre.getText().toString().trim();
            String email = inputEmail.getText().toString().trim();
            String pass = inputPass.getText().toString().trim();

            if (!nombreReal.isEmpty() && !email.isEmpty() && pass.length() >= 6) {
                viewModel.adminCrearUsuario(nombreReal, email, pass);
                Toast.makeText(getContext(), "Creando cuenta...", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Datos incompletos o contraseña corta", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}