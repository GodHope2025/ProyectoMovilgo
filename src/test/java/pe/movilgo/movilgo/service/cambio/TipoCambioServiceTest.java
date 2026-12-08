package pe.movilgo.movilgo.service.cambio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Conexión con el servicio externo de tipo de cambio (HU-18): caché, respaldo y conversión. */
class TipoCambioServiceTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 12, 7);

    private ProveedorTasas proveedor;
    private MutableClock reloj;
    private TipoCambioService servicio;

    @BeforeEach
    void preparar() {
        proveedor = mock(ProveedorTasas.class);
        reloj = new MutableClock(Instant.parse("2026-12-08T15:00:00Z"));
        servicio = new TipoCambioService(proveedor, reloj);
    }

    @Test
    void inglesUsaDolaresYPortuguesReales() {
        assertThat(TipoCambioService.monedaDe(Locale.ENGLISH)).contains("USD");
        assertThat(TipoCambioService.monedaDe(Locale.of("pt", "BR"))).contains("BRL");
        assertThat(TipoCambioService.monedaDe(Locale.of("es"))).isEmpty();
    }

    @Test
    void conviertePrecioEnSolesConLaTasaDelServicio() {
        when(proveedor.consultar()).thenReturn(new TasasPublicadas(Map.of("USD", new BigDecimal("0.287029")), FECHA));
        TipoCambio cambio = servicio.para(Locale.ENGLISH).orElseThrow();
        assertThat(cambio.convertir(new BigDecimal("320.00"))).isEqualTo("US$ 91.85");
        assertThat(cambio.fecha()).isEqualTo(FECHA);
        assertThat(cambio.respaldo()).isFalse();
    }

    @Test
    void guardaLasTasasSeisHorasEnCache() {
        when(proveedor.consultar()).thenReturn(new TasasPublicadas(Map.of("USD", new BigDecimal("0.29")), FECHA));
        servicio.para(Locale.ENGLISH);
        reloj.avanzarHoras(5);
        servicio.para(Locale.ENGLISH);
        verify(proveedor, times(1)).consultar();
        reloj.avanzarHoras(2);
        servicio.para(Locale.ENGLISH);
        verify(proveedor, times(2)).consultar();
    }

    @Test
    void siElServicioFallaUsaElValorDeRespaldo() {
        when(proveedor.consultar()).thenThrow(new IllegalStateException("sin conexión"));
        TipoCambio cambio = servicio.para(Locale.of("pt")).orElseThrow();
        assertThat(cambio.respaldo()).isTrue();
        assertThat(cambio.tasa()).isEqualByComparingTo(TipoCambioService.RESPALDO.get("BRL"));
        assertThat(cambio.convertir(new BigDecimal("100"))).startsWith("R$ ");
    }

    @Test
    void monedaNoSoportadaNoDevuelveCambio() {
        assertThat(servicio.de("EUR")).isEmpty();
    }

    /** Reloj que se puede adelantar en las pruebas. */
    private static final class MutableClock extends Clock {
        private Instant ahora;

        MutableClock(Instant ahora) {
            this.ahora = ahora;
        }

        void avanzarHoras(long horas) {
            ahora = ahora.plusSeconds(horas * 3600);
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("America/Lima");
        }

        @Override
        public Clock withZone(ZoneId zona) {
            return this;
        }

        @Override
        public Instant instant() {
            return ahora;
        }
    }
}
