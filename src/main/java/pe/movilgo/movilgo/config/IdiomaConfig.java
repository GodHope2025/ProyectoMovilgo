package pe.movilgo.movilgo.config;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

/**
 * Internacionalización (HU-16). El idioma se elige con ?lang=es|en|pt (selector del menú) y
 * se recuerda en la cookie "movilgo-idioma". Sin elección, se usa el idioma del navegador si
 * está soportado; si no, español.
 */
@Configuration
public class IdiomaConfig implements WebMvcConfigurer {

    public static final Locale ESPANOL = Locale.of("es");
    public static final List<Locale> IDIOMAS = List.of(ESPANOL, Locale.ENGLISH, Locale.of("pt"));
    private static final int DIAS_COOKIE = 365;

    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver("movilgo-idioma");
        resolver.setCookieMaxAge(Duration.ofDays(DIAS_COOKIE));
        resolver.setDefaultLocaleFunction(peticion -> soportado(peticion.getLocale()));
        return resolver;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(cambioDeIdioma());
    }

    /** Lee ?lang=; si piden un idioma no soportado (por ejemplo ?lang=fr), queda en español. */
    public LocaleChangeInterceptor cambioDeIdioma() {
        LocaleChangeInterceptor cambio = new LocaleChangeInterceptor() {
            @Override
            protected Locale parseLocaleValue(String valor) {
                return soportado(super.parseLocaleValue(valor));
            }
        };
        cambio.setParamName("lang");
        cambio.setIgnoreInvalidLocale(true);
        return cambio;
    }

    /** Devuelve el idioma soportado equivalente (es, en o pt) o español por defecto. */
    public static Locale soportado(Locale pedido) {
        return IDIOMAS.stream()
                .filter(l -> pedido != null && l.getLanguage().equals(pedido.getLanguage()))
                .findFirst().orElse(ESPANOL);
    }
}
