# ADR-004: Versión de Spring Boot utilizada (4.1.1) frente a la indicada en la especificación (3.x)

* **Estado:** Propuesto. Falta registrar la aprobación del equipo y de la docente.
* **Fecha:** 2026-12-01
* **Autores:** Célula de Desarrollo AgroValle Connect
* **Contexto Técnico:** Asignatura Ingeniería de Software I - UNIAJC

## Contexto y Problemática

La especificación de la entrega final indica Java 17 LTS y Spring Boot 3.x. El `pom.xml` del proyecto declara
`spring-boot-starter-parent` en versión **4.1.1** con Java 17. Las pruebas de controlador usan
`spring-boot-starter-webmvc-test`, un artefacto de la línea 4.x.

## Opciones Consideradas

1. **Mantener Spring Boot 4.1.1.** No exige cambios de código; las 93 pruebas y los pipelines ya se validaron con esta versión.
   Se aparta de la versión nominal de la especificación (3.x).
2. **Retroceder a Spring Boot 3.x.** Cumple la especificación al pie de la letra, pero exige cambiar dependencias de
   prueba y revalidar el proyecto completo (pruebas, Checkstyle, JaCoCo y despliegue) cerca de la fecha de sustentación.

## Decisión Adoptada

Se mantiene la **Opción 1** para esta entrega y se declara la diferencia de forma explícita. La arquitectura, los
patrones (Strategy y Observer), la persistencia con Spring Data JPA y Flyway y los pipelines son los mismos que en 3.x.

## Consecuencias y Mantenibilidad

* El equipo debe poder explicar en la sustentación que se trata de una versión mayor posterior y no de un error de configuración.
* Una migración a 3.x queda registrada como alternativa si la docente lo exige.
* Esta decisión debe aprobarse formalmente; hasta entonces su estado es *Propuesto*.
