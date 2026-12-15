package cl.duoc.tickets.dto;

import java.math.BigDecimal;

public record EstadisticasEvento(
        String eventoId,
        String eventoNombre,
        long totalTickets,
        long ticketsVendidos,
        long ticketsReservados,
        BigDecimal montoTotalVentas,
        BigDecimal montoTotalReservas,
        long ticketsEnS3) {
}
