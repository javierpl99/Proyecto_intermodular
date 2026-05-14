package es.iesagora.proyecto_intermodular.viewmodel;

import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import es.iesagora.proyecto_intermodular.model.Coche;
import es.iesagora.proyecto_intermodular.data.SupabaseService;
import es.iesagora.proyecto_intermodular.network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CocheViewModel extends ViewModel {
    private final String API_KEY = "sb_publishable_hIMzT4GDlAxqpU2HygTPyQ_GJYKqF5U";
    private final String BASE_URL = "https://nftqutenizehjsiiisvs.supabase.co/";
    private final SupabaseService apiService;
    private final MutableLiveData<List<Coche>> coches = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Coche>> anunciosPublicadosSesion = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Coche>> favoritosUsuario = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Coche>> vistosRecientementeUsuario = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> rolUsuario = new MutableLiveData<>("usuario");
    private final MutableLiveData<String> emailUsuario = new MutableLiveData<>("");
    private final MutableLiveData<String> nombreUsuario = new MutableLiveData<>("");
    private final MutableLiveData<String> apellidosUsuario = new MutableLiveData<>("");
    private final MutableLiveData<String> telefonoUsuario = new MutableLiveData<>("");
    private final MutableLiveData<String> cpUsuario = new MutableLiveData<>("");

    private final MutableLiveData<List<Map<String, Object>>> todosLosPerfiles = new MutableLiveData<>(new ArrayList<>());

    private String userId;
    private String authToken;

    public CocheViewModel() {
        apiService = RetrofitClient.getClient(BASE_URL).create(SupabaseService.class);
    }

    public LiveData<List<Coche>> getCoches() { return coches; }
    public LiveData<List<Coche>> getAnunciosPublicadosSesion() { return anunciosPublicadosSesion; }
    public LiveData<List<Coche>> getFavoritosUsuario() { return favoritosUsuario; }
    public LiveData<List<Coche>> getVistosRecientementeUsuario() { return vistosRecientementeUsuario; }
    public LiveData<String> getRolUsuario() { return rolUsuario; }
    public LiveData<String> getNombreUsuario() { return nombreUsuario; }
    public LiveData<String> getEmailUsuario() { return emailUsuario; }
    public LiveData<String> getApellidosUsuario() { return apellidosUsuario; }
    public LiveData<String> getTelefonoUsuario() { return telefonoUsuario; }
    public LiveData<String> getCpUsuario() { return cpUsuario; }
    public LiveData<List<Map<String, Object>>> getTodosLosPerfiles() { return todosLosPerfiles; }

    public void setUserId(String id) { this.userId = id; }
    public void setAuthToken(String token) { this.authToken = token; }
    public void setEmailUsuario(String email) { emailUsuario.setValue(email); }

    public void loginDirectoGoogle(String email, Runnable onSuccess) {
        this.emailUsuario.setValue(email);
        apiService.obtenerPerfilPorEmail(API_KEY, "Bearer " + API_KEY, "eq." + email).enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Map<String, Object> p = response.body().get(0);
                    userId = String.valueOf(p.get("id"));
                    rolUsuario.postValue(String.valueOf(p.get("role")));
                    nombreUsuario.postValue(String.valueOf(p.get("nombre")));
                    onSuccess.run();
                } else {
                    registrarPerfilAutomatico(email, onSuccess);
                }
            }
            @Override public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) { Log.e("VM", "Error Google Auth", t); }
        });
    }

    public void registrarUsuario(String nombre, String email, String pass, Runnable onSuccess, Runnable onError) {
        Map<String, String> authData = new HashMap<>();
        authData.put("email", email);
        authData.put("password", pass);

        apiService.registrarUsuarioAuth(API_KEY, "Bearer " + API_KEY, authData).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> userMap = (Map<String, Object>) response.body().get("user");
                    String uid = String.valueOf(userMap.get("id"));
                    registrarPerfilCompleto(uid, nombre, email, onSuccess);
                } else { onError.run(); }
            }
            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) { onError.run(); }
        });
    }

    public void verificarRolYEntrar(String uid, String token, Runnable onComplete) {
        this.userId = uid; this.authToken = token;
        apiService.obtenerPerfil(API_KEY, "Bearer " + token, "eq." + uid).enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Map<String, Object> p = response.body().get(0);
                    userId = uid;
                    if (p.get("role") != null) rolUsuario.postValue(String.valueOf(p.get("role")).trim().toLowerCase());
                    if (p.get("nombre") != null) nombreUsuario.postValue(String.valueOf(p.get("nombre")));
                    if (p.get("email") != null) emailUsuario.postValue(String.valueOf(p.get("email")));
                    if (p.get("apellidos") != null) apellidosUsuario.postValue(String.valueOf(p.get("apellidos")));
                    if (p.get("telefono") != null) telefonoUsuario.postValue(String.valueOf(p.get("telefono")));
                    if (p.get("codigo_postal") != null) cpUsuario.postValue(String.valueOf(p.get("codigo_postal")));

                    cargarMisAnuncios();
                    cargarFavoritosUsuario();
                    cargarHistorialVistos();
                }
                onComplete.run();
            }
            @Override public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) { onComplete.run(); }
        });
    }

    private void registrarPerfilAutomatico(String email, Runnable onComplete) {
        Map<String, Object> p = new HashMap<>();
        p.put("email", email);
        p.put("nombre", email.split("@")[0]);
        p.put("role", "usuario");
        apiService.crearPerfil(API_KEY, "Bearer " + API_KEY, p).enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> call, Response<Void> r) { onComplete.run(); }
            @Override public void onFailure(Call<Void> call, Throwable t) { onComplete.run(); }
        });
    }

    private void registrarPerfilCompleto(String uid, String nombre, String email, Runnable onComplete) {
        Map<String, Object> p = new HashMap<>();
        p.put("id", uid);
        p.put("nombre", nombre);
        p.put("email", email);
        p.put("role", "usuario");

        apiService.crearPerfil(API_KEY, "Bearer " + API_KEY, p).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> r) {
                if (r.isSuccessful()) {
                    userId = uid;
                    nombreUsuario.postValue(nombre);
                    emailUsuario.postValue(email);
                    rolUsuario.postValue("usuario");

                    Log.d("VM", "Perfil creado con nombre: " + nombre);
                }
                onComplete.run();
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e("VM", "Error al crear perfil", t);
                onComplete.run();
            }
        });
    }

    public void guardarPerfilEnSupabase(Map<String, Object> datos) {
        if (userId == null) return;
        apiService.actualizarPerfil(API_KEY, "Bearer " + API_KEY, "eq." + userId, datos).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> r) {
                if (r.isSuccessful()) {
                    if (datos.containsKey("nombre")) nombreUsuario.postValue((String) datos.get("nombre"));
                    if (datos.containsKey("apellidos")) apellidosUsuario.postValue((String) datos.get("apellidos"));
                    if (datos.containsKey("telefono")) telefonoUsuario.postValue((String) datos.get("telefono"));
                    if (datos.containsKey("codigo_postal")) cpUsuario.postValue((String) datos.get("codigo_postal"));
                }
            }
            @Override public void onFailure(Call<Void> call, Throwable t) { Log.e("VM", "Error perfil", t); }
        });
    }

    public void cargarCochesDesdeSupabase() {
        apiService.obtenerCoches(API_KEY, "Bearer " + API_KEY, "*").enqueue(new Callback<List<Coche>>() {
            @Override public void onResponse(Call<List<Coche>> call, Response<List<Coche>> r) {
                if (r.isSuccessful()) coches.postValue(r.body());
            }
            @Override public void onFailure(Call<List<Coche>> call, Throwable t) { Log.e("VM", "Error coches", t); }
        });
    }

    public void cargarMisAnuncios() {
        if (userId == null) return;
        apiService.obtenerMisCoches(API_KEY, "Bearer " + API_KEY, "eq." + userId).enqueue(new Callback<List<Coche>>() {
            @Override
            public void onResponse(Call<List<Coche>> call, Response<List<Coche>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    anunciosPublicadosSesion.postValue(response.body());
                }
            }
            @Override public void onFailure(Call<List<Coche>> call, Throwable t) { Log.e("VM", "Error mis anuncios", t); }
        });
    }

    public void actualizarPuntuacion(Coche coche, float rating) {
        Map<String, Object> body = new HashMap<>();
        body.put("puntuacion", rating);
        apiService.actualizarCoche(API_KEY, "Bearer " + API_KEY, "eq." + coche.getId(), body)
                .enqueue(new Callback<Void>() {
                    @Override public void onResponse(Call<Void> call, Response<Void> r) {}
                    @Override public void onFailure(Call<Void> call, Throwable t) {}
                });
    }

    public void publicarAnuncioEnSupabase(Coche nuevo) {
        if (userId != null) nuevo.setPropietarioId(userId);
        apiService.insertarAnuncio(API_KEY, "Bearer " + API_KEY, nuevo).enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> call, Response<Void> r) {
                if (r.isSuccessful()) {
                    cargarMisAnuncios();
                    cargarCochesDesdeSupabase();
                }
            }
            @Override public void onFailure(Call<Void> call, Throwable t) { Log.e("VM", "Error publicar", t); }
        });
    }

    public void agregarAFavoritos(Coche coche) {
        if (userId == null) return;
        Map<String, Object> body = new HashMap<>();
        body.put("usuario_id", userId);
        body.put("coche_id", coche.getId());

        apiService.añadirFavorito(API_KEY, "Bearer " + API_KEY, body).enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> call, Response<Void> r) {
                if (r.isSuccessful()) cargarFavoritosUsuario();
            }
            @Override public void onFailure(Call<Void> call, Throwable t) {}
        });
    }

    public void eliminarFavoritoIndependiente(Coche c) {
        if (userId == null) return;
        apiService.eliminarFavorito(API_KEY, "Bearer " + API_KEY, "eq." + userId, "eq." + c.getId())
                .enqueue(new Callback<Void>() {
                    @Override public void onResponse(Call<Void> call, Response<Void> r) {
                        if (r.isSuccessful()) cargarFavoritosUsuario();
                    }
                    @Override public void onFailure(Call<Void> call, Throwable t) {}
                });
    }

    public void cargarFavoritosUsuario() {
        if (userId == null) return;
        apiService.obtenerFavoritosUsuario(API_KEY, "Bearer " + API_KEY, "eq." + userId, "*,coches(*)").enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Coche> lista = transformarRespuestaACoches(response.body());
                    for (Coche c : lista) c.setFavorito(true);
                    favoritosUsuario.postValue(lista);
                }
            }
            @Override public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {}
        });
    }

    public void registrarVistoRecienteIndependiente(Coche coche) {
        if (userId == null) return;
        Map<String, Object> body = new HashMap<>();
        body.put("usuario_id", userId);
        body.put("coche_id", coche.getId());

        apiService.añadirVistoReciente(API_KEY, "Bearer " + API_KEY, body).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) cargarHistorialVistos();
            }
            @Override public void onFailure(Call<Void> call, Throwable t) { Log.e("VM", "Error al guardar visto", t); }
        });
    }

    public void eliminarVistoRecientementeIndependiente(Coche c) {
        if (userId == null) return;
        apiService.eliminarVistoReciente(API_KEY, "Bearer " + API_KEY, "eq." + userId, "eq." + c.getId())
                .enqueue(new Callback<Void>() {
                    @Override public void onResponse(Call<Void> call, Response<Void> r) {
                        if (r.isSuccessful()) cargarHistorialVistos();
                    }
                    @Override public void onFailure(Call<Void> call, Throwable t) {}
                });
    }

    public void cargarHistorialVistos() {
        if (userId == null) return;
        apiService.obtenerVistosUsuario(API_KEY, "Bearer " + API_KEY, "eq." + userId, "*,coches(*)", "fecha_visto.desc").enqueue(new Callback<List<Map<String, Object>>>() {
            @Override public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> r) {
                if (r.isSuccessful() && r.body() != null) {
                    List<Coche> lista = transformarRespuestaACoches(r.body());
                    vistosRecientementeUsuario.postValue(lista);
                }
            }
            @Override public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {}
        });
    }

    private List<Coche> transformarRespuestaACoches(List<Map<String, Object>> respuesta) {
        List<Coche> listaCoches = new ArrayList<>();
        for (Map<String, Object> item : respuesta) {
            Object cocheObj = item.get("coches");
            if (cocheObj instanceof Map) {
                Map<String, Object> data = (Map<String, Object>) cocheObj;
                Coche c = new Coche();

                if (data.get("id") != null) c.setId(((Double) data.get("id")).intValue());
                c.setMarca((String) data.get("marca"));
                c.setModelo((String) data.get("modelo"));
                if (data.get("precio") != null) c.setPrecio(((Double) data.get("precio")).intValue());
                if (data.get("km") != null) c.setKm(((Double) data.get("km")).intValue());
                c.setAnio((String) data.get("anio"));
                c.setCombustible((String) data.get("combustible"));
                c.setProvincia((String) data.get("provincia"));
                c.setDescripcion((String) data.get("descripcion"));
                c.setImagenUrl((String) data.get("imagen_url"));

                listaCoches.add(c);
            }
        }
        return listaCoches;
    }

    public void adminEliminarUsuario(String id) {
        apiService.eliminarPerfil(API_KEY, "Bearer " + API_KEY, "eq." + id).enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> call, Response<Void> r) {
                if (r.isSuccessful()) cargarTodosLosUsuarios();
            }
            @Override public void onFailure(Call<Void> call, Throwable t) { Log.e("VM", "Error borrar user", t); }
        });
    }

    public void adminCrearUsuario(String nombre, String email, String password) {
        registrarUsuario(nombre, email, password, () -> {
            Log.d("VM", "Admin creó usuario");
            cargarTodosLosUsuarios();
        }, () -> Log.e("VM", "Error admin crear"));
    }

    public void cargarTodosLosUsuarios() {
        apiService.obtenerTodosLosPerfiles(API_KEY, "Bearer " + API_KEY).enqueue(new Callback<List<Map<String, Object>>>() {
            @Override public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> r) {
                if (r.isSuccessful()) todosLosPerfiles.postValue(r.body());
            }
            @Override public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {}
        });
    }

    public void eliminarCocheAdmin(String id) {
        apiService.eliminarCoche(API_KEY, "Bearer " + API_KEY, "eq." + id).enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> call, Response<Void> r) { if (r.isSuccessful()) cargarCochesDesdeSupabase(); }
            @Override public void onFailure(Call<Void> call, Throwable t) {}
        });
    }

    public void cambiarContrasena(String nuevaPassword) {
        if (authToken == null) {
            Log.e("VM", "Error: No hay token de sesión para cambiar la contraseña");
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("password", nuevaPassword);

        apiService.actualizarPassword(API_KEY, "Bearer " + authToken, body).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Log.d("VM", "Contraseña actualizada correctamente en Supabase Auth");
                } else {
                    Log.e("VM", "Error al actualizar contraseña: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e("VM", "Error de red al cambiar contraseña", t);
            }
        });
    }

    public void setDatosUsuario(String nombre, String email) {
        nombreUsuario.postValue(nombre);
        emailUsuario.postValue(email);
    }

    public void limpiarDatosSesion() {
        rolUsuario.setValue("usuario"); emailUsuario.setValue(""); nombreUsuario.setValue("");
        apellidosUsuario.setValue(""); telefonoUsuario.setValue(""); cpUsuario.setValue("");
        userId = null; authToken = null;
        anunciosPublicadosSesion.setValue(new ArrayList<>());
        favoritosUsuario.setValue(new ArrayList<>());
        vistosRecientementeUsuario.setValue(new ArrayList<>());
    }
}