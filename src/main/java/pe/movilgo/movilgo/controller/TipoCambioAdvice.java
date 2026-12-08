package pe.movilgo.movilgo.controller;

import java.util.Locale;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import pe.movilgo.movilgo.service.cambio.TipoCambioService;

/**
 * Agrega el tipo de cambio referencial (servicio externo, HU-18) a las páginas con precios.
 * Solo aplica en inglés (US$) y portugués (R$); en español no se agrega nada.
 */
@ControllerAdvice(assignableTypes = {InicioController.class, CatalogoController.class, ReservaController.class})
public class TipoCambioAdvice {

    private final TipoCambioService tipoCambio;

    public TipoCambioAdvice(TipoCambioService tipoCambio) {
        this.tipoCambio = tipoCambio;
    }

    @ModelAttribute
    public void cambioReferencial(Locale idioma, Model model) {
        tipoCambio.para(idioma).ifPresent(c -> model.addAttribute("cambio", c));
    }
}
