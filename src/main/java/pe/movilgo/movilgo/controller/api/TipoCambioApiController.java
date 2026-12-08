package pe.movilgo.movilgo.controller.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.movilgo.movilgo.service.cambio.TipoCambio;
import pe.movilgo.movilgo.service.cambio.TipoCambioService;

/** Expone el tipo de cambio que MovilGo obtiene del servicio externo (HU-18). */
@RestController
@RequestMapping("/api/v1/tipo-cambio")
@CrossOrigin(origins = "*", methods = RequestMethod.GET)
public class TipoCambioApiController {

    private final TipoCambioService tipoCambio;

    public TipoCambioApiController(TipoCambioService tipoCambio) {
        this.tipoCambio = tipoCambio;
    }

    /** Cuántas unidades de la moneda pedida (USD o BRL) vale 1 sol. */
    @GetMapping
    public ResponseEntity<TipoCambio> consultar(@RequestParam(defaultValue = "USD") String moneda) {
        return tipoCambio.de(moneda).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.badRequest().build());
    }
}
