package pe.movilgo.movilgo.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import pe.movilgo.movilgo.model.TipoDocumento;

/** Datos del formulario de registro de clientes, validados con Bean Validation. */
public class ClienteForm {

    /** Política de contraseñas: 8 a 64 caracteres con minúscula, mayúscula, número y símbolo. */
    public static final String PATRON_CLAVE = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{8,64}$";

    @NotNull(message = "{validacion.cliente.tipoDocumento}")
    private TipoDocumento tipoDocumento = TipoDocumento.DNI;

    @NotBlank(message = "{validacion.cliente.numeroDocumento}")
    @Pattern(regexp = "\\d{8}|\\d{11}", message = "{validacion.cliente.formatoDocumento}")
    private String numeroDocumento;

    @NotBlank(message = "{validacion.cliente.nombre}")
    @Size(max = 120, message = "{validacion.maximo120}")
    private String nombre;

    @NotBlank(message = "{validacion.cliente.telefono}")
    @Pattern(regexp = "9\\d{8}", message = "{validacion.cliente.formatoTelefono}")
    private String telefono;

    @Size(max = 20, message = "{validacion.maximo20}")
    private String licencia;

    @NotBlank(message = "{validacion.cliente.correo}")
    @Email(message = "{validacion.cliente.formatoCorreo}")
    private String correo;

    @NotBlank(message = "{validacion.cliente.clave}")
    @Pattern(regexp = PATRON_CLAVE,
            message = "{validacion.cliente.claveSegura}")
    private String clave;

    @NotBlank(message = "{validacion.cliente.confirmarClave}")
    private String confirmarClave;

    @AssertTrue(message = "{validacion.cliente.privacidad}")
    private boolean aceptaPrivacidad;

    public TipoDocumento getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(TipoDocumento tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getLicencia() {
        return licencia;
    }

    public void setLicencia(String licencia) {
        this.licencia = licencia;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public String getConfirmarClave() {
        return confirmarClave;
    }

    public void setConfirmarClave(String confirmarClave) {
        this.confirmarClave = confirmarClave;
    }

    public boolean isAceptaPrivacidad() {
        return aceptaPrivacidad;
    }

    public void setAceptaPrivacidad(boolean aceptaPrivacidad) {
        this.aceptaPrivacidad = aceptaPrivacidad;
    }

    /** Las dos contraseñas deben coincidir (Bean Validation lo reporta en el campo clavesCoinciden). */
    @AssertTrue(message = "{validacion.cliente.clavesNoCoinciden}")
    public boolean isClavesCoinciden() {
        return clave == null || clave.equals(confirmarClave);
    }
}
