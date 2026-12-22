# ADR 0001: Arquitectura hexagonal en order-service y despliegue inicial en ECS Fargate

- **Estado:** Aceptado
- **Fecha:** 22-12-2026
- **Contexto:** Evolución de `order-service` (Java 21 / Spring Boot 4.0.2) hacia estándares de producción con idempotencia, publicación fiable de eventos y despliegue en AWS.

## Decisión
1. **Fronteras hexagonales:**
    - `domain/repository/` mantiene únicamente el contrato del agregado (`OrderRepository`).
    - `application/port/out/` agrupa los puertos de integración técnica (`ProductValidatorPort`, `OutboxPort`, `IdempotencyPort`).
    - `OrderService` será Java puro (sin `@Service` ni `@Transactional`) y se cableará mediante `@Bean` en `infrastructure/config/`.
2. **Consistencia y transacciones:**
    - La validación síncrona de stock (`ProductValidatorPort`) se ejecuta **fuera** de la transacción de base de datos.
    - Pedido, clave de idempotencia y evento se persisten en PostgreSQL en una única transacción local (*Transactional Outbox*).
3. **Eventos de integración:**
    - Se publican DTOs versionados (`OrderCreatedV1`), nunca la entidad de dominio `Order` directamente.
4. **Infraestructura:**
    - Despliegue inicial en **AWS ECS Fargate** (evitando EKS por sobrecoste operativo) gestionado con Terraform/OpenTofu.

## Consecuencias
- **Positivas:** Menor riesgo de *dual write*, sin agotamiento de conexiones HikariCP por llamadas HTTP lentas, mayor testabilidad sin levantar contexto de Spring.
- **Costes / Trade-offs:** Mayor cantidad de mappers entre capas y necesidad de un *worker*/relay para drenar la tabla `outbox_events`.
