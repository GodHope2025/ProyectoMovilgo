package pe.movilgo.movilgo.i18n;

import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import pe.movilgo.movilgo.exception.ReglaNegocioException;

/**
 * Textos traducidos para los controladores (i18n). Busca la clave en messages*.properties
 * según el idioma que eligió el usuario (cookie movilgo-idioma o parámetro ?lang=).
 */
@Component
public class Textos {

    private final MessageSource mensajes;

    public Textos(MessageSource mensajes) {
        this.mensajes = mensajes;
    }

    /** Texto de una clave con sus parámetros, en el idioma actual. */
    public String de(String clave, Object... parametros) {
        return mensajes.getMessage(clave, parametros, idioma());
    }

    /** Mensaje de una regla de negocio en el idioma actual. */
    public String de(ReglaNegocioException ex) {
        return mensajes.getMessage(ex.getCodigo(), ex.getArgumentos(), ex.getMessage(), idioma());
    }

    public Locale idioma() {
        return LocaleContextHolder.getLocale();
    }
}
