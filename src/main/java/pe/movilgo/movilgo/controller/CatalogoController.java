package pe.movilgo.movilgo.controller;

import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import pe.movilgo.movilgo.model.Categoria;
import pe.movilgo.movilgo.service.VehiculoService;

/**
 * Catálogo en dos pasos (HU-17, observación del docente): primero las categorías de la flota
 * y luego los vehículos de la categoría elegida.
 */
@Controller
public class CatalogoController {

    private static final String TODOS = "todos";

    private final VehiculoService vehiculos;

    public CatalogoController(VehiculoService vehiculos) {
        this.vehiculos = vehiculos;
    }

    /** Paso 1: tarjetas de categorías (templates/catalogo/categorias.html). */
    @GetMapping("/catalogo")
    public String categorias(Model model) {
        model.addAttribute("categorias", vehiculos.resumenPorCategoria());
        model.addAttribute("totalDisponibles", vehiculos.catalogo().size());
        return "catalogo/categorias";
    }

    /** Paso 2: vehículos de una categoría, o toda la flota con /catalogo/todos. */
    @GetMapping("/catalogo/{slug}")
    public String productos(@PathVariable String slug, Model model) {
        if (TODOS.equalsIgnoreCase(slug)) {
            model.addAttribute("vehiculos", vehiculos.catalogo());
            return "catalogo/lista";
        }
        Optional<Categoria> categoria = Categoria.porSlug(slug);
        if (categoria.isEmpty()) {
            return "redirect:/catalogo";
        }
        model.addAttribute("categoria", categoria.get());
        model.addAttribute("vehiculos", vehiculos.catalogo(categoria.get()));
        return "catalogo/lista";
    }
}
