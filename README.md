# AgroValle Connect

Plataforma digital para conectar a los productores del Valle del Cauca con mercados regionales y facilitar la comercializacion de productos agricolas.

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-build-C71A36?logo=apachemaven&logoColor=white)
![GitHub](https://img.shields.io/badge/GitHub-repository-181717?logo=github&logoColor=white)

## Vision del producto

AgroValle Connect integra productores locales, compradores y la cadena de suministro en un solo espacio digital. La plataforma busca mejorar la visibilidad de la oferta agricola, facilitar acuerdos comerciales y optimizar el movimiento de productos desde el campo hasta los mercados regionales.

### Declaracion de la Vision del Producto

> Para **productores del Valle del Cauca**, que **necesitan vender directo** sin depender de intermediarios,
> **AgroValle Connect** es **una plataforma web construida en Java y Spring Boot**
> que **conecta oferta y demanda a precio justo** entre agricultores y compradores regionales.
> A diferencia de **los intermediarios tradicionales de la cadena agricola**,
> nuestro producto **garantiza trazabilidad del pedido y contratos de API transparentes** entre las partes.


## Como funciona

### Aplicacion web

La aplicacion se ejecuta como un solo sitio Spring Boot. La tienda para compradores es la pagina de inicio; el panel de gestion comparte los mismos datos y API:


La conexión PostgreSQL se configura mediante `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`; define la contraseña local antes de iniciar la aplicación. No se almacenan credenciales de base de datos en el repositorio.
Ejecuta `./mvnw spring-boot:run` (en Windows, `mvnw.cmd spring-boot:run`) y abre `http://localhost:8080`. El carrito sigue almacenado en el navegador. Las páginas cliente, acceso, registro, cuenta y carrito están organizadas en sus respectivos directorios bajo `static/`.

### Acceso administrativo

Al iniciar, Hibernate crea la tabla `admin` junto con las demás entidades. El inicializador aprovisiona o actualiza el administrador solo si están configurados `AGROVALLE_ADMIN_USER` y `AGROVALLE_ADMIN_PASSWORD`; no hay credenciales predeterminadas en el repositorio. No existe registro público de administradores. La gestión de productores y productos y la ruta `/admin.html` requieren sesión de administrador.

Para desarrollo local, configura las variables privadas en PowerShell antes de iniciar la app. Sin usuario y contraseña configurados, el administrador no se aprovisiona:

```powershell
$env:AGROVALLE_ADMIN_USER = "admin"
$env:AGROVALLE_ADMIN_PASSWORD = "<una-clave-segura>"
$env:AGROVALLE_ADMIN_NOMBRE = "<nombre>"
$env:AGROVALLE_ADMIN_APELLIDO = "<apellido>"
$env:AGROVALLE_ADMIN_CORREO = "<correo>"
.\mvnw.cmd spring-boot:run
```

Si ejecutas desde una terminal que ya tiene Spring Boot iniciado, detenlo y vuelve a arrancarlo para aplicar los cambios de esquema y aprovisionamiento. En `/acceso/` hay un único formulario: el correo inicia sesión como cliente y el usuario administrador como administrador. El botón de PSE usa un checkout hospedado por Wompi y valida el total en servidor; para habilitar transacciones reales configura `WOMPI_PUBLIC_KEY`, `WOMPI_INTEGRITY_SECRET` y `WOMPI_REDIRECT_URL`. El checkout hospedado presenta PSE junto con los métodos habilitados en tu cuenta. Sin esas credenciales, el sitio explica que el pago no está configurado y no simula un cobro.

```mermaid
flowchart LR
    productor[Productor agricola] -->|Publica productos| plataforma((AgroValle Connect))
    comprador[Comprador regional] -->|Busca y solicita| plataforma
    plataforma -->|Conecta oferta y demanda| acuerdo[Acuerdo comercial]
    acuerdo --> logistica[Gestion de la cadena de suministro]
    logistica --> mercado[Mercado regional]

    classDef actor fill:#e8f3ed,stroke:#1f6f4a,color:#173b2b
    classDef core fill:#f4c95d,stroke:#a66b00,color:#3b2800
    classDef process fill:#e7eef7,stroke:#35618f,color:#1b344f
    class productor,comprador actor
    class plataforma core
    class acuerdo,logistica,mercado process
```

## Alcance inicial

- Registro y gestión de productores y compradores.
- Publicación y consulta de productos agrícolas.
- Solicitudes de compra y acuerdos comerciales.
- Seguimiento de la cadena de suministro.

## Equipo

| Integrantes |
| --- |
| Juan Chicangana |
| Andres Fuelagan |
| Juan Guerrero |
| Miguel Hurtado |

## Tecnologias

- Java 17
- Spring Boot 4.1.1 (ver [ADR-004](docs/architecture-decisions/ADR-004-version-spring-boot-4.md))
- Maven
- PostgreSQL, con migraciones Flyway (`src/main/resources/db/migration/V1__schema_inicial.sql`)
- Autenticación por sesión HTTP con BCrypt (ver [ADR-002](docs/architecture-decisions/ADR-002-autenticacion-sesion-http.md))
- Git y GitHub (CI y CD con GitHub Actions)

La cobertura mínima de JaCoCo requerida (desde el segundo corte) es 60 % en instrucciones y 60 % en ramas; el gate se valida con `mvn verify`.

## Seleccion de Java

El proyecto incluye un selector para cambiar entre las versiones de Java instaladas:

```powershell
. .\scripts\select-java.ps1
```

El selector permite elegir Java 8, 17, 21 o 26 cuando estan disponibles. La version elegida queda activa en la ventana actual de PowerShell. Para validar el proyecto con Java 17, selecciona esa version y ejecuta:

```powershell
.\mvnw.cmd test
```

## Activar los hooks de Husky

Los hooks de `.husky/pre-commit` solo se activan después de instalar las dependencias de Node una vez por clon (requiere Node.js 18+):

```
npm install
```

El script `prepare` de `package.json` ejecuta `husky` y configura `core.hooksPath`. Desde ese momento cada `git commit` corre `./mvnw test` y `./mvnw checkstyle:check`.

## Estrategia de ramas: GitFlow

Se utiliza GitFlow para separar el desarrollo de nuevas funcionalidades de las versiones estables:

- `main`: versiones estables y entregables.
- `develop`: integración de funcionalidades.
- `feature/*`: desarrollo de historias de usuario.
- `fix/*`: correcciones puntuales.

El flujo esperado es integrar los cambios mediante Pull Requests revisados por otro integrante del equipo; la aplicación efectiva de esta regla depende de la protección configurada en GitHub.

**Justificación:** el equipo optó por GitFlow (en lugar de Trunk-Based Development) porque el tamaño del equipo es pequeño y la dedicación es parcial (estudiantes). El repositorio ya cuenta con CI/CD en `.github/workflows/`; el usuario confirma que la protección de `main` está activa. Su evidencia documental se registra en [Scrumban y protección de ramas](docs/scrumban-y-branch-protection.md). Aislar cada Historia de Usuario en una rama `feature/*` evita integrar cambios incompletos, y usar `develop` como rama de integración antes de `main` permite trabajar en paralelo. Las ramas `feature/*` se mantienen deliberadamente cortas (una historia = una rama) para minimizar el riesgo de conflictos propios de ramas de larga duración.

```mermaid
gitGraph
    commit id: "Inicializacion del proyecto"
    branch develop
    checkout develop
    commit id: "Configuracion base"
    branch feature/HU-01
    checkout feature/HU-01
    commit id: "feat: implementar HU-01"
    checkout develop
    merge feature/HU-01
    checkout main
    merge develop tag: "v1.0.0"
```

## Estructura del proyecto

```text
src/main/java/.../modelo        Entidades JPA (Productor, Producto, Pedido, ...)
src/main/java/.../repositorio   Repositorios Spring Data JPA
src/main/java/.../controlador   Controladores REST
src/main/java/.../dto           Objetos de transferencia (DTO)
src/main/java/.../servicio      Logica de negocio (Strategy de checkout, listener Observer)
src/main/resources/db/migration Migraciones Flyway
.github/workflows               ci.yml y cd.yml
src/test/java                   Pruebas automatizadas
docs/                            Documentación y Definition of Done
BACKLOG.md                       Historias de usuario y prioridades
checkstyle.xml                   Reglas de calidad de código (Google Java Style)
.husky/pre-commit                Validaciones antes de crear commits (tests + Checkstyle)
```

## Documentacion

Índice completo en [`docs/README.md`](docs/README.md).

- [Artefactos de diseño](docs/diseno/README.md) · [Arquitectura MVC y GoF](docs/diseno/arquitectura-mvc-gof.md) · [Diagramas UML](docs/diseno/diagramas-uml.md)
- [Requisitos: backlog BDD y especificación IEEE 29148](docs/requirements/)
- [Decisiones de arquitectura (ADR)](docs/architecture-decisions/)
- [Métricas ágiles del tercer corte](docs/metrics/sprint-metrics-corte3.md)
- [Sprints 0 a 4](docs/sprints/)
- [Configuración de GitHub Projects y branch protection](docs/scrumban-y-branch-protection.md)
- [Guia de ejecucion manual](docs/guia-ejecucion.md)
- [Product Backlog](BACKLOG.md)
- [Definition of Done](docs/dod.md)
- [Checklist y brechas de la entrega final](docs/entregas/checklist-entrega-final.md)
- [Repositorio público en GitHub](https://github.com/el-Andres-F/agrovalle-connect)

## Entrega final (Tercer Corte)

- Repositorio: <https://github.com/el-Andres-F/agrovalle-connect>
- Tablero Scrumban: <https://github.com/users/el-Andres-F/projects/2>
- Servicio desplegado: <https://agrovalle-connect-9xky.onrender.com> (estado: [`/api/v1/estado`](https://agrovalle-connect-9xky.onrender.com/api/v1/estado))
- Filtros del catálogo: `GET /api/v1/productos?categoria=FRUTAS&municipio=Tuluá`
- Etiqueta de entrega: `v3.0.0-final`
