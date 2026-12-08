package pe.movilgo.movilgo.service.cambio;

/**
 * Fuente de tasas de cambio. La interfaz separa la aplicación del servicio externo concreto:
 * se puede cambiar de proveedor (o simularlo en las pruebas) sin tocar el resto del código.
 */
public interface ProveedorTasas {

    /** Consulta las tasas vigentes con base en soles (PEN). Lanza una excepción si el servicio falla. */
    TasasPublicadas consultar();
}
