package es.iesagora.proyecto_intermodular.data;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import es.iesagora.proyecto_intermodular.model.Coche;

public class HistorialManager {
    private static final String PREF_NAME = "pref_vistos_recientemente";
    private static final String KEY_LISTA_VISTOS = "lista_vistos";
    private static final String KEY_LISTA_FAVORITOS = "lista_favoritos";

    public static void guardarCocheEnHistorial(Context context, Coche coche) {
        List<Coche> lista = obtenerHistorial(context);
        lista.removeIf(c -> c.getId() == coche.getId());
        lista.add(0, coche);
        if (lista.size() > 20) lista = lista.subList(0, 20);

        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LISTA_VISTOS, new Gson().toJson(lista)).apply();
    }

    public static List<Coche> obtenerHistorial(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_LISTA_VISTOS, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<ArrayList<Coche>>() {}.getType();
        return new Gson().fromJson(json, type);
    }

    public static void actualizarFavoritoLocal(Context context, Coche coche) {
        List<Coche> favoritos = obtenerFavoritos(context);
        favoritos.removeIf(c -> c.getId() == coche.getId());

        if (coche.isFavorito()) {
            favoritos.add(coche);
        }

        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LISTA_FAVORITOS, new Gson().toJson(favoritos)).apply();
    }

    public static List<Coche> obtenerFavoritos(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_LISTA_FAVORITOS, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<ArrayList<Coche>>() {}.getType();
        return new Gson().fromJson(json, type);
    }
}