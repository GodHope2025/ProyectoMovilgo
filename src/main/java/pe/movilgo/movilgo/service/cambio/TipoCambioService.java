package pe.movilgo.movilgo.service.cambio;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Conecta MovilGo con el servicio externo de tipo de cambio (HU-18).
 * Inglés muestra dólares (USD) y portugués reales (BRL); español no muestra conversión.
 * Las tasas se guardan 6 horas en memoria (caché) y, si el servicio falla, se usa un valor
 * de respaldo: la página nunca se cae por culpa de un tercero.
 */
@Service
public class TipoCambioService {

    static final Duration VIGENCIA = Duration.ofHours(6);
    static final Map<String, BigDecimal> RESPALDO = Map.of("USD", new BigDecimal("0.29"), "BRL", new BigDecimal("1.64"));
    private static final Map<String, String> SIMBOLOS = Map.of("USD", "US$", "BRL", "R$");
    private static final Logger LOG = LoggerFactory.getLogger(TipoCambioService.class);

    private final ProveedorTasas proveedor;
    private final Clock reloj;
    private TasasPublicadas vigentes;
    private Instant consultadas;

    public TipoCambioService(ProveedorTasas proveedor, Clock reloj) {
        this.proveedor = proveedor;
        this.reloj = reloj;
    }

    /** Moneda de referencia según el idioma: en = USD, pt = BRL, otro = ninguna. */
    public static Optional<String> monedaDe(Locale idioma) {
        if (idioma == null) {
            return Optional.empty();
        }
        return switch (idioma.getLanguage()) {
            case "en" -> Optional.of("USD");
            case "pt" -> Optional.of("BRL");
            default -> Optional.empty();
        };
    }

    /** Tipo de cambio para el idioma del usuario, o vacío si el idioma es español. */
    public Optional<TipoCambio> para(Locale idioma) {
        return monedaDe(idioma).map(this::tipoCambio);
    }

    /** Tipo de cambio de una moneda soportada (USD o BRL), para la API REST. */
    public Optional<TipoCambio> de(String moneda) {
        String codigo = moneda == null ? "" : moneda.toUpperCase(Locale.ROOT);
        return SIMBOLOS.containsKey(codigo) ? Optional.of(tipoCambio(codigo)) : Optional.empty();
    }

    TipoCambio tipoCambio(String moneda) {
        TasasPublicadas tasas = tasas();
        BigDecimal tasa = tasas == null ? null : tasas.tasas().get(moneda);
        if (tasa == null) {
            return new TipoCambio(moneda, SIMBOLOS.get(moneda), RESPALDO.get(moneda), (LocalDate) null, true);
        }
        return new TipoCambio(moneda, SIMBOLOS.get(moneda), tasa, tasas.fecha(), false);
    }

    private synchronized TasasPublicadas tasas() {
        Instant ahora = reloj.instant();
        boolean vencidas = consultadas == null || consultadas.plus(VIGENCIA).isBefore(ahora);
        if (vencidas) {
            try {
                vigentes = proveedor.consultar();
                consultadas = ahora;
            } catch (RuntimeException e) {
                LOG.warn("Tipo de cambio no disponible, se usa el valor de respaldo: {}", e.getMessage());
                consultadas = ahora.minus(VIGENCIA).plus(Duration.ofMinutes(10));   // reintenta en 10 minutos
            }
        }
        return vigentes;
    }
}
