package cl.duoc.tickets.messaging;

import cl.duoc.tickets.config.RabbitMQConfig;
import cl.duoc.tickets.dto.TicketMensaje;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

// Publica los tickets en la cola 1 y los que fallan en la cola 2
@Component
public class TicketProducer {

    private static final Logger log = LoggerFactory.getLogger(TicketProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public TicketProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void enviarCola1(TicketMensaje mensaje) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.RK_COLA_1, mensaje);
            log.info("Cola 1 <- ticket {} ({})", mensaje.ticketId(), mensaje.operacion());
        } catch (AmqpException e) {
            enviarCola2(mensaje.conError("Fallo envio a cola 1: " + e.getMessage()));
        }
    }

    public void enviarCola2(TicketMensaje mensaje) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.DLX, RabbitMQConfig.RK_COLA_2, mensaje);
            log.warn("Cola 2 <- ticket {} ({}): {}", mensaje.ticketId(), mensaje.operacion(), mensaje.error());
        } catch (AmqpException e) {
            log.error("No se pudo enviar a cola 2: {}", e.getMessage());
        }
    }
}
