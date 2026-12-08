package pe.movilgo.movilgo.dto;

import java.math.BigDecimal;
import pe.movilgo.movilgo.model.Categoria;

/** Una tarjeta de la página de categorías: cuántos vehículos hay y desde qué precio por día. */
public record ResumenCategoria(Categoria categoria, int cantidad, BigDecimal desde) {
}
