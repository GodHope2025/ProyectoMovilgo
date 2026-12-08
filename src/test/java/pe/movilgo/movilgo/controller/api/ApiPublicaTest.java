package pe.movilgo.movilgo.controller.api;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pe.movilgo.movilgo.config.IdiomaConfig;
import pe.movilgo.movilgo.dto.ResumenCategoria;
import pe.movilgo.movilgo.i18n.Textos;
import pe.movilgo.movilgo.model.Categoria;
import pe.movilgo.movilgo.model.Vehiculo;
import pe.movilgo.movilgo.service.VehiculoService;
import pe.movilgo.movilgo.service.cambio.TipoCambio;
import pe.movilgo.movilgo.service.cambio.TipoCambioService;

/** API REST pública (HU-18): lo que consumen otros servicios. */
class ApiPublicaTest {

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        ResourceBundleMessageSource mensajes = new ResourceBundleMessageSource();
        mensajes.setBasename("messages");
        mensajes.setDefaultEncoding("UTF-8");
        mensajes.setFallbackToSystemLocale(false);

        Vehiculo coaster = new Vehiculo("Toyota", "Coaster", "Bus de personal", new BigDecimal("650.00"));
        VehiculoService vehiculos = mock(VehiculoService.class);
        when(vehiculos.catalogo(Categoria.BUS)).thenReturn(List.of(coaster));
        when(vehiculos.resumenPorCategoria()).thenReturn(List.of(new ResumenCategoria(Categoria.BUS, 1, new BigDecimal("650.00"))));
        TipoCambioService cambio = mock(TipoCambioService.class);
        TipoCambio dolar = new TipoCambio("USD", "US$", new BigDecimal("0.287"), LocalDate.of(2026, 12, 7), false);
        when(cambio.de("USD")).thenReturn(Optional.of(dolar));
        when(cambio.de("EUR")).thenReturn(Optional.empty());

        IdiomaConfig idioma = new IdiomaConfig();
        VehiculoApiController apiVehiculos = new VehiculoApiController(vehiculos, new Textos(mensajes));
        mvc = MockMvcBuilders.standaloneSetup(apiVehiculos, new TipoCambioApiController(cambio))
                .setLocaleResolver(idioma.localeResolver()).addInterceptors(idioma.cambioDeIdioma()).build();
    }

    @Test
    void filtraVehiculosPorCategoria() throws Exception {
        mvc.perform(get("/api/v1/vehiculos").param("categoria", "buses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].modelo").value("Coaster"))
                .andExpect(jsonPath("$[0].tipo").value("buses"));
    }

    @Test
    void categoriaDesconocidaEsPeticionIncorrecta() throws Exception {
        mvc.perform(get("/api/v1/vehiculos").param("categoria", "aviones")).andExpect(status().isBadRequest());
    }

    @Test
    void categoriasConNombreEnElIdiomaPedido() throws Exception {
        mvc.perform(get("/api/v1/categorias").param("lang", "en"))
                .andExpect(jsonPath("$[0].slug").value("buses"))
                .andExpect(jsonPath("$[0].nombre").value("Staff buses"));
    }

    @Test
    void tipoDeCambioConCorsParaOtrosServicios() throws Exception {
        mvc.perform(get("/api/v1/tipo-cambio").param("moneda", "USD").header("Origin", "https://otro-equipo.example"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.simbolo").value("US$"))
                .andExpect(header().string("Access-Control-Allow-Origin", "*"));
        mvc.perform(get("/api/v1/tipo-cambio").param("moneda", "EUR")).andExpect(status().isBadRequest());
    }
}
