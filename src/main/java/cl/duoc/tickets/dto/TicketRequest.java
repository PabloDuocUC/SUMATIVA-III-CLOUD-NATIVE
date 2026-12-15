package cl.duoc.tickets.dto;

import cl.duoc.tickets.model.EstadoTicket;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record TicketRequest(
        @NotBlank String eventoId,
        @NotBlank String eventoNombre,
        @NotBlank String usuario,
        @NotNull @DecimalMin("0") BigDecimal precio,
        @NotNull EstadoTicket estado,
        String asiento) {
}
