package pe.movilgo.movilgo.i18n;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import org.junit.jupiter.api.Test;

/**
 * Puerta de calidad del i18n (HU-16): si alguien agrega un texto en español y olvida
 * traducirlo al inglés o al portugués, esta prueba falla y la integración continua lo detiene.
 */
class MensajesCompletosTest {

    private static Properties cargar(String archivo) throws IOException {
        Properties p = new Properties();
        try (InputStream in = MensajesCompletosTest.class.getClassLoader().getResourceAsStream(archivo)) {
            assertThat(in).as("existe %s", archivo).isNotNull();
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        return p;
    }

    @Test
    void inglesTieneTodasLasClavesDelEspanol() throws IOException {
        assertThat(cargar("messages_en.properties").stringPropertyNames())
                .containsExactlyInAnyOrderElementsOf(cargar("messages.properties").stringPropertyNames());
    }

    @Test
    void portuguesTieneTodasLasClavesDelEspanol() throws IOException {
        assertThat(cargar("messages_pt.properties").stringPropertyNames())
                .containsExactlyInAnyOrderElementsOf(cargar("messages.properties").stringPropertyNames());
    }

    @Test
    void ningunTextoEstaVacio() throws IOException {
        for (String archivo : new String[] {"messages.properties", "messages_en.properties", "messages_pt.properties"}) {
            Properties p = cargar(archivo);
            assertThat(p.stringPropertyNames()).allSatisfy(k -> assertThat(p.getProperty(k)).as(archivo + ": " + k).isNotBlank());
        }
    }
}
