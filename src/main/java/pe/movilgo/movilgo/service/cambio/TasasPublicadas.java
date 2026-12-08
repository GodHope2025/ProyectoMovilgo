package pe.movilgo.movilgo.service.cambio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/** Tasas de cambio publicadas por el servicio externo: cuántas unidades de cada moneda vale 1 sol. */
public record TasasPublicadas(Map<String, BigDecimal> tasas, LocalDate fecha) {
}
