package es.iesagora.proyecto_intermodular.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Coche implements Serializable {

    private Integer id;
    private String marca;
    private String modelo;
    private int precio;
    private int km;
    private String anio;
    private String combustible;
    private String provincia;
    private String descripcion;
    private String telefono_contacto;

    @SerializedName("imagen_url")
    private String imagenUrl;

    @SerializedName("propietario_id")
    private String propietarioId;

    @SerializedName("isFavorito")
    private boolean isFavorito;

    @SerializedName("puntuacion")
    private float puntuacion;

    @SerializedName("visto_recientemente")
    private boolean vistoRecientemente;

    public Coche() {}

    public String getNombreCompleto() {
        return (marca != null ? marca : "") + " " + (modelo != null ? modelo : "");
    }

    public String getPrecioFormateado() {
        return precio + " €";
    }

    public String getKmFormateado() {
        return km + " km";
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public int getPrecio() { return precio; }
    public void setPrecio(int precio) { this.precio = precio; }

    public int getKm() { return km; }
    public void setKm(int km) { this.km = km; }

    public String getAnio() { return anio; }
    public void setAnio(String anio) { this.anio = anio; }

    public String getCombustible() { return combustible; }
    public void setCombustible(String combustible) { this.combustible = combustible; }

    public String getProvincia() { return provincia; }
    public void setProvincia(String provincia) { this.provincia = provincia; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getImagenUrl() { return imagenUrl; }

    public String getTelefonoContacto() { return telefono_contacto; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }

    public String getPropietarioId() { return propietarioId; }
    public void setPropietarioId(String propietarioId) { this.propietarioId = propietarioId; }

    public boolean isFavorito() { return isFavorito; }
    public void setFavorito(boolean favorito) { isFavorito = favorito; }

    public float getPuntuacion() { return puntuacion; }
    public void setPuntuacion(float puntuacion) { this.puntuacion = puntuacion; }

    public boolean isVistoRecientemente() { return vistoRecientemente; }
    public void setVistoRecientemente(boolean vistoRecientemente) { this.vistoRecientemente = vistoRecientemente; }

    public void setTelefonoContacto(String telefono_contacto) { this.telefono_contacto = telefono_contacto; }
}