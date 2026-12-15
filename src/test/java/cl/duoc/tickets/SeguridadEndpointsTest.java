package cl.duoc.tickets;

import cl.duoc.tickets.config.RabbitMQConfig;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import software.amazon.awssdk.services.s3.S3Client;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
class SeguridadEndpointsTest {

    @Autowired MockMvc mvc;
    @MockBean S3Client s3Client;
    @MockBean RabbitTemplate rabbitTemplate;

    private static final RequestPostProcessor ADMIN = jwt().authorities(new SimpleGrantedAuthority("admin"));
    private static final RequestPostProcessor CLIENTE = jwt().authorities(new SimpleGrantedAuthority("cliente"));

    private static String ticket(String evento, String asiento) {
        return """
                {"eventoId":"%s","eventoNombre":"Concierto","usuario":"pablo","precio":15000,"estado":"VENDIDO","asiento":"%s"}
                """.formatted(evento, asiento);
    }

    @Test
    void sinTokenRetorna401() throws Exception {
        mvc.perform(get("/api/tickets")).andExpect(status().isUnauthorized());
    }

    @Test
    void adminGeneraTicketYSeEnviaACola1() throws Exception {
        mvc.perform(post("/api/tickets").with(ADMIN)
                .contentType(MediaType.APPLICATION_JSON).content(ticket("EVT1", "A1")))
                .andExpect(status().isCreated());
        verify(rabbitTemplate).convertAndSend(eq(RabbitMQConfig.EXCHANGE), eq(RabbitMQConfig.RK_COLA_1), any(Object.class));
    }

    @Test
    void asientoOcupadoSeEnviaACola2() throws Exception {
        mvc.perform(post("/api/tickets").with(ADMIN)
                .contentType(MediaType.APPLICATION_JSON).content(ticket("EVT2", "B1")))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/tickets").with(ADMIN)
                .contentType(MediaType.APPLICATION_JSON).content(ticket("EVT2", "B1")))
                .andExpect(status().isConflict());
        verify(rabbitTemplate).convertAndSend(eq(RabbitMQConfig.DLX), eq(RabbitMQConfig.RK_COLA_2), any(Object.class));
    }

    @Test
    void clienteNoPuedeGenerarRetorna403() throws Exception {
        mvc.perform(post("/api/tickets").with(CLIENTE)
                .contentType(MediaType.APPLICATION_JSON).content(ticket("EVT3", "C1")))
                .andExpect(status().isForbidden());
    }

    @Test
    void clientePuedeDescargar() throws Exception {
        // 404 porque no hay tickets del usuario: la autorizacion si paso
        mvc.perform(get("/api/tickets/usuario/sin-tickets/descarga").with(CLIENTE))
                .andExpect(status().isNotFound());
    }

    @Test
    void adminNoPuedeDescargarRetorna403() throws Exception {
        mvc.perform(get("/api/tickets/evento/EVT1/descarga").with(ADMIN))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteNoPuedeConsumirCola() throws Exception {
        mvc.perform(post("/api/cola/consumir").with(CLIENTE)).andExpect(status().isForbidden());
    }

    @Test
    void adminVeEstadisticas() throws Exception {
        mvc.perform(post("/api/tickets").with(ADMIN)
                .contentType(MediaType.APPLICATION_JSON).content(ticket("EVT4", "D1")))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/eventos/EVT4/estadisticas").with(ADMIN))
                .andExpect(status().isOk());
    }
}
