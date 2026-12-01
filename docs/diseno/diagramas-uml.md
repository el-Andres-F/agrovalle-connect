# Diagramas UML (Mermaid.js) — AgroValle Connect

Siete diagramas exigidos en la Sesión 13: **3 de secuencia, 2 de colaboración, 1 de componentes y 1 de despliegue físico**. Todos describen el comportamiento **implementado en el código** (paquetes `controlador`, `servicio`, `repositorio`, `modelo`, `evento`). Cuando algo es diseño aún no conectado, se indica con la etiqueta **[PENDIENTE]**.

> Mermaid no tiene un tipo nativo de *diagrama de colaboración*; se representa con `flowchart` donde cada flecha lleva el **número de orden del mensaje**, que es la notación característica de UML para colaboración/comunicación.

---

## 1. Diagrama de secuencia — Registro e inicio de sesión (HU-06, autenticación por sesión HTTP)

El ejemplo muestra el registro de un comprador; `RegistroService` resuelve PRODUCTOR, COMPRADOR o VENDEDOR con un `switch` sobre `tipo`.

```mermaid
sequenceDiagram
    autonumber
    actor C as Comprador
    participant UI as Navegador (static/acceso)
    participant AC as AuthController
    participant RS as RegistroService
    participant AS as AutenticacionService
    participant CR as CompradorRepository
    participant DB as PostgreSQL

    C->>UI: Completa formulario de registro
    UI->>AC: POST /api/v1/auth/register (RegistroRequest JSON)
    AC->>RS: registrar(datos)
    RS->>RS: switch(tipo): PRODUCTOR / COMPRADOR / VENDEDOR
    RS->>CR: existsByCorreo(correo)
    CR->>DB: SELECT
    DB-->>CR: resultado
    alt Correo ya registrado
        RS-->>AC: RegistroDuplicadoException
        AC-->>UI: 409 Conflict
    else Datos válidos
        RS->>RS: valida campos y cifra contraseña (BCrypt)
        RS->>CR: save(comprador)
        CR->>DB: INSERT compradores
        RS-->>AC: RegistroResponse
        AC-->>UI: 201 Created
    end

    C->>UI: Ingresa correo y contraseña
    UI->>AC: POST /api/v1/auth/login (LoginRequest)
    AC->>AS: autenticar(solicitud)
    AS->>DB: busca administrador, luego vendedor activo, luego comprador y compara BCrypt
    alt Credenciales válidas
        AS-->>AC: UsuarioAutenticado(tipo, id, nombre)
        AC->>AC: session.setAttribute(usuarioId, tipoUsuario, nombreUsuario)
        AC-->>UI: 200 OK (SesionResponse) + cookie JSESSIONID
    else Credenciales inválidas
        AS-->>AC: ResponseStatusException
        AC-->>UI: 401 Unauthorized
    end
```

> Nota de coherencia: la rúbrica menciona *Login JWT*. El código usa `HttpSession`; la decisión está registrada en [ADR-002](../architecture-decisions/ADR-002-autenticacion-sesion-http.md).

---

## 2. Diagrama de secuencia — Checkout PSE (HU-09)

```mermaid
sequenceDiagram
    autonumber
    actor C as Comprador
    participant UI as Navegador (carrito)
    participant PC as PagoPseController
    participant PS as PagoPseService
    participant PR as ProductoRepository
    participant CS as CheckoutStrategy
    participant WS as WompiPseCheckoutStrategy
    participant PD as PedidoRepository
    participant DB as PostgreSQL

    C->>UI: Pulsa "Pagar con PSE"
    UI->>PC: POST /api/v1/pagos/pse (SolicitudPagoPse + cookie de sesión)
    PC->>PC: valida sesión (tipoUsuario COMPRADOR o VENDEDOR)
    PC->>PS: iniciar(solicitud, compradorId)
    loop por cada item del carrito
        PS->>PR: findById(productoId)
        PR->>DB: SELECT productos
        PS->>PS: valida existencias y precio, acumula total (BigDecimal)
    end
    PS->>CS: disponible()
    CS-->>PS: true / false
    PS->>PD: save(Pedido + PedidoDetalle, estado PAGO_INICIADO o PAGO_PENDIENTE)
    PD->>DB: INSERT pedidos, pedido_detalles
    alt Wompi configurado
        PS->>CS: crearUrl(referencia, totalCentavos, comprador)
        CS->>WS: firma de integridad + URL de checkout hospedado
        WS-->>PS: URL
        PS-->>PC: PagoPseResponse(urlPago, disponible=true)
        PC-->>UI: 200 OK
        UI->>UI: redirige al checkout de Wompi
    else Wompi no configurado
        PS-->>PC: PagoPseResponse(disponible=false, mensaje)
        PC-->>UI: 200 OK (pedido guardado, sin cobro)
    end
```

