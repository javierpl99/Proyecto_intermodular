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
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;
import es.iesagora.proyecto_intermodular.R;
import es.iesagora.proyecto_intermodular.model.Coche;
import es.iesagora.proyecto_intermodular.databinding.FragmentBusquedasBinding;
import es.iesagora.proyecto_intermodular.viewmodel.CocheViewModel;

public class BusquedasFragment extends Fragment {
    private FragmentBusquedasBinding binding;
    private CocheAdapter adapter;
    private CocheViewModel viewModel;
    private List<Coche> listaFiltradaActual = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBusquedasBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(CocheViewModel.class);

        configurarRecyclerView();
        configurarTabs();
        configurarSwipeEliminar();

        viewModel.getVistosRecientementeUsuario().observe(getViewLifecycleOwner(), listaVistos -> {
            if (binding.tabLayout.getSelectedTabPosition() == 0 && listaVistos != null) {
                listaFiltradaActual = listaVistos;
                adapter.filtrarLista(listaVistos);
                actualizarVisibilidad(listaVistos.isEmpty());
            }
        });

        viewModel.getFavoritosUsuario().observe(getViewLifecycleOwner(), listaFavs -> {
            if (binding.tabLayout.getSelectedTabPosition() == 1 && listaFavs != null) {
                listaFiltradaActual = listaFavs;
                adapter.filtrarLista(listaFavs);
                actualizarVisibilidad(listaFavs.isEmpty());
            }
        });

        viewModel.cargarHistorialVistos();
    }

    private void configurarRecyclerView() {
        binding.rvResultadosBusqueda.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CocheAdapter(new ArrayList<>(), viewModel, c -> {
            viewModel.registrarVistoRecienteIndependiente(c);
            Bundle b = new Bundle();
            b.putSerializable("coche", c);
            Navigation.findNavController(requireView()).navigate(R.id.detalleFragment, b);
        }, c -> viewModel.eliminarCocheAdmin(String.valueOf(c.getId())));
        binding.rvResultadosBusqueda.setAdapter(adapter);
    }

    private void actualizarVisibilidad(boolean estaVacia) {
        binding.tvSinResultados.setVisibility(estaVacia ? View.VISIBLE : View.GONE);
        binding.rvResultadosBusqueda.setVisibility(estaVacia ? View.GONE : View.VISIBLE);
    }

    private void configurarSwipeEliminar() {
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) { return false; }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int pos = viewHolder.getAdapterPosition();
                if (pos < 0 || pos >= listaFiltradaActual.size()) return;

                Coche coche = listaFiltradaActual.get(pos);
                if (binding.tabLayout.getSelectedTabPosition() == 0) {
                    viewModel.eliminarVistoRecientementeIndependiente(coche);
                    Toast.makeText(getContext(), "Historial actualizado", Toast.LENGTH_SHORT).show();
                } else {
                    viewModel.eliminarFavoritoIndependiente(coche);
                    Toast.makeText(getContext(), "Favorito eliminado", Toast.LENGTH_SHORT).show();
                }
            }
        };
        new ItemTouchHelper(simpleCallback).attachToRecyclerView(binding.rvResultadosBusqueda);
    }

    private void configurarTabs() {
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) viewModel.cargarHistorialVistos();
                else viewModel.cargarFavoritosUsuario();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}