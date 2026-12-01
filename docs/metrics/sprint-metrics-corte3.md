# Métricas ágiles — Tercer corte (Sprint 1 a Sprint 3)

> **Cómo leer este documento.** Los datos de código y pruebas proceden del repositorio y de ejecuciones verificadas. Las cifras del tablero son una captura de GitHub Projects consultada el 30-nov-2026; sus gráficas cuentan issues, no Story Points. No se infieren fechas de transición ni velocidad por sprint cuando el tablero no las muestra.

**Equipo:** Andrés Camilo Fuelagan Cuastumal, Juan David Chicangana Rodríguez, Juan José Guerrero Ospina y Miguel Ángel Hurtado Arias.

## 1. Alcance entregado vs. Product Backlog (79 SP)

Estado de cada historia según la inspección del código a 30-nov-2026 **[DATO VERIFICADO por inspección; confirmar con el equipo]**:

| HU | Historia | SP | Estado | Evidencia |
|---|---|---:|---|---|
| HU-01 | Registro de agricultores | 5 | Hecha | `RegistroService.registrarProductor` |
| HU-02 | Publicación de productos | 5 | Hecha | `POST /api/v1/productos`, `POST /api/v1/vendedor/productos` |
| HU-03 | Precios promedio | 8 | Hecha | `GET /api/v1/precios/promedio` |
| HU-04 | Filtro de categorías | 3 | **Parcial** (categoría sí, municipio no) | `ProductoController.obtenerProductos(categoria)` |
| HU-05 | Contacto directo | 5 | No iniciada | — |
| HU-06 | Registro de compradores | 5 | Hecha | `RegistroService.registrarComprador` |
| HU-07 | Solicitar transporte | 8 | No iniciada | — |
| HU-08 | Seguimiento del envío | 5 | No iniciada | — |
| HU-09 | Pago seguro (Wompi PSE) | 13 | Hecha | `PagoPseController`, `CheckoutStrategy` |
| HU-10 | Confirmación de pago | 3 | **Parcial** (confirma y descuenta inventario; no genera comprobante) | `PagoInventarioService` |
| HU-11 | Calificación del vendedor | 3 | No iniciada | — |
| HU-12 | Calificación del comprador | 3 | No iniciada | — |
| HU-13 | Historial de compras | 5 | Hecha | `GET /api/v1/pedidos/mios` |
| HU-14 | Notificaciones del pedido | 5 | **Parcial** (listener Observer sin publicador ni endpoint de lectura) | `NotificacionPedidoListener` |
| HU-15 | Favoritos | 3 | No iniciada | — |

| Resumen | Historias | Story Points |
|---|---:|---:|
| Hechas | 6 | 41 |
| Parciales | 3 | 11 |
| No iniciadas | 6 | 27 |
| **Total** | **15** | **79** |

Alcance completamente terminado: **41 / 79 SP ≈ 52 %**; con las parciales a medias, aproximadamente 58 %.

**Conciliación con el tablero:** al corte consultado, HU-03 figura en To Do y HU-09 en revisión, aunque la inspección del código registra funcionalidades relacionadas con ambas. El estado del tablero y el estado funcional del código son fuentes distintas; el equipo debe reconciliar esas tarjetas antes de reportarlas como completadas en el tablero.

## 2. Velocity (Story Points por Sprint)

| Sprint | Fechas y duración calendario | Comprometidos (SP) | Completados (DoD 100 %) | Fuente y observaciones |
|---|---|---:|---:|---|
| Sprint 1 | 30-sep → 14-oct-2026 (15 días calendario) | 10 | No verificable como DoD 100 %; el review reporta 10 SP implementados parcialmente y validación técnica pendiente | [Planificación](../sprints/sprint-1/sprint-1-planning.md) y [review](../sprints/sprint-1/sprint-1-review.md). El review está fechado 30-sep, antes de la fecha de cierre planificada; confirmar la fecha real. |
| Sprint 2 | 15-oct → 4-nov-2026 (21 días calendario) | No documentado | No verificable por sprint. El review enumera 23 SP nominales como hechos, pero HU-01 y HU-06 se repiten del Sprint 1; las vistas públicas consultadas no muestran una distribución de esos items por iteración | [Bitácora](../sprints/sprint-2/bitacora-daily-sprint-2.md) y [review](../sprints/sprint-2/sprint-2-review.md). |
| Sprint 3 | Inicio no documentado; review/cierre reportado el 12-nov-2026 (duración no verificable) | No documentado | No documentado en Story Points. El reporte técnico posterior registra 5 de 5 tareas completadas; esas tareas no tienen estimación en SP | [Review](../sprints/sprint-3/sprint-3-review.md) y [reporte técnico](../sprints/sprint-3/batch-report.yaml). |

Los días indicados son días calendario, contando ambas fechas del intervalo; no equivalen a días laborables ni a duración efectiva de trabajo. La fecha de inicio del Sprint 3 y las estimaciones/velocidades de los Sprints 2 y 3 deben confirmarse en el tablero antes de reportarlas como datos reales.

### Captura del tablero al 30-nov-2026

