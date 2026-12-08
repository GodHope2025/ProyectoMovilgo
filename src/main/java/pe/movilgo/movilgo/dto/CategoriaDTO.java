package pe.movilgo.movilgo.dto;

import java.math.BigDecimal;

/** Categoría de la flota para la API REST, con el nombre en el idioma pedido (Accept-Language o ?lang=). */
public record CategoriaDTO(String slug, String nombre, int disponibles, BigDecimal desdePorDia) {
}
