# Scrumban y Branch Protection — configuración en GitHub

Estos controles pertenecen a la configuración hospedada de GitHub y no se activan con archivos del repositorio. Este documento registra el estado y los pasos.

## GitHub Projects

- **Tablero existente:** https://github.com/users/el-Andres-F/projects/2 (columnas Backlog, To Do, En curso, En revisión y Hecho).
- **Verificado el 30 de noviembre de 2026:** la vista pública muestra los límites WIP `0 / 3` en En curso y `1 / 2` en En revisión. No se modificaron tarjetas para producir esta evidencia.
- **Estado del tablero en ese corte:** Backlog 4, To Do 5, En curso 0, En revisión 1 y Hecho 5.

| Estado | Límite WIP |
|---|---:|
| Backlog / To Do | Sin límite |
| En curso (In progress) | 3 |
| En revisión (In review) | 2 |
| Hecho (Done) | Sin límite |

## Branch protection para `main`

Ruta: **Settings → Branches → Add branch protection rule** (o **Rules → Rulesets**).

1. Patrón de rama: `main`.
2. Activar **Require a pull request before merging** con **1 aprobación** requerida.
3. Activar **Dismiss stale pull request approvals when new commits are pushed**.
4. Activar **Require status checks to pass before merging** y seleccionar el check `build-and-test` (aparece después de haber corrido el workflow).
5. Activar **Require conversation resolution before merging**.
6. Activar **Do not allow bypassing the above settings** (incluye administradores) y bloquear force-push y eliminación.
7. Guardar y verificar con un PR de prueba que otro integrante apruebe.

## Estado de verificación

- **Historial al 4 de noviembre de 2026:** el workflow `ci.yml` terminó en verde sobre `main` (commit `89ae2ff`, integración del PR #29), que se integró sin revisiones registradas. En esa fecha no había evidencia de aprobación obligatoria.
- **Estado actual comunicado por el usuario:** la protección de `main` está verificada y activa. No se adjuntó captura de Settings/Rulesets ni enlace a un PR de prueba en este workspace; incluir una de esas evidencias si la entrega exige comprobación documental.
