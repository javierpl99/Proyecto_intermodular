package es.iesagora.proyecto_intermodular.data;

import java.util.List;
import java.util.Map;
import es.iesagora.proyecto_intermodular.model.Coche;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.PUT;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface SupabaseService {

    @POST("auth/v1/signup")
    Call<Map<String, Object>> registrarUsuarioAuth(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Body Map<String, String> body
    );

    @POST("auth/v1/token")
    Call<Map<String, Object>> loginUsuario(
            @Query("grant_type") String grantType,
            @Header("apikey") String apiKey,
            @Body Object userRequest
    );

    @PUT("auth/v1/user")
    Call<Void> actualizarPassword(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Body Map<String, String> body
    );

    @GET("rest/v1/perfiles")
    Call<List<Map<String, Object>>> obtenerPerfil(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Query(value = "id", encoded = true) String idFilter
    );

    @GET("rest/v1/perfiles")
    Call<List<Map<String, Object>>> obtenerPerfilPorEmail(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Query("email") String emailFilter
    );

    @GET("rest/v1/perfiles")
    Call<List<Map<String, Object>>> obtenerTodosLosPerfiles(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer
    );

    @PATCH("rest/v1/perfiles")
    Call<Void> actualizarPerfil(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Query(value = "id", encoded = true) String idFilter,
            @Body Map<String, Object> datos
    );

    @POST("rest/v1/perfiles")
    Call<Void> crearPerfil(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Body Map<String, Object> datos
    );

    @DELETE("rest/v1/perfiles")
    Call<Void> eliminarPerfil(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Query(value = "id", encoded = true) String idFilter
    );

    @GET("rest/v1/coches")
    Call<List<Coche>> obtenerCoches(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Query("select") String columnas
    );

    @GET("rest/v1/coches")
    Call<List<Coche>> obtenerMisCoches(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Query("propietario_id") String idFilter
    );

    @POST("rest/v1/coches")
    Call<Void> insertarAnuncio(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Body Coche nuevoCoche
    );

    @PATCH("rest/v1/coches")
    Call<Void> actualizarCoche(
            @Header("apikey") String apiKey,
            @Header("Authorization") String auth,
            @Query("id") String filter,
            @Body Map<String, Object> body
    );

    @DELETE("rest/v1/coches")
    Call<Void> eliminarCoche(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Query(value = "id", encoded = true) String idFilter
    );


    @POST("rest/v1/favoritos")
    Call<Void> añadirFavorito(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Body Map<String, Object> favoritoBody
    );

    @GET("rest/v1/favoritos")
    Call<List<Map<String, Object>>> obtenerFavoritosUsuario(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Query("usuario_id") String usuarioIdFilter,
            @Query("select") String joinCoches
    );

    @DELETE("rest/v1/favoritos")
    Call<Void> eliminarFavorito(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Query("usuario_id") String usuarioIdFilter,
            @Query("coche_id") String cocheIdFilter
    );

    @POST("rest/v1/vistos_recientemente")
    Call<Void> añadirVistoReciente(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Body Map<String, Object> vistoBody
    );

    @GET("rest/v1/vistos_recientemente")
    Call<List<Map<String, Object>>> obtenerVistosUsuario(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Query("usuario_id") String usuarioIdFilter,
            @Query("select") String joinCoches,
            @Query("order") String orden
    );

    @DELETE("rest/v1/vistos_recientemente")
    Call<Void> eliminarVistoReciente(
            @Header("apikey") String apiKey,
            @Header("Authorization") String bearer,
            @Query("usuario_id") String usuarioIdFilter,
            @Query("coche_id") String cocheIdFilter
    );
}