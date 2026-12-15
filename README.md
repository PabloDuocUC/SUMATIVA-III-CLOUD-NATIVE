# Sistema de Gestión de Reservas de Eventos con Tickets – CDY2204

Backend Spring Boot 3 (Java 17) securitizado con Spring Security + JWT de Azure AD (Microsoft Entra External ID), expuesto mediante AWS API Gateway (HTTP API con JWT Authorizer). Los tickets se guardan en AWS S3 y cada operación se publica en RabbitMQ. Todo corre con Docker en EC2.

## Arquitectura

Postman → API Gateway (JWT Authorizer) → EC2 (Docker: Spring Boot + RabbitMQ + Oracle Database) → S3

## Colas (RabbitMQ)

| Cola | Exchange / routing key | Uso |
|---|---|---|
| `tickets.cola1` | `tickets.exchange` / `ticket.cola1` | Tickets procesados correctamente |
| `tickets.cola2.errores` | `tickets.dlx` / `ticket.cola2` | Tickets con error (DLX de la cola 1) |

- `TicketProducer` publica en la cola 1; si la operación falla, publica en la cola 2.
- `POST /api/cola/consumir` lee la cola 1 y guarda en Oracle (tabla `TICKETS_COLA`). Un mensaje que no se puede guardar se rechaza y el DLX lo envía a la cola 2.

## Endpoints (todos requieren token JWT)

| Requisito | Método y ruta | Rol |
|---|---|---|
| Generar tickets (sube a S3 automáticamente) | POST /api/tickets | admin |
| Subir tickets a S3 | POST /api/tickets/{id}/s3 | admin |
| Descargar tickets por usuario | GET /api/tickets/usuario/{usuario}/descarga | cliente |
| Descargar tickets por evento | GET /api/tickets/evento/{eventoId}/descarga | cliente |
| Modificar detalles del ticket | PUT /api/tickets/{id} | admin |
| Eliminar ticket específico | DELETE /api/tickets/{id} | admin |
| Estadísticas por evento | GET /api/eventos/{eventoId}/estadisticas | admin |
| Consumir cola 1 y guardar en Oracle | POST /api/cola/consumir | admin |
| Estado de las colas | GET /api/cola/estado | admin |
| Registros guardados en Oracle | GET /api/cola/registros | admin |
| Listar tickets | GET /api/tickets | admin |

El rol viene en el claim `roles` del token.

## Ejecución con Docker

```bash
cp .env.example .env   # completar valores
docker compose up -d --build
docker logs -f tickets-api
```

- RabbitMQ Management: `http://<host>:15672` (guest/guest)
- Las credenciales de S3 se obtienen del rol de la instancia EC2 (LabInstanceProfile).

## Pruebas

Importar `postman/CDY2204-Tickets.postman_collection.json` y completar `baseUrl`, `token_admin` y `token_cliente`.
