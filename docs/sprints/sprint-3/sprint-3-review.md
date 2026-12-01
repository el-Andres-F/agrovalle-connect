# Sprint 3 Review — AgroValle Connect

**Fecha:** 12 de noviembre de 2026 · **Rama evaluada:** `main` · **Laboratorio:** Despliegue Continuo (CD), GitHub Secrets y ADRs (Sesión 12).

## Incremento demostrado

| Entregable | Estado | Evidencia | Observación |
|---|---|---|---|
| Perfil de Staging | Entregado | `src/main/resources/application-staging.yml` | Credenciales de BD y administrador desde variables de entorno. |
| GitHub Secrets | Uso verificado indirectamente en el despliegue a staging | Settings > Secrets and variables > Actions | El run exitoso indica que el webhook y la URL de staging funcionaron; los valores de Secrets no se exponen ni se incluyen en el repositorio. La conexión de base de datos respondió correctamente. |
| Pipeline CD | Ejecutado con éxito en staging | [.github/workflows/cd.yml](../../../.github/workflows/cd.yml) | Run #2 del 26-nov-2026: [resultado en GitHub Actions](https://github.com/el-Andres-F/agrovalle-connect/actions/runs/45831290787). El pipeline CI asociado también terminó en verde: [run CI #44](https://github.com/el-Andres-F/agrovalle-connect/actions/runs/45831290645). |
| ADR | Entregado | `docs/architecture-decisions/ADR-001-despliegue-produccion-paas.md` | Plantilla Nygard. |
| Endpoint de verificación | Entregado | `GET /api/v1/estado` (`EstadoController`) | Cubierto por `EstadoControllerTest`. |

## Evidencia en vivo (Staging)

- **URL pública de Staging:** https://agrovalle-connect-9xky.onrender.com
- **Estado verificado el 30 de noviembre de 2026:** `GET /api/v1/estado` respondió HTTP 200; el cuerpo reportó `perfil: staging` y `baseDatos: PostgreSQL Connected`.
- **Comando ejecutado:**

```bash
curl -X GET https://agrovalle-connect-9xky.onrender.com/api/v1/estado
```

- **Respuesta HTTP 200 OK obtenida:** HTTP 200 OK

```json
{
  "aplicacion": "AgroValle Connect",
  "perfil": "staging",
  "estado": "OK",
  "baseDatos": "PostgreSQL Connected"
}
```

- **Prueba de escritura:** `POST /api/v1/auth/register` con el DTO de comprador → **201 Created**

```json
{
  "id": 10,
  "tipo": "COMPRADOR",
  "nombre": "Comprador API"
}
```

- **Run en verde de GitHub Actions (`cd.yml`):** https://github.com/el-Andres-F/agrovalle-connect/actions/runs/45831290787
