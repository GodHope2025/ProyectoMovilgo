package pe.movilgo.movilgo.exception;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import pe.movilgo.movilgo.i18n.Textos;

/** Manejo centralizado de errores para las vistas Thymeleaf, en el idioma del usuario. */
@ControllerAdvice
public class ManejadorGlobal {

    private static final String VISTA = "error/aviso";

    private final Textos textos;

    public ManejadorGlobal(Textos textos) {
        this.textos = textos;
    }

    /** Bloqueo optimista (@Version): dos usuarios modificaron lo mismo a la vez (RN-02). */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public String concurrencia(Model model) {
        model.addAttribute("titulo", textos.de("aviso.concurrencia.titulo"));
        model.addAttribute("detalle", textos.de("aviso.concurrencia.detalle"));
        return VISTA;
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public String reglaNegocio(ReglaNegocioException ex, Model model) {
        model.addAttribute("titulo", textos.de("aviso.regla.titulo"));
        model.addAttribute("detalle", textos.de(ex));
        return VISTA;
    }
}
