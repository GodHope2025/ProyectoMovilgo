package pe.movilgo.movilgo.i18n;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import pe.movilgo.movilgo.config.IdiomaConfig;
import pe.movilgo.movilgo.controller.AuthController;
import pe.movilgo.movilgo.controller.CatalogoController;
import pe.movilgo.movilgo.controller.ClienteController;
import pe.movilgo.movilgo.controller.InicioController;
import pe.movilgo.movilgo.controller.LegalController;
import pe.movilgo.movilgo.controller.TipoCambioAdvice;
import pe.movilgo.movilgo.dto.ResumenCategoria;
import pe.movilgo.movilgo.model.Categoria;
import pe.movilgo.movilgo.model.Vehiculo;
import pe.movilgo.movilgo.service.ClienteService;
import pe.movilgo.movilgo.service.VehiculoService;
import pe.movilgo.movilgo.service.cambio.TipoCambio;
import pe.movilgo.movilgo.service.cambio.TipoCambioService;

/**
 * Renderiza las páginas públicas con Thymeleaf en los tres idiomas (HU-16 y HU-17).
 * Comprueba que el selector ?lang= cambia los textos y que el catálogo por categorías funciona.
 */
class VistasI18nTest {

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        ResourceBundleMessageSource mensajes = new ResourceBundleMessageSource();
        mensajes.setBasename("messages");
        mensajes.setDefaultEncoding("UTF-8");
        mensajes.setFallbackToSystemLocale(false);

        ClassLoaderTemplateResolver plantillas = new ClassLoaderTemplateResolver();
        plantillas.setPrefix("templates/");
        plantillas.setSuffix(".html");
        plantillas.setCharacterEncoding("UTF-8");
        SpringTemplateEngine motor = new SpringTemplateEngine();
        motor.setTemplateResolver(plantillas);
        motor.setTemplateEngineMessageSource(mensajes);
        ThymeleafViewResolver vistas = new ThymeleafViewResolver();
        vistas.setTemplateEngine(motor);
        vistas.setCharacterEncoding("UTF-8");

        Vehiculo hilux = new Vehiculo("Toyota", "Hilux 4x4", "Camioneta minera", new BigDecimal("320.00"));
        Vehiculo coaster = new Vehiculo("Toyota", "Coaster", "Bus de personal", new BigDecimal("650.00"));
        VehiculoService vehiculos = mock(VehiculoService.class);
        when(vehiculos.catalogo()).thenReturn(List.of(coaster, hilux));
        when(vehiculos.catalogo(Categoria.BUS)).thenReturn(List.of(coaster));
        when(vehiculos.resumenPorCategoria()).thenReturn(List.of(
                new ResumenCategoria(Categoria.CAMIONETA, 1, new BigDecimal("320.00")),
                new ResumenCategoria(Categoria.BUS, 1, new BigDecimal("650.00")),
                new ResumenCategoria(Categoria.SCOOTER, 0, null)));

        TipoCambioService cambio = mock(TipoCambioService.class);
        when(cambio.para(Locale.ENGLISH)).thenReturn(Optional.of(
                new TipoCambio("USD", "US$", new BigDecimal("0.287029"), LocalDate.of(2026, 12, 7), false)));

        IdiomaConfig idioma = new IdiomaConfig();
        mvc = MockMvcBuilders.standaloneSetup(new InicioController(vehiculos), new CatalogoController(vehiculos), new LegalController(),
                        new AuthController(), new ClienteController(mock(ClienteService.class), new Textos(mensajes)))
                .setControllerAdvice(new TipoCambioAdvice(cambio))
                .setViewResolvers(vistas)
                .setLocaleResolver(idioma.localeResolver())
                .addInterceptors(idioma.cambioDeIdioma())
                .build();
    }

    @Test
    void portadaEnEspanolPorDefecto() throws Exception {
        mvc.perform(get("/").locale(Locale.of("es", "PE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lang=\"es\"")))
                .andExpect(content().string(containsString("Mientras más tiempo, menos pagas")));
    }

    @Test
    void selectorCambiaAInglesYGuardaLaCookie() throws Exception {
        mvc.perform(get("/").param("lang", "en"))
                .andExpect(content().string(containsString("The longer you rent, the less you pay")))
                .andExpect(content().string(not(containsString("Mientras más tiempo"))))
                .andExpect(cookie().value("movilgo-idioma", "en"));
    }

    @Test
    void portuguesYNavegadorEnPortugues() throws Exception {
        mvc.perform(get("/").locale(Locale.of("pt", "BR")))
                .andExpect(content().string(containsString("Quanto mais tempo, menos você paga")));
    }

    @Test
    void idiomaNoSoportadoQuedaEnEspanol() throws Exception {
        mvc.perform(get("/").param("lang", "fr"))
                .andExpect(content().string(containsString("Mientras más tiempo, menos pagas")));
    }

    @Test
    void catalogoMuestraCategoriasTraducidas() throws Exception {
        mvc.perform(get("/catalogo").param("lang", "en"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Staff buses")))
                .andExpect(content().string(containsString("/catalogo/buses")))
                .andExpect(content().string(containsString("No units available")));
    }

    @Test
    void categoriaMuestraSusModelos() throws Exception {
        mvc.perform(get("/catalogo/buses").locale(Locale.of("es")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Coaster")))
                .andExpect(content().string(not(containsString("Hilux"))));
    }

    @Test
    void categoriaInexistenteVuelveAlCatalogo() throws Exception {
        mvc.perform(get("/catalogo/aviones"))
                .andExpect(redirectedUrl("/catalogo"));
    }

    @Test
    void paginasLegalesTraducidas() throws Exception {
        mvc.perform(get("/privacidad").param("lang", "pt"))
                .andExpect(content().string(containsString("Política de privacidade")));
    }

    @Test
    void formulariosDeCuentaTraducidos() throws Exception {
        mvc.perform(get("/login").param("lang", "en"))
                .andExpect(content().string(containsString("Don’t have an account?")));
        mvc.perform(get("/registro").param("lang", "pt"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sua senha deve ter:")))
                .andExpect(content().string(containsString("data-texto-ocultar=\"Ocultar senha\"")));
    }

    @Test
    void enInglesMuestraPrecioReferencialEnDolares() throws Exception {
        mvc.perform(get("/catalogo/buses").param("lang", "en"))
                .andExpect(content().string(containsString("≈ US$ 186.57")))
                .andExpect(content().string(containsString("You are charged in soles")));
        mvc.perform(get("/catalogo/buses").param("lang", "es"))
                .andExpect(content().string(not(containsString("US$"))));
    }

    @Test
    void preciosIndicanQueIncluyenIgv() throws Exception {
        mvc.perform(get("/catalogo/buses").param("lang", "es"))
                .andExpect(content().string(containsString("Precios en soles (S/) con IGV incluido.")));
        mvc.perform(get("/catalogo").param("lang", "en"))
                .andExpect(content().string(containsString("IGV sales tax included")));
    }
}
