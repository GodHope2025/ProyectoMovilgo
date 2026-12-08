package pe.movilgo.movilgo.service.comprobante;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import pe.movilgo.movilgo.model.Cliente;
import pe.movilgo.movilgo.model.Pago;
import pe.movilgo.movilgo.model.Reserva;
import pe.movilgo.movilgo.model.Vehiculo;

/** Arma la boleta en PDF de un pago, en el idioma que eligió el cliente (HU-21). */
@Service
public class ComprobanteService {

    static final BigDecimal IGV = new BigDecimal("0.18");

    private static final int CARBON = 0x1F2523;
    private static final int AMBAR = 0xEF9F27;
    private static final int BLANCO = 0xFFFFFF;
    private static final int GRIS = 0x6B7280;
    private static final int GRIS_CLARO = 0xC9CDD2;
    private static final int FONDO = 0xF6F4EF;
    private static final int LINEA = 0xE5E7EB;
    private static final float IZQ = 48;
    private static final float DER = DocumentoPdf.ANCHO - 48;

    private final MessageSource mensajes;

    public ComprobanteService(MessageSource mensajes) {
        this.mensajes = mensajes;
    }

    /** Número de boleta con serie, como B001-00000012. */
    public static String numero(Pago pago) {
        return String.format(Locale.ROOT, "B001-%08d", pago.getIdPago());
    }

    public byte[] boleta(Pago pago, Locale idioma) {
        Reserva reserva = pago.getReserva();
        Cliente cliente = reserva.getCliente();
        Vehiculo vehiculo = reserva.getVehiculo();
        DateTimeFormatter fecha = DateTimeFormatter.ofPattern(t(idioma, "formato.fecha"), idioma);
        DateTimeFormatter fechaHora = DateTimeFormatter.ofPattern(t(idioma, "formato.fechaHora"), idioma);
        DocumentoPdf pdf = new DocumentoPdf();

        // Cabecera con el logo de las montañas
        pdf.rectangulo(0, 0, DocumentoPdf.ANCHO, 118, CARBON).rectangulo(0, 118, DocumentoPdf.ANCHO, 4, AMBAR);
        logo(pdf, IZQ, 29, 60);
        pdf.texto(124, 58, "MovilGo", true, 22, BLANCO)
                .texto(124 + DocumentoPdf.ancho("MovilGo ", true, 22), 58, "Perú", true, 22, AMBAR)
                .texto(124, 77, t(idioma, "boleta.giro"), false, 9.5f, GRIS_CLARO)
                .texto(124, 92, t(idioma, "boleta.ruc"), false, 9.5f, GRIS_CLARO);
        pdf.textoDerecha(DER, 52, mayusculas(t(idioma, "boleta.titulo"), idioma), true, 11, AMBAR)
                .textoDerecha(DER, 75, numero(pago), true, 18, BLANCO)
                .textoDerecha(DER, 93, t(idioma, "boleta.fechaEmision") + ": " + pago.getPagadoEn().format(fecha),
                        false, 9, GRIS_CLARO);

        // Datos del cliente
        float y = 160;
        seccion(pdf, y, t(idioma, "boleta.cliente"), idioma);
        dato(pdf, IZQ, y + 22, t(idioma, "boleta.nombre"), cliente.getNombre());
        dato(pdf, 330, y + 22, t(idioma, "boleta.documento"), cliente.getTipoDocumento().name() + " " + cliente.getNumeroDocumento());
        dato(pdf, IZQ, y + 58, t(idioma, "boleta.correo"), cliente.getUsuario().getCorreo());
        dato(pdf, 330, y + 58, t(idioma, "boleta.reserva"), "N.° " + reserva.getIdReserva());

        // Detalle del servicio
        y = 270;
        seccion(pdf, y, t(idioma, "boleta.detalle"), idioma);
        y += 12;
        pdf.rectangulo(IZQ, y, DER - IZQ, 24, CARBON)
                .texto(IZQ + 10, y + 16, t(idioma, "boleta.col.descripcion"), true, 9, BLANCO)
                .textoDerecha(370, y + 16, t(idioma, "boleta.col.dias"), true, 9, BLANCO)
                .textoDerecha(455, y + 16, t(idioma, "boleta.col.precio"), true, 9, BLANCO)
                .textoDerecha(DER - 10, y + 16, t(idioma, "boleta.col.importe"), true, 9, BLANCO);
        BigDecimal subtotal = vehiculo.getPrecioDia().multiply(BigDecimal.valueOf(reserva.getDias()));
        y += 42;
        List<String> descripcion = DocumentoPdf.partir(
                t(idioma, "boleta.alquiler", vehiculo.getMarca() + " " + vehiculo.getModelo()), true, 10.5f, 260);
        float fila = y;
        for (String linea : descripcion) {
            pdf.texto(IZQ + 10, fila, linea, true, 10.5f, CARBON);
            fila += 14;
        }
        String periodo = t(idioma, "boleta.periodo", reserva.getFechaInicio().format(fecha), reserva.getFechaFin().format(fecha));
        for (String linea : DocumentoPdf.partir(t(idioma, vehiculo.getTipo().getClave()) + " · " + periodo, false, 9, 260)) {
            pdf.texto(IZQ + 10, fila, linea, false, 9, GRIS);
            fila += 12;
        }
        pdf.textoDerecha(370, y, String.valueOf(reserva.getDias()), false, 10.5f, CARBON)
                .textoDerecha(455, y, soles(vehiculo.getPrecioDia()), false, 10.5f, CARBON)
                .textoDerecha(DER - 10, y, soles(subtotal), false, 10.5f, CARBON);
        y = fila + 4;
        pdf.linea(IZQ, y, DER, y, 0.8f, LINEA, false);
        BigDecimal descuento = subtotal.subtract(reserva.getMontoTotal());
        if (descuento.signum() > 0) {
            y += 22;
            pdf.texto(IZQ + 10, y, t(idioma, "boleta.descuento"), false, 10, CARBON)
                    .textoDerecha(DER - 10, y, "- " + soles(descuento), false, 10, CARBON);
            y += 12;
            pdf.linea(IZQ, y, DER, y, 0.8f, LINEA, false);
        }

        // Totales (IGV incluido en el precio) y datos del pago
        y += 26;
        BigDecimal total = reserva.getMontoTotal();
        BigDecimal gravada = total.divide(BigDecimal.ONE.add(IGV), 2, RoundingMode.HALF_UP);
        float xTotales = 340;
        pdf.texto(xTotales, y + 14, t(idioma, "boleta.gravada"), false, 9.5f, GRIS)
                .textoDerecha(DER - 10, y + 14, soles(gravada), false, 9.5f, CARBON)
                .texto(xTotales, y + 32, t(idioma, "boleta.igv"), false, 9.5f, GRIS)
                .textoDerecha(DER - 10, y + 32, soles(total.subtract(gravada)), false, 9.5f, CARBON)
                .rectanguloRedondeado(xTotales - 10, y + 46, DER - xTotales + 10, 40, 8, AMBAR)
                .texto(xTotales, y + 71, mayusculas(t(idioma, "boleta.total"), idioma), true, 10, CARBON)
                .textoDerecha(DER - 10, y + 72, soles(total), true, 16, CARBON);

        pdf.rectanguloRedondeado(IZQ, y, 262, 86, 8, FONDO)
                .texto(IZQ + 14, y + 20, mayusculas(t(idioma, "boleta.pago"), idioma), true, 8.5f, GRIS);
        etiquetaValor(pdf, y + 40, t(idioma, "boleta.metodo"), t(idioma, "boleta.metodo." + pago.getMetodo().name()));
        etiquetaValor(pdf, y + 56, t(idioma, "boleta.operacion"), pago.getCodigoOperacion());
        etiquetaValor(pdf, y + 72, t(idioma, "boleta.fechaPago"), pago.getPagadoEn().format(fechaHora));

        // Pie
        float pie = DocumentoPdf.ALTO - 70;
        pdf.linea(IZQ, pie, DER, pie, 0.8f, LINEA, false)
                .textoCentrado(DocumentoPdf.ANCHO / 2, pie + 22, t(idioma, "boleta.gracias"), true, 10, CARBON)
                .textoCentrado(DocumentoPdf.ANCHO / 2, pie + 38, t(idioma, "boleta.contacto"), false, 8.5f, GRIS)
                .textoDerecha(DER, DocumentoPdf.ALTO - 16, t(idioma, "boleta.simulado"), false, 7, GRIS_CLARO);
        return pdf.generar(t(idioma, "boleta.titulo") + " " + numero(pago));
    }

