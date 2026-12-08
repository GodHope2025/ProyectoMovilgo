package pe.movilgo.movilgo.model;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 * Categorías de la flota (HU-17). Se derivan del texto guardado en la base de datos,
 * así no hace falta migrar los datos de producción. El nombre visible se traduce con la
 * clave {@code categoria.<NOMBRE>} de messages*.properties.
 */
public enum Categoria {

    CAMIONETA("camionetas", "bi-truck-front-fill", "/img/vehiculos/hilux.webp"),
    BUS("buses", "bi-bus-front-fill", "/img/vehiculos/coaster.webp"),
    MINIVAN("minivans", "bi-people-fill", "/img/vehiculos/h1.webp"),
    AUTO("autos", "bi-car-front-fill", "/img/vehiculos/accent.webp"),
    SCOOTER("scooters", "bi-scooter", "/img/vehiculos/scooter.webp");

    private final String slug;
    private final String icono;
    private final String imagen;

    Categoria(String slug, String icono, String imagen) {
        this.slug = slug;
        this.icono = icono;
        this.imagen = imagen;
    }

    public String getSlug() { return slug; }
    public String getIcono() { return icono; }
    public String getImagen() { return imagen; }

    /** Clave del nombre traducido, por ejemplo categoria.BUS. */
    public String getClave() { return "categoria." + name(); }

    /** Convierte el texto libre de la base ("Bus de personal") en una categoría. */
    public static Categoria desde(String texto) {
        String t = texto == null ? "" : texto.toLowerCase(Locale.ROOT);
        if (t.contains("bus")) {
            return BUS;
        }
        if (t.contains("minivan") || t.contains("van")) {
            return MINIVAN;
        }
        if (t.contains("scooter")) {
            return SCOOTER;
        }
        if (t.contains("auto") || t.contains("sedan")) {
            return AUTO;
        }
        return CAMIONETA;
    }

    /** Busca una categoría por su dirección web (/catalogo/buses). */
    public static Optional<Categoria> porSlug(String slug) {
        return Arrays.stream(values()).filter(c -> c.slug.equalsIgnoreCase(slug)).findFirst();
    }
}
