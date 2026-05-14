package es.iesagora.proyecto_intermodular.view;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import es.iesagora.proyecto_intermodular.R;
import es.iesagora.proyecto_intermodular.databinding.FragmentInicioBinding;
import es.iesagora.proyecto_intermodular.model.Coche;
import es.iesagora.proyecto_intermodular.viewmodel.CocheViewModel;

public class InicioFragment extends Fragment {
    private FragmentInicioBinding binding;
    private CocheAdapter adapter;
    private CocheViewModel viewModel;

    private List<Coche> listaTotalCoches = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInicioBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(CocheViewModel.class);

        configurarRecyclerView();
        configurarFiltrosEstaticos();
        configurarSaludo();

        viewModel.getCoches().observe(getViewLifecycleOwner(), coches -> {
            if (coches != null && !coches.isEmpty()) {
                listaTotalCoches = new ArrayList<>(coches); // Guardamos la copia maestra
                actualizarFiltroMarcas(coches);
                adapter.filtrarLista(listaTotalCoches); // Mostramos todos por defecto al cargar
                Log.d("INICIO", "Coches cargados: " + listaTotalCoches.size());
            }
        });

        binding.btnMostrarResultados.setOnClickListener(v -> aplicarFiltros());

        binding.ivPerfilUsuario.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.perfilFragment));

        viewModel.cargarCochesDesdeSupabase();
    }

    private void configurarRecyclerView() {
        binding.rvResultadosInicio.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        adapter = new CocheAdapter(new ArrayList<>(), viewModel, c -> {
            viewModel.registrarVistoRecienteIndependiente(c);
            Bundle b = new Bundle();
            b.putSerializable("coche", c);
            Navigation.findNavController(requireView()).navigate(R.id.detalleFragment, b);
        }, c -> viewModel.eliminarCocheAdmin(String.valueOf(c.getId())));
        binding.rvResultadosInicio.setAdapter(adapter);
    }

    private void aplicarFiltros() {
        if (listaTotalCoches == null || listaTotalCoches.isEmpty()) {
            Toast.makeText(getContext(), "Todavía no hay coches cargados", Toast.LENGTH_SHORT).show();
            return;
        }

        String marcaSel = binding.spinnerMarcaModelo.getText().toString().trim();
        String anioSel = binding.spinnerAnio.getText().toString().trim();
        String combSel = binding.spinnerCombustible.getText().toString().trim();
        String provSel = binding.spinnerProvincia.getText().toString().trim();
        String precioMaxStr = binding.etPrecioMax.getText().toString().trim();

        Log.d("FILTRO", "Iniciando búsqueda con: " + marcaSel + ", " + anioSel + ", " + combSel);

        List<Coche> filtrados = listaTotalCoches.stream()
                .filter(c -> {
                    if (marcaSel.isEmpty() || marcaSel.equalsIgnoreCase("Todos")) return true;
                    return c.getMarca() != null && c.getMarca().equalsIgnoreCase(marcaSel);
                })
                .filter(c -> {
                    if (anioSel.isEmpty() || anioSel.equalsIgnoreCase("Todos")) return true;
                    return c.getAnio() != null && String.valueOf(c.getAnio()).equals(anioSel);
                })
                .filter(c -> {
                    if (combSel.isEmpty() || combSel.equalsIgnoreCase("Todos")) return true;
                    return c.getCombustible() != null && c.getCombustible().equalsIgnoreCase(combSel);
                })
                .filter(c -> {
                    if (provSel.isEmpty() || provSel.equalsIgnoreCase("Todas") || provSel.equalsIgnoreCase("Todos")) return true;
                    return c.getProvincia() != null && c.getProvincia().equalsIgnoreCase(provSel);
                })
                .filter(c -> {
                    if (precioMaxStr.isEmpty()) return true;
                    try {
                        int max = Integer.parseInt(precioMaxStr);
                        return c.getPrecio() <= max;
                    } catch (NumberFormatException e) {
                        return true; // Si el precio no es válido, no filtramos por precio
                    }
                })
                .collect(Collectors.toList());

        adapter.filtrarLista(filtrados);

        if (filtrados.isEmpty()) {
            Toast.makeText(getContext(), "No hay resultados para esta búsqueda", Toast.LENGTH_SHORT).show();
            binding.rvResultadosInicio.setVisibility(View.GONE);
        } else {
            binding.rvResultadosInicio.setVisibility(View.VISIBLE);
        }
    }

    private void actualizarFiltroMarcas(List<Coche> coches) {
        Set<String> marcas = new HashSet<>();
        marcas.add("Todos");
        for (Coche c : coches) {
            if (c.getMarca() != null) marcas.add(c.getMarca());
        }
        List<String> lista = new ArrayList<>(marcas);
        Collections.sort(lista);

        ArrayAdapter<String> adapterMarcas = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, lista);
        binding.spinnerMarcaModelo.setAdapter(adapterMarcas);
    }

    private void configurarFiltrosEstaticos() {
        List<String> anios = new ArrayList<>();
        anios.add("Todos");
        for (int i = 2026; i >= 1995; i--) anios.add(String.valueOf(i));
        binding.spinnerAnio.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, anios));

        String[] combs = {"Todos", "Gasolina", "Diesel", "Eléctrico", "Híbrido"};
        binding.spinnerCombustible.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, combs));

        String[] provs = {"Todas", "Madrid", "Barcelona", "Valencia", "Sevilla", "Zaragoza", "Málaga", "Murcia", "Cáceres", "Badajoz"};
        binding.spinnerProvincia.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, provs));
    }

    private void configurarSaludo() {
        viewModel.getNombreUsuario().observe(getViewLifecycleOwner(), nombre -> {
            int hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            String saludo;

            if (hora < 12) saludo = "¡Buenos días";
            else if (hora < 21) saludo = "¡Buenas tardes";
            else saludo = "¡Buenas noches";

            if (nombre != null && !nombre.isEmpty()) {
                binding.tvSaludoUsuario.setText(saludo + ", " + nombre + "!");
            } else {
                binding.tvSaludoUsuario.setText(saludo + "!");
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}