package pe.movilgo.movilgo.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.movilgo.movilgo.exception.ReglaNegocioException;
import pe.movilgo.movilgo.model.EstadoReserva;
import pe.movilgo.movilgo.model.MetodoPago;
import pe.movilgo.movilgo.model.Pago;
import pe.movilgo.movilgo.model.Reserva;
import pe.movilgo.movilgo.repository.PagoRepository;

/** Registra el pago y confirma la reserva dentro del plazo de 15 minutos. */
@Service
public class PagoService {

    private final ReservaService reservas;
    private final PagoRepository pagoRepo;
    private final Clock reloj;

    public PagoService(ReservaService reservas, PagoRepository pagoRepo, Clock reloj) {
        this.reservas = reservas;
        this.pagoRepo = pagoRepo;
        this.reloj = reloj;
    }

    @Transactional
    public Pago pagar(String correo, Long idReserva, MetodoPago metodo) {
        if (metodo == null) {
            throw new ReglaNegocioException("error.pago.sinMetodo");
        }
        Reserva reserva = reservas.buscarDeCliente(correo, idReserva);
        if (reserva.getEstado() != EstadoReserva.PENDIENTE_PAGO || pagoRepo.existsByReserva(reserva)) {
            throw new ReglaNegocioException("error.pago.noPendiente");
        }
        LocalDateTime ahora = LocalDateTime.now(reloj);
        if (reserva.estaVencida(ahora)) {
            throw new ReglaNegocioException("error.pago.vencido");
        }
        reserva.setEstado(EstadoReserva.CONFIRMADA);
        return pagoRepo.save(new Pago(reserva, reserva.getMontoTotal(), metodo, ahora, nuevoCodigo()));
    }

    /** Pago de una reserva del cliente, para emitir su boleta (HU-21). */
    @Transactional(readOnly = true)
    public Pago deReserva(String correo, Long idReserva) {
        Reserva reserva = reservas.buscarDeCliente(correo, idReserva);
        return pagoRepo.findByReserva(reserva).orElseThrow(() -> new ReglaNegocioException("error.boleta.sinPago"));
    }

    static String nuevoCodigo() {
        return "MG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }
}
