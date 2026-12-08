package pe.movilgo.movilgo.controller.api;

import java.util.List;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.movilgo.movilgo.dto.CategoriaDTO;
import pe.movilgo.movilgo.dto.VehiculoDTO;
import pe.movilgo.movilgo.i18n.Textos;
import pe.movilgo.movilgo.model.Categoria;
import pe.movilgo.movilgo.service.VehiculoService;

/**
 * API REST pública de la flota (HU-18). Otros servicios (una app móvil, la web de un socio o el
 * sistema de otro equipo) pueden consultar el catálogo en JSON. Solo lectura: GET con CORS abierto.
 * Documentación interactiva en /swagger-ui.html.
 */
@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*", methods = RequestMethod.GET)
public class VehiculoApiController {

    private final VehiculoService vehiculos;
    private final Textos textos;

    public VehiculoApiController(VehiculoService vehiculos, Textos textos) {
        this.vehiculos = vehiculos;
        this.textos = textos;
    }

    /** Vehículos disponibles; con ?categoria=buses filtra por categoría. */
    @GetMapping("/vehiculos")
    public ResponseEntity<List<VehiculoDTO>> listar(@RequestParam(required = false) String categoria) {
        if (categoria == null || categoria.isBlank()) {
            return ResponseEntity.ok(vehiculos.catalogo().stream().map(VehiculoDTO::desde).toList());
        }
        Optional<Categoria> tipo = Categoria.porSlug(categoria);
        return tipo.map(c -> ResponseEntity.ok(vehiculos.catalogo(c).stream().map(VehiculoDTO::desde).toList()))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    /** Categorías de la flota con su nombre traducido, cantidad disponible y precio desde. */
    @GetMapping("/categorias")
    public List<CategoriaDTO> categorias() {
        return vehiculos.resumenPorCategoria().stream()
                .map(r -> new CategoriaDTO(r.categoria().getSlug(), textos.de(r.categoria().getClave()), r.cantidad(), r.desde()))
                .toList();
    }
}
