package es.iesagora.proyecto_intermodular.view;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import es.iesagora.proyecto_intermodular.R;
import es.iesagora.proyecto_intermodular.model.Coche;
import es.iesagora.proyecto_intermodular.databinding.FragmentBuscarBinding;
import es.iesagora.proyecto_intermodular.viewmodel.CocheViewModel;

public class BuscarFragment extends Fragment {
    private FragmentBuscarBinding binding;
    private CocheAdapter adapter;
    private CocheViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBuscarBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(CocheViewModel.class);

        configurarRecyclerView();
        configurarBuscador();

        viewModel.getRolUsuario().observe(getViewLifecycleOwner(), rol -> {
            if (adapter != null) adapter.setAdminMode("admin".equalsIgnoreCase(rol));
        });

        viewModel.getCoches().observe(getViewLifecycleOwner(), coches -> {
            if (coches != null) filtrarRapido(binding.etBuscar.getText().toString());
        });
    }

    private void configurarRecyclerView() {
        binding.rvCoches.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CocheAdapter(
                new ArrayList<>(),
                viewModel,
                this::abrirDetalleYGuardar,
                c -> viewModel.eliminarCocheAdmin(String.valueOf(c.getId()))
        );
        binding.rvCoches.setAdapter(adapter);
    }

    private void configurarBuscador() {
        binding.etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filtrarRapido(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    // En BuscarFragment.java

    private void abrirDetalleYGuardar(Coche coche) {
        if (viewModel != null) {
            viewModel.registrarVistoRecienteIndependiente(coche);
        }

        Bundle b = new Bundle();
        b.putSerializable("coche", coche);
        Navigation.findNavController(requireView()).navigate(R.id.detalleFragment, b);
    }

    private void filtrarRapido(String texto) {
        List<Coche> lista = viewModel.getCoches().getValue();
        if (lista == null) return;
        String query = texto.toLowerCase().trim();
        List<Coche> filtrados = lista.stream()
                .filter(c -> (c.getMarca() + " " + c.getModelo()).toLowerCase().contains(query))
                .collect(Collectors.toList());
        adapter.filtrarLista(filtrados);
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}