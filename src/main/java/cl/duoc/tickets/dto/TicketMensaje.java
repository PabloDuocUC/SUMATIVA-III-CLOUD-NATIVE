package cl.duoc.tickets.dto;

import cl.duoc.tickets.model.EstadoTicket;
import cl.duoc.tickets.model.Ticket;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TicketMensaje(
        Long ticketId,
        String operacion,
        String eventoId,
        String eventoNombre,
        String usuario,
        BigDecimal precio,
        EstadoTicket estado,
        String asiento,
        LocalDateTime fecha,
        String error) {

    public static TicketMensaje de(Ticket t, String operacion) {
        return new TicketMensaje(t.getId(), operacion, t.getEventoId(), t.getEventoNombre(), t.getUsuario(),
                t.getPrecio(), t.getEstado(), t.getAsiento(), LocalDateTime.now(), null);
    }

    public static TicketMensaje deRequest(TicketRequest r, String error) {
        return new TicketMensaje(null, "GENERAR", r.eventoId(), r.eventoNombre(), r.usuario(),
                r.precio(), r.estado(), r.asiento(), LocalDateTime.now(), error);
    }

    public static TicketMensaje deError(Long ticketId, String operacion, String error) {
        return new TicketMensaje(ticketId, operacion, null, null, null,
                null, null, null, LocalDateTime.now(), error);
    }

    public TicketMensaje conError(String error) {
        return new TicketMensaje(ticketId, operacion, eventoId, eventoNombre, usuario,
                precio, estado, asiento, fecha, error);
    }
}
