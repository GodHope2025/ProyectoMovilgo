package pe.movilgo.movilgo.service.comprobante;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/** El PDF generado a mano debe ser un archivo válido que cualquier lector pueda abrir. */
class DocumentoPdfTest {

    @Test
    void tablaDeReferenciasApuntaACadaObjeto() {
        byte[] pdf = new DocumentoPdf().texto(48, 60, "Señor (prueba) á é ñ", true, 12, 0x1F2523)
                .rectanguloRedondeado(48, 80, 100, 40, 8, 0xEF9F27).generar("Prueba");
        String texto = new String(pdf, StandardCharsets.ISO_8859_1);

        assertThat(texto).startsWith("%PDF-1.4").endsWith("%%EOF\n").contains("\\(prueba\\)");
        Matcher inicio = Pattern.compile("startxref\n(\\d+)").matcher(texto);
        assertThat(inicio.find()).isTrue();
        int xref = Integer.parseInt(inicio.group(1));
        assertThat(texto.substring(xref)).startsWith("xref\n0 8\n");
        Matcher entradas = Pattern.compile("(\\d{10}) 00000 n").matcher(texto.substring(xref));
        int objeto = 1;
        while (entradas.find()) {
            assertThat(texto.substring(Integer.parseInt(entradas.group(1)))).startsWith(objeto + " 0 obj");
            objeto++;
        }
        assertThat(objeto).isEqualTo(8);
    }

    @Test
    void midaYParteTextosLargos() {
        assertThat(DocumentoPdf.ancho("0123456789", false, 10)).isEqualTo(55.6f);
        assertThat(DocumentoPdf.partir("Alquiler de Toyota Hilux doble cabina 4x4 para mina", false, 10, 120))
                .hasSizeGreaterThan(1)
                .allSatisfy(linea -> assertThat(DocumentoPdf.ancho(linea, false, 10)).isLessThanOrEqualTo(120));
    }
}
