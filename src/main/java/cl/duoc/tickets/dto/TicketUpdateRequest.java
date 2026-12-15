package cl.duoc.tickets.dto;

import cl.duoc.tickets.model.EstadoTicket;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

/** Todos los campos son opcionales: solo se modifica lo que se envia. */
public record TicketUpdateRequest(
        String eventoNombre,
        @DecimalMin("0") BigDecimal precio,
        EstadoTicket estado,
        String asiento) {
}
