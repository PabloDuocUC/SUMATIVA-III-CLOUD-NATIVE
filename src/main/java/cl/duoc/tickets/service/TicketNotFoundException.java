package cl.duoc.tickets.service;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(String mensaje) {
        super(mensaje);
    }
}
