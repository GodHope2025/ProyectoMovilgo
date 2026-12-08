package pe.movilgo.movilgo.service.comprobante;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.util.Locale;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.test.util.ReflectionTestUtils;

import pe.movilgo.movilgo.model.Cliente;
import pe.movilgo.movilgo.model.MetodoPago;
import pe.movilgo.movilgo.model.Pago;
import pe.movilgo.movilgo.model.Reserva;
import pe.movilgo.movilgo.model.Rol;
import pe.movilgo.movilgo.model.TipoDocumento;
import pe.movilgo.movilgo.model.Usuario;
import pe.movilgo.movilgo.model.Vehiculo;

/** Boleta en PDF (HU-21): sale en el idioma elegido, con número, descuento e IGV. */
class ComprobanteServiceTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 12, 10);

    private ComprobanteService servicio;
    private Pago pago;

    @BeforeEach
    void preparar() {
        ResourceBundleMessageSource mensajes = new ResourceBundleMessageSource();
        mensajes.setBasename("messages");
        mensajes.setDefaultEncoding("UTF-8");
        mensajes.setFallbackToSystemLocale(false);
        servicio = new ComprobanteService(mensajes);

        Cliente minera = new Cliente(TipoDocumento.RUC, "20456789123", "Minera Andina S.A.C.", "987654321", null,
                new Usuario("compras@minera.pe", "hash", Rol.CLIENTE));
        Vehiculo hilux = new Vehiculo("Toyota", "Hilux 4x4", "Camioneta", new BigDecimal("300.00"));
        // 3 días a S/ 300 = S/ 900 con 5 % de descuento de empresa = S/ 855
        Reserva reserva = new Reserva(minera, hilux, INICIO, INICIO.plusDays(2), new BigDecimal("855.00"), INICIO.atTime(9, 0));
        ReflectionTestUtils.setField(reserva, "idReserva", 41L);
        pago = new Pago(reserva, new BigDecimal("855.00"), MetodoPago.TRANSFERENCIA, INICIO.atTime(9, 5), "MG-1A2B3C4D");
        ReflectionTestUtils.setField(pago, "idPago", 12L);
    }

    private String textoDe(Locale idioma) {
        byte[] pdf = servicio.boleta(pago, idioma);
        assertThat(new String(pdf, 0, 8, Charset.forName("windows-1252"))).isEqualTo("%PDF-1.4");
        return new String(pdf, Charset.forName("windows-1252"));
    }

    @Test
    void boletaEnEspanolConDescuentoEIgv() {
        assertThat(ComprobanteService.numero(pago)).isEqualTo("B001-00000012");
        assertThat(textoDe(Locale.of("es")))
                .contains("(BOLETA DE VENTA)", "(B001-00000012)", "(Minera Andina S.A.C.)", "(RUC 20456789123)")
                .contains("(Descuento del plan)", "(- S/ 45.00)", "(S/ 900.00)")
                .contains("(S/ 724.58)", "(S/ 130.42)", "(S/ 855.00)")
                .contains("(Transferencia bancaria)", "(MG-1A2B3C4D)", "(Documento simulado)");
    }

    @Test
    void boletaEnInglesYPortugues() {
        assertThat(textoDe(Locale.ENGLISH)).contains("(SALES RECEIPT)", "(Plan discount)", "(Simulated document)");
        assertThat(textoDe(Locale.of("pt"))).contains("(RECIBO DE VENDA)", "(Transferência bancária)", "(Documento simulado)");
    }

    @Test
    void sinDescuentoNoApareceLaFila() {
        ReflectionTestUtils.setField(pago.getReserva(), "montoTotal", new BigDecimal("900.00"));
        assertThat(textoDe(Locale.of("es"))).doesNotContain("Descuento del plan").contains("(S/ 900.00)");
    }
}