---

## 3. Diagrama de secuencia — Confirmación de pago y descuento de inventario (HU-10)

```mermaid
sequenceDiagram
    autonumber
    actor C as Comprador
    participant UI as Navegador (retorno de Wompi)
    participant PC as PagoPseController
    participant GW as WompiTransactionGateway
    participant PI as PagoInventarioService
    participant PD as PedidoRepository
    participant PR as ProductoRepository
    participant DB as PostgreSQL

    C->>UI: Regresa de Wompi con transaccionId
    UI->>PC: POST /api/v1/pagos/pse/confirmacion (ConfirmarPagoRequest)
    PC->>GW: consultar(transaccionId)
    GW-->>PC: TransaccionWompi(reference, status, amountInCents, currency)
    PC->>PI: aplicarConfirmacion(transaccion, compradorId)
    PI->>PD: findByReferenciaForUpdate(reference) (bloqueo pesimista)
    PD->>DB: SELECT ... FOR UPDATE
    PI->>PI: verifica dueño del pedido, moneda COP y monto
    alt status APPROVED y pedido en PAGO_INICIADO
        loop por producto
            PI->>PR: findByIdForUpdate(productoId)
            PI->>PI: descuenta cantidad (valida existencias)
            PI->>PR: save(producto)
        end
        PI->>PD: save(pedido estado PAGADO)
        PI-->>PC: ConfirmacionPagoResponse "Pago confirmado y existencias actualizadas"
    else DECLINED / VOIDED / ERROR
        PI->>PD: save(pedido estado PAGO_RECHAZADO)
        PI-->>PC: ConfirmacionPagoResponse "El pago no fue aprobado"
    end
    PC-->>UI: 200 OK
```

---

## 4. Diagrama de colaboración — Checkout (objetos y mensajes numerados)

```mermaid
flowchart LR
    nav([":Navegador"])
    pc[":PagoPseController"]
    ps[":PagoPseService"]
    pr[":ProductoRepository"]
    cs[":WompiPseCheckoutStrategy"]
    pd[":PedidoRepository"]

    nav -- "1: POST /api/v1/pagos/pse" --> pc
    pc -- "2: iniciar(solicitud, compradorId)" --> ps
    ps -- "3: findById(productoId)" --> pr
    pr -- "4: Producto" --> ps
    ps -- "5: disponible()" --> cs
    ps -- "6: save(pedido)" --> pd
    ps -- "7: crearUrl(ref, centavos, comprador)" --> cs
    cs -- "8: urlPago" --> ps
    ps -- "9: PagoPseResponse" --> pc
    pc -- "10: 200 OK + JSON" --> nav
```

---

## 5. Diagrama de colaboración — Notificación de pedido con Observer (HU-14, ADR-003)

```mermaid
flowchart LR
    actorV([Vendedor / Admin])
    api[":Controlador de pedidos<br/>[PENDIENTE: endpoint de cambio de estado]"]
    ps[":PedidoService<br/>(Publicador)"]
    pub[":ApplicationEventPublisher"]
    ev{{"EstadoPedidoCambiadoEvent"}}
    lis[":NotificacionPedidoListener<br/>(Observador)"]
    nr[":NotificacionRepository"]

    actorV -- "1: cambia estado del pedido" --> api
    api -- "2: cambiarEstado(ref, nuevoEstado)" --> ps
    ps -- "3: publishEvent(evento)" --> pub
    pub -- "4: entrega evento" --> ev
    ev -- "5: @EventListener alCambiarEstado" --> lis
    lis -- "6: save(Notificacion)" --> nr
```

