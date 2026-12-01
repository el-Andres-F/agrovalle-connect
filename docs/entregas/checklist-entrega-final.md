# Checklist de cierre documental — hasta Sprint 3

**Corte de evidencia:** 30 de noviembre de 2026. Este checklist resume lo comprobable en el repositorio y en las evidencias disponibles; no implica aprobación académica ni reemplaza las decisiones del equipo o del Product Owner. El Sprint 4 no se ejecutó.

## Evidencia disponible

- [x] URL pública de staging y respuesta HTTP 200 de `GET /api/v1/estado`, con perfil `staging` y PostgreSQL conectado; también se registró una escritura de prueba con respuesta `201 Created`. Ver [review del Sprint 3](../sprints/sprint-3/sprint-3-review.md).
- [x] Runs exitosos de CI #44 y CD #2 en GitHub Actions, enlazados en el [review del Sprint 3](../sprints/sprint-3/sprint-3-review.md).
- [x] Validación local `mvn clean verify`: 93 pruebas aprobadas, Checkstyle sin violaciones, 81,7 % de instrucciones y 61,09 % de ramas. Ver [métricas del tercer corte](../metrics/sprint-metrics-corte3.md) y sus [capturas](../metrics/img/).
- [x] Estado observado del tablero y límites WIP registrados en [Scrumban y protección de ramas](../scrumban-y-branch-protection.md).
- [x] Las evidencias de la auditoría cruzada se conservan identificadas como externas y no se presentan como cobertura de la versión actual.

## Confirmaciones que aún requieren al equipo o permisos

- [ ] Product Owner: registrar la lista y fuente oficial de municipios para HU-01 (REQ-HU01-08). El usuario cree que ya está aprobada, pero no confirmó el catálogo; el requisito sigue abierto.
- [ ] Equipo/docente: registrar formalmente la aprobación de ADR-002 (sesión HTTP frente a JWT) y el equipo la de ADR-003 (notificaciones Observer). El usuario solicita aprobar las decisiones actuales; falta constancia de las aprobaciones requeridas.
- [x] Estado de protección de `main`: el usuario confirma que está verificada y activa. Adjuntar captura de Settings/Rulesets o un PR de prueba si la entrega exige evidencia verificable.
- [ ] Equipo: reconciliar el tablero con el código. En el corte observado HU-03 figura en To Do y HU-09 en revisión, aunque la inspección registra funcionalidades relacionadas; no cambiar el tablero sin confirmar el estado con sus responsables.
- [x] Sprint 2: el usuario confirma que no hay registro de demo ni retroalimentación del Product Owner; se deja constancia de esa ausencia en el review, sin inventar evidencia.
- [x] Datos personales: el usuario indica que no se requieren números de identificación ni firmas; no se incluyen.
- [ ] Antes de cargar: revisar que el PDF oficial de entrega incluya las evidencias vigentes y que cualquier dato no verificable quede declarado como tal.

## Alcance funcional observado

La inspección de código registra 6 historias completas (41 SP), 3 parciales (11 SP) y 6 no iniciadas (27 SP). Esto describe el estado funcional observado, no la velocidad por sprint. Las parciales son HU-04 (filtro sin municipio), HU-10 (sin comprobante) y HU-14 (Observer sin publicador ni endpoint de lectura). Ver el detalle y la conciliación con el tablero en [métricas del tercer corte](../metrics/sprint-metrics-corte3.md).

La velocidad por sprint, el CFD histórico y Lead/Cycle Time no se completan porque las fuentes consultadas no contienen datos suficientes para calcularlos. No inferirlos del conteo actual de tarjetas ni de fechas de cierre de issues.
