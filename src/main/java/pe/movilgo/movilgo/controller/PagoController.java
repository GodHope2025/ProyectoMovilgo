package pe.movilgo.movilgo.controller;

import java.security.Principal;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pe.movilgo.movilgo.i18n.Textos;
import pe.movilgo.movilgo.exception.ReglaNegocioException;
import pe.movilgo.movilgo.model.MetodoPago;
import pe.movilgo.movilgo.model.Pago;
import pe.movilgo.movilgo.service.PagoService;
import pe.movilgo.movilgo.service.ReservaService;
import pe.movilgo.movilgo.service.comprobante.ComprobanteService;

/** Pantalla de pago de una reserva. */
@Controller
@RequestMapping("/pagos")
public class PagoController {

    private final PagoService pagos;
    private final ReservaService reservas;
    private final Textos textos;
    private final ComprobanteService comprobantes;

    public PagoController(PagoService pagos, ReservaService reservas, Textos textos, ComprobanteService comprobantes) {
        this.pagos = pagos;
        this.reservas = reservas;
        this.textos = textos;
        this.comprobantes = comprobantes;
    }

    @GetMapping("/{id}")
    public String formulario(@PathVariable("id") Long idReserva, Principal principal, Model model) {
        model.addAttribute("reserva", reservas.buscarDeCliente(principal.getName(), idReserva));
        model.addAttribute("metodos", MetodoPago.values());
        return "pagos/pagar";
    }

    @PostMapping("/{id}")
    public String pagar(@PathVariable("id") Long idReserva, @RequestParam(name = "metodo", required = false) MetodoPago metodo,
            Principal principal, Model model, RedirectAttributes redireccion) {
        try {
            Pago pago = pagos.pagar(principal.getName(), idReserva, metodo);
            redireccion.addFlashAttribute("mensaje", textos.de("mensaje.pagoRegistrado", pago.getCodigoOperacion()));
            redireccion.addFlashAttribute("boletaDe", idReserva);
            return "redirect:/reservas";
        } catch (ReglaNegocioException ex) {
            model.addAttribute("error", textos.de(ex));
            model.addAttribute("reserva", reservas.buscarDeCliente(principal.getName(), idReserva));
            model.addAttribute("metodos", MetodoPago.values());
            return "pagos/pagar";
        }
    }

    /** Boleta en PDF del pago, en el idioma elegido (HU-21). Solo el dueño de la reserva puede verla. */
    @GetMapping("/{id}/boleta")
    public ResponseEntity<byte[]> boleta(@PathVariable("id") Long idReserva, Principal principal) {
        Pago pago = pagos.deReserva(principal.getName(), idReserva);
        String archivo = textos.de("boleta.archivo") + "-" + ComprobanteService.numero(pago) + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(archivo).build().toString())
                .body(comprobantes.boleta(pago, textos.idioma()));
    }
}
