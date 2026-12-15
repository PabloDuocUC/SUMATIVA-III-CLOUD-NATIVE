package cl.duoc.tickets.messaging;

import cl.duoc.tickets.config.RabbitMQConfig;
import cl.duoc.tickets.dto.TicketMensaje;
import cl.duoc.tickets.model.TicketCola;
import cl.duoc.tickets.repository.TicketColaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.GetResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

// Consume la cola 1 y guarda cada mensaje en Oracle (tabla TICKETS_COLA)
@Component
public class TicketConsumer {

    private static final Logger log = LoggerFactory.getLogger(TicketConsumer.class);
    private static final int MAX_MENSAJES = 100;

    private final RabbitTemplate rabbitTemplate;
    private final TicketColaRepository repository;
    private final ObjectMapper objectMapper;

    public TicketConsumer(RabbitTemplate rabbitTemplate, TicketColaRepository repository, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    public Map<String, Integer> consumirCola1() {
        int guardados = 0;
        int rechazados = 0;
        for (int i = 0; i < MAX_MENSAJES; i++) {
            Boolean ok = rabbitTemplate.execute(channel -> {
                GetResponse respuesta = channel.basicGet(RabbitMQConfig.COLA_1, false);
                if (respuesta == null) {
                    return null;
                }
                long tag = respuesta.getEnvelope().getDeliveryTag();
                try {
                    guardar(objectMapper.readValue(respuesta.getBody(), TicketMensaje.class));
                    channel.basicAck(tag, false);
                    return true;
                } catch (Exception e) {
                    // Sin requeue: el DLX lo envia a la cola 2
                    log.warn("Mensaje rechazado: {}", e.getMessage());
                    channel.basicReject(tag, false);
                    return false;
                }
            });
            if (ok == null) {
                break;
            }
            if (ok) guardados++; else rechazados++;
        }
        return Map.of("guardadosEnOracle", guardados, "enviadosACola2", rechazados);
    }

    private void guardar(TicketMensaje m) {
        if (m.ticketId() == null || m.operacion() == null) {
            throw new IllegalArgumentException("Mensaje sin ticketId u operacion");
        }
        TicketCola registro = new TicketCola();
        registro.setTicketId(m.ticketId());
        registro.setOperacion(m.operacion());
        registro.setEventoId(m.eventoId());
        registro.setEventoNombre(m.eventoNombre());
        registro.setUsuario(m.usuario());
        registro.setPrecio(m.precio());
        registro.setEstado(m.estado());
        registro.setAsiento(m.asiento());
        registro.setFechaMensaje(m.fecha());
        repository.save(registro);
    }
}
