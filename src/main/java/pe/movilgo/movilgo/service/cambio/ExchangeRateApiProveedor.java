package pe.movilgo.movilgo.service.cambio;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Cliente HTTP del servicio público ExchangeRate-API (open.er-api.com, gratuito y sin clave).
 * Usa tiempos límite cortos para que una caída del tercero nunca bloquee nuestras páginas.
 */
@Component
public class ExchangeRateApiProveedor implements ProveedorTasas {

    private static final Duration TIEMPO_LIMITE = Duration.ofSeconds(3);
    private static final ZoneId LIMA = ZoneId.of("America/Lima");

    private final RestClient cliente;

    public ExchangeRateApiProveedor(@Value("${movilgo.cambio.url:https://open.er-api.com/v6/latest/PEN}") String url) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(TIEMPO_LIMITE);
        fabrica.setReadTimeout(TIEMPO_LIMITE);
        this.cliente = RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
    }

    @Override
    public TasasPublicadas consultar() {
        Map<String, Object> respuesta = cliente.get().retrieve().body(new ParameterizedTypeReference<Map<String, Object>>() { });
        if (respuesta == null || !"success".equals(respuesta.get("result"))) {
            throw new IllegalStateException("El servicio de tipo de cambio no respondió correctamente");
        }
        Map<String, BigDecimal> tasas = new HashMap<>();
        if (respuesta.get("rates") instanceof Map<?, ?> rates) {
            rates.forEach((moneda, valor) -> {
                if (valor instanceof Number n) {
                    tasas.put(String.valueOf(moneda), new BigDecimal(n.toString()));
                }
            });
        }
        LocalDate fecha = respuesta.get("time_last_update_unix") instanceof Number segundos
                ? Instant.ofEpochSecond(segundos.longValue()).atZone(LIMA).toLocalDate()
                : LocalDate.now(LIMA);
        return new TasasPublicadas(tasas, fecha);
    }
}
