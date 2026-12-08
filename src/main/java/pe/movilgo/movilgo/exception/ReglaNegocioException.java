package pe.movilgo.movilgo.exception;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Se lanza cuando una operación incumple una regla del negocio (RN).
 * Lleva un código de mensaje (por ejemplo {@code error.reserva.cruce}) para que la capa web
 * lo muestre en el idioma del usuario (i18n). getMessage() devuelve el texto en español,
 * el idioma por defecto, para los registros (logs) y las pruebas.
 */
public class ReglaNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final transient Object[] argumentos;

    public ReglaNegocioException(String codigo, Object... argumentos) {
        super(textoPorDefecto(codigo, argumentos));
        this.codigo = codigo;
        this.argumentos = argumentos.clone();
    }

    public String getCodigo() { return codigo; }

    public Object[] getArgumentos() { return argumentos.clone(); }

    private static String textoPorDefecto(String codigo, Object... argumentos) {
        try {
            String patron = ResourceBundle.getBundle("messages", Locale.ROOT).getString(codigo);
            return argumentos.length == 0 ? patron : new MessageFormat(patron, Locale.ROOT).format(argumentos);
        } catch (MissingResourceException e) {
            return codigo;
        }
    }
}
