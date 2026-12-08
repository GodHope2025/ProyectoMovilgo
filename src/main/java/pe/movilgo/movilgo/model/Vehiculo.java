package pe.movilgo.movilgo.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "vehiculo")
public class Vehiculo {

    /** Parte del nombre del modelo y archivo de su foto (HU-20 amplía la flota). */
    private static final Map<String, String> FOTOS = new LinkedHashMap<>();

    static {
        FOTOS.put("hilux", "hilux");
        FOTOS.put("l200", "l200");
        FOTOS.put("frontier", "frontier");
        FOTOS.put("land cruiser", "landcruiser");
        FOTOS.put("coaster", "coaster");
        FOTOS.put("county", "county");
        FOTOS.put("paradiso", "paradiso");
        FOTOS.put("h-1", "h1");
        FOTOS.put("sprinter", "sprinter");
        FOTOS.put("hiace", "hiace");
        FOTOS.put("accent", "accent");
        FOTOS.put("yaris", "yaris");
        FOTOS.put("tucson", "tucson");
        FOTOS.put("scooter", "scooter");
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idVehiculo;

    @Column(nullable = false, length = 40)
    private String marca;

    @Column(nullable = false, length = 40)
    private String modelo;

    @Column(nullable = false, length = 40)
    private String categoria;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioDia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoVehiculo estado = EstadoVehiculo.DISPONIBLE;

    @Version            // bloqueo optimista: detecta modificaciones simultáneas (RN-02)
    private Integer version;

    protected Vehiculo() {
    }

    public Vehiculo(String marca, String modelo, String categoria, BigDecimal precioDia) {
        this.marca = marca;
        this.modelo = modelo;
        this.categoria = categoria;
        this.precioDia = precioDia;
    }

    public Long getIdVehiculo() { return idVehiculo; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public String getCategoria() { return categoria; }
    public BigDecimal getPrecioDia() { return precioDia; }
    public EstadoVehiculo getEstado() { return estado; }
    public void setEstado(EstadoVehiculo estado) { this.estado = estado; }
    public Integer getVersion() { return version; }

    /** Foto del catálogo (static/img/vehiculos). Si no hay foto, la vista muestra el ícono de la categoría. */
    public String getImagen() {
        String m = modelo == null ? "" : modelo.toLowerCase(Locale.ROOT);
        return FOTOS.entrySet().stream()
                .filter(foto -> m.contains(foto.getKey()))
                .map(foto -> "/img/vehiculos/" + foto.getValue() + ".webp")
                .findFirst()
                .orElse(null);
    }

    /** Categoría normalizada de la flota (HU-17). */
    public Categoria getTipo() {
        return Categoria.desde(categoria);
    }

    /** Ícono de Bootstrap Icons según la categoría. */
    public String getIcono() {
        return getTipo().getIcono();
    }
}
