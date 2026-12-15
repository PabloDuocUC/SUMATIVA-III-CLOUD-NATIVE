package cl.duoc.tickets.service;

public class TicketInvalidoException extends RuntimeException {
    public TicketInvalidoException(String mensaje) {
        super(mensaje);
    }
}