    /** Logo de MovilGo: dos montañas nevadas y la carretera, dibujado en vectores (viewBox 64 x 64). */
    static void logo(DocumentoPdf pdf, float x, float y, float tamano) {
        float e = tamano / 64f;
        pdf.rectanguloRedondeado(x, y, tamano, tamano, 14 * e, AMBAR)
                .poligono(CARBON, x + 8 * e, y + 46 * e, x + 22 * e, y + 20 * e, x + 32 * e, y + 34 * e,
                        x + 42 * e, y + 20 * e, x + 56 * e, y + 46 * e)
                .poligono(BLANCO, x + 22 * e, y + 20 * e, x + 27 * e, y + 29 * e, x + 22 * e, y + 27 * e, x + 17 * e, y + 29 * e)
                .poligono(BLANCO, x + 42 * e, y + 20 * e, x + 47 * e, y + 29 * e, x + 42 * e, y + 27 * e, x + 37 * e, y + 29 * e)
                .linea(x + 12 * e, y + 52 * e, x + 52 * e, y + 52 * e, 4 * e, CARBON, true)
                .linea(x + 20 * e, y + 52 * e, x + 26 * e, y + 52 * e, 2 * e, AMBAR, true)
                .linea(x + 34 * e, y + 52 * e, x + 40 * e, y + 52 * e, 2 * e, AMBAR, true);
    }

    private static void seccion(DocumentoPdf pdf, float y, String titulo, Locale idioma) {
        pdf.rectangulo(IZQ, y - 9, 3, 12, AMBAR).texto(IZQ + 9, y, mayusculas(titulo, idioma), true, 9, CARBON);
    }

    private static void dato(DocumentoPdf pdf, float x, float y, String etiqueta, String valor) {
        pdf.texto(x, y, etiqueta, false, 8.5f, GRIS).texto(x, y + 15, valor, true, 11, CARBON);
    }

    private static void etiquetaValor(DocumentoPdf pdf, float y, String etiqueta, String valor) {
        pdf.texto(IZQ + 14, y, etiqueta, false, 9, GRIS).textoDerecha(IZQ + 248, y, valor, true, 9, CARBON);
    }

    static String soles(BigDecimal monto) {
        return "S/ " + monto.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String mayusculas(String texto, Locale idioma) {
        return texto.toUpperCase(idioma);
    }

    private String t(Locale idioma, String clave, Object... parametros) {
        return mensajes.getMessage(clave, parametros, idioma);
    }

}