> **Estado real:** `EstadoPedidoCambiadoEvent`, `NotificacionPedidoListener`, `NotificacionRepository` y su prueba unitaria existen. Los mensajes 1–3 (endpoint de cambio de estado y la llamada `publishEvent` en `PedidoService`) **no están implementados todavía**; ver `docs/metrics/` y el informe de brechas.

---

## 6. Diagrama de componentes

```mermaid
flowchart TB
    subgraph Cliente["Cliente (navegador)"]
        web["Frontend estático<br/>HTML5 / JS / CSS<br/>(static/: clientes, acceso, carrito,<br/>pedidos, vendedor, admin.html)"]
    end

    subgraph App["AgroValle Connect — Spring Boot 4 / Java 17"]
        subgraph Pres["Capa 1 · Presentación (paquete controlador + dto)"]
            auth[AuthController]
            prod[ProductoController]
            prec[PrecioController]
            ped[PedidoController]
            pago[PagoPseController]
            vend[VendedorController]
            admin[AdminVendedorController<br/>AdminResumenController]
            est[EstadoController]
            err[ManejadorErrores]
        end
        subgraph Serv["Capa 2 · Lógica de negocio (paquete servicio)"]
            sAuth[AutenticacionService<br/>RegistroService<br/>AutorizacionService]
            sProd[ProductoService<br/>ProductorService<br/>PrecioService]
            sPed[PedidoService<br/>PagoPseService<br/>PagoInventarioService]
            sVend[VendedorService<br/>AdminVendedorService<br/>AdminResumenService]
            strat{{CheckoutStrategy}}
            lis[NotificacionPedidoListener]
        end
        subgraph Datos["Capa 3 · Acceso a datos (paquete repositorio)"]
            repos[Spring Data JPA Repositories<br/>Producto, Productor, Comprador,<br/>Vendedor, Pedido, Notificacion, Administrador]
        end
        model[(modelo: entidades JPA)]
        evt[evento: EstadoPedidoCambiadoEvent]
    end

    subgraph Ext["Sistemas externos"]
        wompi[Wompi API / Checkout PSE]
    end

    pg[("Capa 4 · PostgreSQL 3FN")]

    web -- "HTTP / JSON" --> Pres
    Pres --> Serv
    Serv --> Datos
    Datos --> model
    Datos -- "JDBC" --> pg
    sPed --> strat
    strat -- "WompiPseCheckoutStrategy" --> wompi
    sPed -. "publica (pendiente)" .-> evt
    evt -.-> lis
    lis --> Datos
```

---

## 7. Diagrama de despliegue físico

```mermaid
flowchart LR
    subgraph Dev["Equipo de desarrollo (GitHub)"]
        repo[("Repositorio<br/>agrovalle-connect<br/>rama main")]
        ci["GitHub Actions<br/>ci.yml: Checkstyle, tests, JaCoCo ≥ 60%"]
        cd["GitHub Actions<br/>cd.yml: gates + webhook de despliegue<br/>(GitHub Secrets)"]
    end

    subgraph PaaS["PaaS en la nube (Render, ver ADR-001)"]
        subgraph Cont["Contenedor Docker<br/>eclipse-temurin JRE"]
            jar["app.jar<br/>Spring Boot + Tomcat :8080<br/>perfil de producción"]
        end
        pgdb[("PostgreSQL gestionado<br/>:5432<br/>base agrovalle")]
    end

    user(["Navegador / Postman"])
    wompi["Wompi<br/>Checkout PSE"]

    repo -- "push / PR" --> ci
    repo -- "merge en main" --> cd
    cd -- "POST webhook DEPLOY_HOOK_URL" --> PaaS
    user -- "HTTPS /api/v1/estado → 200 OK" --> jar
    jar -- "JDBC" --> pgdb
    jar -- "HTTPS API REST" --> wompi
    user -- "redirección de pago" --> wompi
```
