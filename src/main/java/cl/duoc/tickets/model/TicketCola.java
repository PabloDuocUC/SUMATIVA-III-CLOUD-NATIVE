package cl.duoc.tickets.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Tabla de tickets consumidos desde la cola 1
@Entity
@Table(name = "tickets_cola")
public class TicketCola {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long ticketId;

    @Column(nullable = false)
    private String operacion;

    private String eventoId;
    private String eventoNombre;
    private String usuario;
    private BigDecimal precio;

    @Enumerated(EnumType.STRING)
    private EstadoTicket estado;

    private String asiento;
    private LocalDateTime fechaMensaje;
    private LocalDateTime fechaRegistro;

    @PrePersist
    void prePersist() {
        fechaRegistro = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }
    public String getOperacion() { return operacion; }
    public void setOperacion(String operacion) { this.operacion = operacion; }
    public String getEventoId() { return eventoId; }
    public void setEventoId(String eventoId) { this.eventoId = eventoId; }
    public String getEventoNombre() { return eventoNombre; }
    public void setEventoNombre(String eventoNombre) { this.eventoNombre = eventoNombre; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public EstadoTicket getEstado() { return estado; }
    public void setEstado(EstadoTicket estado) { this.estado = estado; }
    public String getAsiento() { return asiento; }
    public void setAsiento(String asiento) { this.asiento = asiento; }
    public LocalDateTime getFechaMensaje() { return fechaMensaje; }
    public void setFechaMensaje(LocalDateTime fechaMensaje) { this.fechaMensaje = fechaMensaje; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}
