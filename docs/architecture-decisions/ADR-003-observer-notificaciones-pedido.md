# ADR-003: Patrón Observer con eventos de Spring para las notificaciones de pedido (HU-14)

* **Estado:** Propuesto; el usuario solicita aprobar la decisión adoptada. Falta registrar la aprobación formal del equipo.
* **Fecha:** 2026-11-25
* **Autores:** Célula de Desarrollo AgroValle Connect
* **Contexto Técnico:** Asignatura Ingeniería de Software II - UNIAJC

## Contexto y Problemática

HU-14 exige notificar al comprador cuando cambia el estado de su pedido. `PedidoService` no debe conocer cómo se notifica,
para respetar el principio de responsabilidad única y el de abierto/cerrado.

## Opciones Consideradas

1. **Llamar directamente a un servicio de notificaciones desde `PedidoService`.** Simple, pero acopla ambos servicios.
2. **Observer con `ApplicationEventPublisher` y `@EventListener`.** `PedidoService` publica `EstadoPedidoCambiadoEvent` y
   `NotificacionPedidoListener` reacciona. Se pueden agregar observadores (correo, WhatsApp) sin tocar el publicador.

## Decisión Adoptada

Se adopta la **Opción 2**. El listener es síncrono y participa en la misma transacción del cambio de estado.

## Consecuencias y Mantenibilidad

* **Positivas:** bajo acoplamiento, fácil de probar con Mockito, extensible.
* **Negativas / Limitaciones:** al ser síncrono, un fallo del observador revierte el cambio de estado. Si se agregan canales externos,
  habrá que pasar a `@TransactionalEventListener` y a ejecución asíncrona.
