package pe.movilgo.movilgo.service.comprobante;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Generador mínimo de PDF (una página A4) sin librerías externas: texto en Helvetica,
 * rectángulos, líneas y polígonos de color. Las coordenadas se miden desde la esquina
 * superior izquierda, en puntos (1 pt = 1/72 de pulgada).
 */
public final class DocumentoPdf {

    public static final float ANCHO = 595.28f;
    public static final float ALTO = 841.89f;

    private static final Charset WIN_ANSI = Charset.forName("windows-1252");
    private static final float CURVA = 0.5523f;
    private static final String ANCHOS_NORMAL =
            "278,278,355,556,556,889,667,191,333,333,389,584,278,333,278,278,556,556,556,556,556,556,556,556,"
            + "556,556,278,278,584,584,584,556,1015,667,667,722,722,667,611,778,722,278,500,667,556,833,722,"
            + "778,667,778,722,667,611,722,667,944,667,667,611,278,278,278,469,556,333,556,556,500,556,556,278,"
            + "556,556,222,222,500,222,833,556,556,556,556,333,500,278,556,500,722,500,500,500,334,260,334,584,"
            + "761,556,556,222,556,333,1000,556,556,333,1000,667,333,1000,556,611,556,556,222,222,333,333,350,"
            + "556,1000,333,1000,500,333,944,556,500,667,278,333,556,556,556,556,260,556,333,737,370,556,584,"
            + "333,737,333,400,584,333,333,333,556,537,278,333,333,365,556,834,834,834,611,667,667,667,667,667,"
            + "667,1000,722,667,667,667,667,278,278,278,278,722,722,778,778,778,778,778,584,778,722,722,722,"
            + "722,667,667,611,556,556,556,556,556,556,889,500,556,556,556,556,278,278,278,278,556,556,556,556,"
            + "556,556,556,584,611,556,556,556,556,500,556,500";
    private static final String ANCHOS_NEGRITA =
            "278,333,474,556,556,889,722,238,333,333,389,584,278,333,278,278,556,556,556,556,556,556,556,556,"
            + "556,556,333,333,584,584,584,611,975,722,722,722,722,667,611,778,722,278,556,722,611,833,722,778,"
            + "667,778,722,667,611,722,667,944,667,667,611,333,278,333,584,556,333,556,611,556,611,556,333,611,"
            + "611,278,278,556,278,889,611,611,611,611,389,556,333,611,556,778,556,556,500,389,280,389,584,761,"
            + "556,556,278,556,500,1000,556,556,333,1000,667,333,1000,556,611,556,556,278,278,500,500,350,556,"
            + "1000,333,1000,556,333,944,556,500,667,278,333,556,556,556,556,280,556,333,737,370,556,584,333,"
            + "737,333,400,584,333,333,333,611,556,278,333,333,365,556,834,834,834,611,722,722,722,722,722,722,"
            + "1000,722,667,667,667,667,278,278,278,278,722,722,778,778,778,778,778,584,778,722,722,722,722,"
            + "667,667,611,556,556,556,556,556,556,889,556,556,556,556,556,278,278,278,278,611,611,611,611,611,"
            + "611,611,584,611,611,611,611,611,556,611,556";

    private static final int[] METRICA_NORMAL = leer(ANCHOS_NORMAL);
    private static final int[] METRICA_NEGRITA = leer(ANCHOS_NEGRITA);

    private final StringBuilder contenido = new StringBuilder();

    /** Ancho de un texto en puntos. */
    public static float ancho(String texto, boolean negrita, float tamano) {
        int[] metrica = negrita ? METRICA_NEGRITA : METRICA_NORMAL;
        int total = 0;
        for (byte b : texto.getBytes(WIN_ANSI)) {
            int codigo = b & 0xFF;
            total += codigo >= 32 ? metrica[codigo - 32] : 0;
        }
        return total * tamano / 1000f;
    }

    /** Parte un texto en líneas que no pasen del ancho indicado. */
    public static List<String> partir(String texto, boolean negrita, float tamano, float anchoMaximo) {
        List<String> lineas = new ArrayList<>();
        StringBuilder linea = new StringBuilder();
        for (String palabra : texto.split(" ")) {
            String prueba = linea.isEmpty() ? palabra : linea + " " + palabra;
            if (!linea.isEmpty() && ancho(prueba, negrita, tamano) > anchoMaximo) {
                lineas.add(linea.toString());
                linea.setLength(0);
                linea.append(palabra);
            } else {
                linea.setLength(0);
                linea.append(prueba);
            }
        }
        lineas.add(linea.toString());
        return lineas;
    }

    public DocumentoPdf rectangulo(float x, float y, float ancho, float alto, int color) {
        relleno(color);
        contenido.append(n(x)).append(' ').append(n(ALTO - y - alto)).append(' ')
                .append(n(ancho)).append(' ').append(n(alto)).append(" re f\n");
        return this;
    }

    public DocumentoPdf rectanguloRedondeado(float x, float y, float ancho, float alto, float radio, int color) {
        relleno(color);
        float izq = x;
        float der = x + ancho;
        float arriba = ALTO - y;
        float abajo = ALTO - y - alto;
        float k = radio * CURVA;
        mover(izq + radio, abajo);
        recta(der - radio, abajo);
        curva(der - radio + k, abajo, der, abajo + radio - k, der, abajo + radio);
        recta(der, arriba - radio);
        curva(der, arriba - radio + k, der - radio + k, arriba, der - radio, arriba);
        recta(izq + radio, arriba);
        curva(izq + radio - k, arriba, izq, arriba - radio + k, izq, arriba - radio);
        recta(izq, abajo + radio);
        curva(izq, abajo + radio - k, izq + radio - k, abajo, izq + radio, abajo);
        contenido.append("h f\n");
        return this;
    }