| Estado actual | Issues | Estimación visible en el tablero |
|---|---:|---:|
| Backlog | 4 | 5 SP |
| To Do | 5 | 27 SP |
| En curso | 0 (límite 3) | 0 SP |
| En revisión | 1 (límite 2) | 12 SP |
| Hecho | 5 | 23 SP |
| **Total** | **15** | **67 SP estimados** |

El tablero deja sin estimación HU-08, HU-11 y HU-12 (11 SP según el backlog), y muestra HU-09 con 12 SP frente a los 13 SP del backlog. Por eso sus estimaciones suman 67 SP, no los 79 SP del backlog. El estado actual del tablero tampoco equivale a la velocidad de cada sprint.

El Burn up de Insights cubre 24-sep a 1-dic (fecha final mostrada por GitHub en UTC): registra 8 issues abiertos y 2 completados hasta el 4-nov; el 5-nov pasa a 10 abiertos y 5 completados, y se mantiene así hasta el final del gráfico. Es un conteo de issues, no de puntos ni de trabajo por sprint.

**Figura 1 — Burn up de GitHub Projects (conteo de issues, no velocity en SP):**

![Burn up de GitHub Projects, consultado el 30-nov-2026](./img/burnup-github-projects-2026-11-30.png)

> Observación honesta para la sustentación: el Sprint 1 Review reporta 10 SP implementados, pero califica HU-01 y HU-06 como parciales por validación técnica pendiente. El Sprint 2 Review vuelve a listarlas como hechas. Hay que aclarar si hubo trabajo arrastrado/retrabajo o un error de registro; hasta entonces no contar esos puntos dos veces al calcular velocity.

## 3. Burndown / Burnup, CFD y Lead/Cycle Time

| Métrica | Cómo obtenerla | Archivo |
|---|---|---|
| Burndown / Burnup | GitHub Projects → Insights → "Burn up" | Burn up de conteo de issues adjunto arriba. **No es una gráfica de velocity ni está separada por sprint.** |
| CFD | Insights → "Cumulative Flow Diagram" | No hay CFD histórico disponible en las vistas públicas consultadas. La gráfica de estado adjunta es un corte actual y no permite inferir flujo pasado. |
| Lead Time | Fecha de creación de la tarjeta → fecha en Done | No calculable con confianza: las fechas de cierre de algunos issues no coinciden con el cambio histórico de estado del item en Projects. Se necesita el historial de estado de las tarjetas. |
| Cycle Time | Fecha en que pasó a In Progress → fecha en Done | No calculable: la vista pública consultada no expone las fechas de transición a En curso y Hecho. |

Definiciones para la inquisición técnica:

- **Lead Time:** tiempo total desde que se pide el trabajo hasta que se entrega (incluye la espera en Backlog).
- **Cycle Time:** tiempo desde que el equipo empieza a trabajar la tarjeta hasta que termina.
- **WIP Limit:** En curso ≤ 3 y En revisión ≤ 2 (ver `docs/scrumban-y-branch-protection.md`). Un CFD estable muestra bandas paralelas; una banda de "In Progress" que se ensancha indica cuello de botella.

**Figura 2 — Estado actual del tablero (corte del 30-nov-2026; no es un CFD histórico):**

![Conteo actual de issues por estado en GitHub Projects](./img/kanban-status-github-projects-2026-11-30.png)

## 4. Métricas de calidad

Última ejecución local verificada (30-nov-2026, `mvn clean verify` con H2) **[DATO VERIFICADO]**:

| Indicador | Resultado | Umbral |
|---|---:|---:|
| Pruebas ejecutadas | 93 (0 fallos, 0 errores, 0 omitidas) | 100 % pasan |
| Cobertura de instrucciones (JaCoCo) | 81,7 % | ≥ 60 % |
| Cobertura de ramas (JaCoCo) | **61,09 %** | ≥ 60 % |
| Checkstyle | 0 violaciones | 0 |

Cobertura por paquete (instrucciones / ramas): `servicio` 83 % / 62 %, `controlador` 64 % / 55 %, `modelo` 92 % / 25 %, `dto` 94 % / n/a.

> **Riesgo:** la cobertura de ramas está 1,09 puntos porcentuales por encima del umbral. Cualquier clase nueva con condicionales y sin pruebas puede romper el gate de `ci.yml` y `cd.yml` y bloquear el despliegue. Si se agrega código antes de la sustentación, añadir sus pruebas en el mismo commit.

**Auditoría cruzada recibida (26-nov-2026):** el informe del Grupo 2 atribuye a AgroValle Connect 100 % sobre 30 instrucciones, 6 líneas y 3 clases, bajo paquetes `co.edu.uniajc.agrovalle.*`. No coincide con el repositorio público actual en `main`, que usa Java 17, Spring Boot 4.1.1 y el paquete `com.agrovalle.connect`; por tanto, se conserva como evidencia externa, pero **no sustituye** el reporte local de JaCoCo de esta versión.

![Captura JaCoCo adjunta al informe de auditoría cruzada del 26-nov-2026; no representa la cobertura confirmada de la versión actual](./img/jacoco-auditoria-cruzada-26-nov-2026.png)

**Figura 3 — Reporte JaCoCo local de la versión actual, generado el 30-nov-2026 con `mvn clean verify`:**

![Reporte JaCoCo local: 81,7 % de instrucciones y 61,09 % de ramas](./img/jacoco-local-verify-2026-11-30.png)
