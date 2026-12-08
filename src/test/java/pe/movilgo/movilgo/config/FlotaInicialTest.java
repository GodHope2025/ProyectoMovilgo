package pe.movilgo.movilgo.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import pe.movilgo.movilgo.model.Categoria;
import pe.movilgo.movilgo.model.Vehiculo;
import pe.movilgo.movilgo.repository.UsuarioRepository;
import pe.movilgo.movilgo.repository.VehiculoRepository;
import pe.movilgo.movilgo.service.ClienteService;

/** Flota ampliada (HU-20): cada modelo tiene foto y se agrega aunque la base ya tenga datos. */
class FlotaInicialTest {

    @Test
    void cadaVehiculoTieneSuFoto() {
        assertThat(DatosIniciales.flota()).hasSize(13).allSatisfy(v -> {
            assertThat(v.getImagen()).as(v.getModelo()).isNotNull();
            assertThat(getClass().getResource("/static" + v.getImagen())).as(v.getImagen()).isNotNull();
        });
    }

    @Test
    void casiTodasLasCategoriasTienenVariosModelos() {
        Map<Categoria, Long> porCategoria = DatosIniciales.flota().stream()
                .collect(Collectors.groupingBy(Vehiculo::getTipo, Collectors.counting()));
        assertThat(porCategoria.get(Categoria.CAMIONETA)).isEqualTo(4);
        assertThat(porCategoria.get(Categoria.BUS)).isEqualTo(2);
        assertThat(porCategoria.get(Categoria.MINIVAN)).isEqualTo(3);
        assertThat(porCategoria.get(Categoria.AUTO)).isEqualTo(3);
    }

    @Test
    void soloAgregaLosModelosQueFaltan() {
        VehiculoRepository vehiculos = mock(VehiculoRepository.class);
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        ClienteService clientes = mock(ClienteService.class);
        when(usuarios.existsByCorreo(anyString())).thenReturn(true);
        // La base de producción ya tiene los 6 vehículos originales
        when(vehiculos.existsByMarcaAndModelo(anyString(), anyString())).thenReturn(false);
        for (String[] existente : new String[][] {{"Toyota", "Hilux 4x4"}, {"Mitsubishi", "L200 4x4"}, {"Toyota", "Coaster"},
                {"Hyundai", "H-1"}, {"Hyundai", "Accent"}, {"Xiaomi", "Scooter 4 Pro"}}) {
            when(vehiculos.existsByMarcaAndModelo(existente[0], existente[1])).thenReturn(true);
        }

        new DatosIniciales(vehiculos, usuarios, clientes, mock(PasswordEncoder.class), "Clave123*").run();

        verify(vehiculos, times(7)).save(any(Vehiculo.class));
        verify(clientes, never()).registrar(any());
    }
}
