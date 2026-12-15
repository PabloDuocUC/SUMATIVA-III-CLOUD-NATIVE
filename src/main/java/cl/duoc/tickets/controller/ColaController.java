package cl.duoc.tickets.controller;

import cl.duoc.tickets.config.RabbitMQConfig;
import cl.duoc.tickets.messaging.TicketConsumer;
import cl.duoc.tickets.model.TicketCola;
import cl.duoc.tickets.repository.TicketColaRepository;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.QueueInformation;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cola")
public class ColaController {

    private final TicketConsumer consumer;
    private final TicketColaRepository repository;
    private final AmqpAdmin amqpAdmin;

    public ColaController(TicketConsumer consumer, TicketColaRepository repository, AmqpAdmin amqpAdmin) {
        this.consumer = consumer;
        this.repository = repository;
        this.amqpAdmin = amqpAdmin;
    }

    // Consume la cola 1 y guarda en Oracle
    @PostMapping("/consumir")
    public Map<String, Integer> consumir() {
        return consumer.consumirCola1();
    }

    // Mensajes pendientes en cada cola
    @GetMapping("/estado")
    public Map<String, Integer> estado() {
        return Map.of(
                RabbitMQConfig.COLA_1, mensajes(RabbitMQConfig.COLA_1),
                RabbitMQConfig.COLA_2, mensajes(RabbitMQConfig.COLA_2));
    }

    // Registros guardados en la tabla TICKETS_COLA
    @GetMapping("/registros")
    public List<TicketCola> registros() {
        return repository.findAll();
    }

    private int mensajes(String cola) {
        QueueInformation info = amqpAdmin.getQueueInfo(cola);
        return info == null ? 0 : info.getMessageCount();
    }
}
