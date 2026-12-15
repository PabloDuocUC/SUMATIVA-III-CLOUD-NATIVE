package cl.duoc.tickets.controller;

import cl.duoc.tickets.dto.EstadisticasEvento;
import cl.duoc.tickets.dto.TicketRequest;
import cl.duoc.tickets.dto.TicketUpdateRequest;
import cl.duoc.tickets.model.Ticket;
import cl.duoc.tickets.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    // 1. Generar tickets
    @PostMapping("/tickets")
    public ResponseEntity<Ticket> generar(@Valid @RequestBody TicketRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.generar(request));
    }

    // Apoyo para las pruebas: listar tickets
    @GetMapping("/tickets")
    public List<Ticket> listar() {
        return service.listar();
    }

    // 2. Subir ticket a S3
    @PostMapping("/tickets/{id}/s3")
    public Map<String, Object> subirAS3(@PathVariable Long id) {
        Ticket t = service.subirAS3(id);
        return Map.of("mensaje", "Ticket subido a S3", "ticketId", t.getId(), "s3Key", t.getS3Key());
    }

    // 3a. Descargar tickets por usuario
    @GetMapping("/tickets/usuario/{usuario}/descarga")
    public ResponseEntity<byte[]> descargarPorUsuario(@PathVariable String usuario) {
        return zip(service.descargarPorUsuario(usuario), "tickets-usuario-" + usuario + ".zip");
    }

    // 3b. Descargar tickets por evento
    @GetMapping("/tickets/evento/{eventoId}/descarga")
    public ResponseEntity<byte[]> descargarPorEvento(@PathVariable String eventoId) {
        return zip(service.descargarPorEvento(eventoId), "tickets-evento-" + eventoId + ".zip");
    }

    // 4. Modificar detalles del ticket
    @PutMapping("/tickets/{id}")
    public Ticket modificar(@PathVariable Long id, @Valid @RequestBody TicketUpdateRequest request) {
        return service.modificar(id, request);
    }

    // 5. Eliminar ticket especifico
    @DeleteMapping("/tickets/{id}")
    public Map<String, Object> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return Map.of("mensaje", "Ticket eliminado (BD y S3)", "ticketId", id);
    }

    // 6. Estadisticas de ventas y reservas por evento
    @GetMapping("/eventos/{eventoId}/estadisticas")
    public EstadisticasEvento estadisticas(@PathVariable String eventoId) {
        return service.estadisticas(eventoId);
    }

    private ResponseEntity<byte[]> zip(byte[] contenido, String nombre) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre + "\"")
                .contentType(MediaType.parseMediaType("application/zip"))
                .body(contenido);
    }
}
