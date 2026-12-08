package pe.movilgo.movilgo.service.cambio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Tipo de cambio que se muestra al usuario. Es solo referencial: el cobro siempre es en soles
 * y, si paga con una tarjeta extranjera, la conversión la hace su banco.
 *
 * @param respaldo true si el servicio externo falló y se usa un valor aproximado guardado
 */
public record TipoCambio(String moneda, String simbolo, BigDecimal tasa, LocalDate fecha, boolean respaldo) {

    /** Convierte un monto en soles a la moneda del usuario, por ejemplo "US$ 91.85". */
    public String convertir(BigDecimal soles) {
        return simbolo + " " + soles.multiply(tasa).setScale(2, RoundingMode.HALF_UP);
    }
}
