# Arquitectura MVC (4 capas), SOLID y patrones GoF — AgroValle Connect

Documento consolidado para la entrega final (reemplaza a `arquitectura-4-capas.md` y `principios-solid-strategy.md` del segundo corte). Diagramas UML: [diagramas-uml.md](diagramas-uml.md). Decisiones: [`../architecture-decisions/`](../architecture-decisions/).

## 0. Equivalencia de nombres de paquetes

El código está escrito en español; la rúbrica usa nombres en inglés. Son la misma capa:

| Capa (rúbrica) | Paquete real en `com.agrovalle.connect` | Contenido |
|---|---|---|
| `controller/` | `controlador/` | `@RestController` y controladores de páginas estáticas |
| `dto/` | `dto/` | Records de entrada/salida (`RegistroRequest`, `PagoPseResponse`, …) |
| `service/` | `servicio/` | `@Service` + `@Transactional`; `CheckoutStrategy`, listener Observer |
| `repository/` | `repositorio/` | Interfaces Spring Data JPA |
| `model/` | `modelo/` | Entidades JPA |
| (apoyo) | `evento/`, `excepcion/` | Evento de dominio Observer; excepciones y `ManejadorErrores` |

## 1. Arquitectura MVC en cuatro capas

### Límites

1. **Presentación y API:** controladores `@RestController` reciben HTTP/JSON, aplican autorización de sesión y traducen respuestas HTTP. Los contratos de entrada/salida están en `dto`.
2. **Servicio y dominio:** `AutenticacionService`, `RegistroService`, `ProductoService`, `ProductorService`, `PagoPseService`, `PedidoService` y `AdminResumenService` implementan casos de uso y límites transaccionales. El checkout consume la abstracción `CheckoutStrategy`.
3. **Acceso a datos:** repositorios Spring Data (`JpaRepository`) encapsulan consultas y CRUD; los controladores REST delegan en servicios en los flujos de autenticación, productores, catálogo, pedidos, pagos y resumen.
4. **Persistencia:** PostgreSQL almacena entidades y relaciones JPA; `schema.sql` crea/ajusta las tablas y claves del modelo.

### Flujo representativo

`Navegador → ProductoController → ProductoService → ProductoRepository → PostgreSQL`

Para un checkout: `Navegador → PagoPseController → PagoPseService → CheckoutStrategy` y `PedidoRepository / ProductoRepository / CompradorRepository → PostgreSQL`.

El flujo de registro de productor valida nombre, ubicación y cédula dentro de `RegistroService`; la unicidad está respaldada por índice único en PostgreSQL. La política del catálogo de municipios se mantiene pendiente de confirmación del Product Owner.

### Despliegue

La vista de despliegue PlantUML es [diagramas/despliegue.puml](diagramas/despliegue.puml) y el diagrama 7 de [diagramas-uml.md](diagramas-uml.md): cliente HTTP, servidor Java 17 LTS/Spring Boot-Tomcat en puerto 8080 y servidor PostgreSQL en 5432.

## 2. Patrones GoF y Enterprise — estado real

| Patrón | Dónde está | Estado |
|---|---|---|
| Repository | `repositorio/*Repository` (Spring Data JPA) | Implementado |
| DTO | `dto/*` (records) entre controladores y servicios | Implementado |
| IoC / Inyección de dependencias | Inyección por constructor en controladores y servicios | Implementado |
| Builder / Factory | Constructores de entidades y records; `RegistroService` crea según `TipoUsuario` | Parcial (sin clases Builder/Factory explícitas) |
| Strategy | `CheckoutStrategy` ← `WompiPseCheckoutStrategy` (proveedor de pago) | Implementado para **pagos**. El Strategy de **fletes por municipio** que menciona la rúbrica **no existe** |
| Observer | `EstadoPedidoCambiadoEvent` + `NotificacionPedidoListener` (`@EventListener`) | **Parcial:** el listener y su prueba existen, pero nada publica el evento (ver [ADR-003](../architecture-decisions/ADR-003-observer-notificaciones-pedido.md)) |

## 3. Evidencia de SOLID y GoF Strategy

### SOLID

| Principio | Evidencia actual | Resultado buscado |
|---|---|---|
| SRP | `PagoPseController` adapta HTTP; `PagoPseService` valida carrito, calcula total y registra pedido; `WompiPseCheckoutStrategy` firma y genera URL. | Cada clase concentra una razón principal de cambio. |
| OCP | `PagoPseService` depende de `CheckoutStrategy`, no de Wompi. | Nuevos proveedores implementan la interfaz sin cambiar las reglas de cálculo/registro del pedido. |
| LSP | `WompiPseCheckoutStrategy` cumple el contrato `CheckoutStrategy`. | Una segunda estrategia debe respetar `disponible()` y producir una URL válida cuando está habilitada. |
| ISP | `CheckoutStrategy` expone únicamente disponibilidad y creación de URL de checkout. | Los consumidores no dependen de operaciones de proveedor que no usan. |
| DIP | El servicio de aplicación recibe `CheckoutStrategy` por constructor y los adaptadores REST reciben servicios. | Las políticas de aplicación dependen de abstracciones y no construyen clientes concretos de proveedor. |

### Patrón GoF: Strategy

`CheckoutStrategy` define el comportamiento intercambiable del checkout. `WompiPseCheckoutStrategy` implementa la firma de integridad y la URL hospedada de Wompi; `PagoPseService` consulta la disponibilidad y delega la generación del enlace. El cálculo de subtotal y la persistencia del pedido permanecen en la capa de aplicación, no en el controlador.

**Extensión pendiente:** si el producto incorpora otro proveedor de pago, se añadirá otra implementación y una política de selección; no se deben guardar llaves en el código fuente.

### Red-Green-Refactor / AAA

Las pruebas unitarias con Mockito separan Arrange (stubs y datos), Act (invocación del servicio) y Assert (resultado/errores/verificaciones). El historial local no constituye evidencia del orden temporal Red-Green-Refactor; la célula debe conservar capturas o commits de cada fase para acreditarlo formalmente.
