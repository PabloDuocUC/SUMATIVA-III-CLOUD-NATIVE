package cl.duoc.tickets.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "tickets.exchange";
    public static final String DLX = "tickets.dlx";
    public static final String COLA_1 = "tickets.cola1";
    public static final String COLA_2 = "tickets.cola2.errores";
    public static final String RK_COLA_1 = "ticket.cola1";
    public static final String RK_COLA_2 = "ticket.cola2";

    @Bean
    public DirectExchange ticketsExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(DLX);
    }

    // Cola 1: los mensajes rechazados se desvian a la cola 2 mediante el DLX
    @Bean
    public Queue cola1() {
        return QueueBuilder.durable(COLA_1)
                .deadLetterExchange(DLX)
                .deadLetterRoutingKey(RK_COLA_2)
                .build();
    }

    // Cola 2: almacena los mensajes con error
    @Bean
    public Queue cola2() {
        return QueueBuilder.durable(COLA_2).build();
    }

    @Bean
    public Binding bindingCola1() {
        return BindingBuilder.bind(cola1()).to(ticketsExchange()).with(RK_COLA_1);
    }

    @Bean
    public Binding bindingCola2() {
        return BindingBuilder.bind(cola2()).to(dlxExchange()).with(RK_COLA_2);
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }
}
