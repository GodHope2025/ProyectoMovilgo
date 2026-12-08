package pe.movilgo.movilgo.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import pe.movilgo.movilgo.dto.ResumenCategoria;
import pe.movilgo.movilgo.model.Categoria;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.movilgo.movilgo.exception.ReglaNegocioException;
import pe.movilgo.movilgo.model.EstadoVehiculo;
import pe.movilgo.movilgo.model.Vehiculo;
import pe.movilgo.movilgo.repository.VehiculoRepository;

/** Reglas de negocio de los vehículos (patrón Service Layer). */
@Service
public class VehiculoService {

    private final VehiculoRepository vehiculoRepo;

    public VehiculoService(VehiculoRepository vehiculoRepo) {
        this.vehiculoRepo = vehiculoRepo;
    }

    @Transactional(readOnly = true)
    public List<Vehiculo> catalogo() {
        return vehiculoRepo.findByEstadoOrderByPrecioDiaDesc(EstadoVehiculo.DISPONIBLE);
    }

    /** Vehículos disponibles de una categoría (HU-17). */
    @Transactional(readOnly = true)
    public List<Vehiculo> catalogo(Categoria categoria) {
        return catalogo().stream().filter(v -> v.getTipo() == categoria).toList();
    }

    /** Resumen para la página de categorías: cantidad disponible y precio más bajo de cada una. */
    @Transactional(readOnly = true)
    public List<ResumenCategoria> resumenPorCategoria() {
        List<Vehiculo> disponibles = catalogo();
        return Arrays.stream(Categoria.values()).map(c -> {
            List<Vehiculo> deCategoria = disponibles.stream().filter(v -> v.getTipo() == c).toList();
            BigDecimal desde = deCategoria.stream().map(Vehiculo::getPrecioDia).min(Comparator.naturalOrder()).orElse(null);
            return new ResumenCategoria(c, deCategoria.size(), desde);
        }).toList();
    }

    @Transactional(readOnly = true)
    public Vehiculo buscar(Long idVehiculo) {
        return vehiculoRepo.findById(idVehiculo)
                .orElseThrow(() -> new ReglaNegocioException("error.vehiculo.noExiste"));
    }
}