    /** Polígono relleno a partir de pares (x, y). */
    public DocumentoPdf poligono(int color, float... puntos) {
        relleno(color);
        mover(puntos[0], ALTO - puntos[1]);
        for (int i = 2; i < puntos.length; i += 2) {
            recta(puntos[i], ALTO - puntos[i + 1]);
        }
        contenido.append("h f\n");
        return this;
    }

    public DocumentoPdf linea(float x1, float y1, float x2, float y2, float grosor, int color, boolean puntasRedondas) {
        contenido.append(rgb(color)).append(" RG ").append(n(grosor)).append(" w ")
                .append(puntasRedondas ? 1 : 0).append(" J\n");
        mover(x1, ALTO - y1);
        recta(x2, ALTO - y2);
        contenido.append("S\n");
        return this;
    }

    /** Escribe un texto con la línea base en (x, y). */
    public DocumentoPdf texto(float x, float y, String texto, boolean negrita, float tamano, int color) {
        relleno(color);
        contenido.append("BT /").append(negrita ? "F2" : "F1").append(' ').append(n(tamano)).append(" Tf ")
                .append(n(x)).append(' ').append(n(ALTO - y)).append(" Td (").append(escapar(texto)).append(") Tj ET\n");
        return this;
    }

    /** Escribe un texto alineado a la derecha de x. */
    public DocumentoPdf textoDerecha(float x, float y, String texto, boolean negrita, float tamano, int color) {
        return texto(x - ancho(texto, negrita, tamano), y, texto, negrita, tamano, color);
    }

    public DocumentoPdf textoCentrado(float x, float y, String texto, boolean negrita, float tamano, int color) {
        return texto(x - ancho(texto, negrita, tamano) / 2, y, texto, negrita, tamano, color);
    }

    /** Arma el archivo PDF completo. */
    public byte[] generar(String titulo) {
        byte[] flujo = contenido.toString().getBytes(WIN_ANSI);
        List<byte[]> objetos = List.of(
                ascii("<< /Type /Catalog /Pages 2 0 R >>"),
                ascii("<< /Type /Pages /Kids [3 0 R] /Count 1 >>"),
                ascii("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + n(ANCHO) + " " + n(ALTO) + "]"
                        + " /Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >>"),
                ascii(fuente("Helvetica")),
                ascii(fuente("Helvetica-Bold")),
                unir(ascii("<< /Length " + flujo.length + " >>\nstream\n"), flujo, ascii("\nendstream")),
                unir(ascii("<< /Title ("), escapar(titulo).getBytes(WIN_ANSI), ascii(") /Producer (MovilGo) >>")));
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        escribir(salida, ascii("%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n"));
        int[] posiciones = new int[objetos.size()];
        for (int i = 0; i < objetos.size(); i++) {
            posiciones[i] = salida.size();
            escribir(salida, ascii((i + 1) + " 0 obj\n"));
            escribir(salida, objetos.get(i));
            escribir(salida, ascii("\nendobj\n"));
        }
        int inicioXref = salida.size();
        StringBuilder xref = new StringBuilder("xref\n0 ").append(objetos.size() + 1).append("\n0000000000 65535 f \n");
        for (int posicion : posiciones) {
            xref.append(String.format(Locale.ROOT, "%010d 00000 n \n", posicion));
        }
        xref.append("trailer\n<< /Size ").append(objetos.size() + 1).append(" /Root 1 0 R /Info 7 0 R >>\nstartxref\n")
                .append(inicioXref).append("\n%%EOF\n");
        escribir(salida, ascii(xref.toString()));
        return salida.toByteArray();
    }

    private void relleno(int color) {
        contenido.append(rgb(color)).append(" rg\n");
    }

    private void mover(float x, float y) {
        contenido.append(n(x)).append(' ').append(n(y)).append(" m\n");
    }

    private void recta(float x, float y) {
        contenido.append(n(x)).append(' ').append(n(y)).append(" l\n");
    }

    private void curva(float x1, float y1, float x2, float y2, float x3, float y3) {
        contenido.append(n(x1)).append(' ').append(n(y1)).append(' ').append(n(x2)).append(' ').append(n(y2))
                .append(' ').append(n(x3)).append(' ').append(n(y3)).append(" c\n");
    }

    private static String fuente(String nombre) {
        return "<< /Type /Font /Subtype /Type1 /BaseFont /" + nombre + " /Encoding /WinAnsiEncoding >>";
    }

    private static String rgb(int color) {
        return n(((color >> 16) & 0xFF) / 255f) + " " + n(((color >> 8) & 0xFF) / 255f) + " " + n((color & 0xFF) / 255f);
    }

    private static String n(float valor) {
        String texto = String.format(Locale.ROOT, "%.3f", valor);
        return texto.replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    static String escapar(String texto) {
        return texto.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)").replace("\r", "").replace("\n", " ");
    }

    private static byte[] ascii(String texto) {
        return texto.getBytes(WIN_ANSI);
    }

    private static byte[] unir(byte[]... partes) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        for (byte[] parte : partes) {
            escribir(salida, parte);
        }
        return salida.toByteArray();
    }

    private static void escribir(ByteArrayOutputStream salida, byte[] datos) {
        salida.write(datos, 0, datos.length);
    }

    private static int[] leer(String anchos) {
        return Arrays.stream(anchos.split(",")).mapToInt(Integer::parseInt).toArray();
    }
}
