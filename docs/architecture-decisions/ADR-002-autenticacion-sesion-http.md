# ADR-002: Autenticación por sesión HTTP con BCrypt (sin JWT) 

* **Estado:** Propuesto; el usuario solicita aprobar la decisión adoptada. Falta registrar la aprobación formal del equipo y de la docente.
* **Fecha:** 2026-11-18
* **Autores:** Célula de Desarrollo AgroValle Connect
* **Contexto Técnico:** Asignatura Ingeniería de Software II - UNIAJC

## Contexto y Problemática

Los documentos asignados por el docente  describen un inicio de sesión con token JWT. La aplicación implementada autentica con `HttpSession`
(`AuthController`, `AutenticacionService`) y cifra las contraseñas con BCrypt (`spring-security-crypto`). Las pantallas estáticas
del cliente y del administrador dependen de la cookie de sesión.

## Opciones Consideradas

1. **Mantener sesión HTTP.** No requiere cambios en el frontend ni en las pruebas existentes. La sesión vive en memoria de una sola instancia.
2. **Migrar a JWT con Spring Security.** Es stateless y escala horizontalmente, pero exige agregar Spring Security, un filtro por petición,
   gestión de la clave `JWT_SECRET_VAR` y reescribir el frontend y las pruebas.

## Decisión Adoptada

Se mantiene la **Opción 1** para esta entrega. Los diagramas UML modelan el flujo real. La variable `JWT_SECRET_VAR` del perfil
`application-staging.yml` queda reservada para una migración futura.

## Consecuencias y Mantenibilidad

* **Positivas:** menor riesgo antes de la sustentación; el comportamiento documentado coincide con el código.
* **Negativas / Limitaciones:** las sesiones se pierden al reiniciar el contenedor (por ejemplo, en el *cold start* del PaaS) y no escalan a varias instancias sin un almacén compartido.
* **Evolución:** si la docente exige JWT, se registrará un ADR que reemplace a este.
