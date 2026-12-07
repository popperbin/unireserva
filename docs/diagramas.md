# Diagramas de UniReserva

Referencia de implementación: [Código funcional · `40181eb`](https://github.com/popperbin/unireserva/commit/40181eb8efb8f91acbe5555cd20f21c6c408bcb5). El [informe](https://docs.google.com/document/d/1v1jjAtZVMeFgL8J0I3Xqz27Gxh6wwQcu5zQDGrinKbE/edit) explica las decisiones. El [guion](demo/guion.md) reproduce el escenario de aprobación.

## 1. C4 · Contexto

```mermaid
flowchart LR
    A["Administrador"] -->|"Gestiona usuarios, roles y recursos"| U["UniReserva<br/>Gestiona solicitudes y decisiones sobre recursos"]
    S["Solicitante"] -->|"Solicita, consulta y cancela sus reservas"| U
    R["Responsable"] -->|"Evalúa, aprueba, rechaza y finaliza"| U
    U -->|"Muestra avisos e historial según permisos"| S
```

Los tres roles interactúan en la consola. El prototipo guarda los avisos para consulta y administra su propio almacenamiento.

## 2. C4 · Contenedores

```mermaid
flowchart LR
    A["Administrador"]
    S["Solicitante"]
    R["Responsable"]
    subgraph U["UniReserva"]
        C["Aplicación de consola<br/>JAR · Java 21"]
        P[("PostgreSQL<br/>Cinco tablas, historial y avisos")]
        C -->|"JDBC · SQL en TCP"| P
    end
    A --> C
    S --> C
    R --> C
```

La consola y sus servicios se ejecutan dentro del mismo JAR. PostgreSQL ejecuta su propio proceso y conserva el estado entre sesiones.

## 3. C4 y UML · Componentes del JAR

```mermaid
flowchart TB
    M["Main<br/>Raíz de composición"]
    subgraph I["Adaptador de entrada"]
        C["MenuConsola<br/>MenuAdministracion · MenuReservas"]
    end
    subgraph N["Núcleo"]
        A["Comandos, consultas y ReservaFacade"]
        O["PublicadorReserva<br/>RegistroHistorial · NotificadorReserva"]
        P["Puertos Repository y Transaccion"]
        D["Dominio<br/>Entidades y transiciones"]
        A --> O
        A --> P
        A --> D
        O --> P
    end
    subgraph S["Adaptadores de salida"]
        J["Repositorios PostgreSQL<br/>TransaccionPostgres · ConexionPostgres"]
        DB[("PostgreSQL")]
        J -->|"JDBC"| DB
    end
    M -->|"Ensamblaje"| C
    M -->|"Ensamblaje"| A
    M -->|"Configuración e inicialización"| J
    C -->|"Invoca casos de uso"| A
    J -->|"Implementa"| P
    J -->|"Mapea"| D
```

Las flechas hacia los puertos y el dominio indican dependencias de código. Las pruebas unitarias pueden ensamblar adaptadores en memoria mediante los mismos puertos.

## 4. UML · Casos de uso

```mermaid
flowchart LR
    A["Administrador"]
    S["Solicitante"]
    R["Responsable"]
    subgraph U["UniReserva"]
        CU(["Administrar usuarios, roles y recursos"])
        CR(["Crear, consultar o cancelar reservas propias"])
        CA(["Consultar recursos disponibles y avisos propios"])
        CD(["Aprobar, rechazar o finalizar"])
        CI(["Consultar historial según permisos"])
        CO(["Consultar reservas y cuatro reportes"])
    end
    A --- CU
    A --- CO
    S --- CR
    S --- CA
    S --- CI
    R --- CD
    R --- CI
    R --- CO
```

Los servicios verifican los permisos después de seleccionar un actor por ID. El historial del solicitante se limita a sus reservas.

## 5. C4 nivel 4 y UML · Código de la aprobación

Ampliación del componente de aplicación del JAR. ReservaFacade coordina el cambio de estado y depende de los contratos de repositorio y transacción. MenuReservas representa al cliente externo al componente.

```mermaid
classDiagram
    direction LR
    class MenuReservas
    class ReservaFacade {
        +crearReserva()
        +aprobarReserva()
    }
    class RecursoRepository {
        <<interface>>
        +buscarPorId()
    }
    class ControlAcceso
    class ValidadorDisponibilidad
    class Reserva {
        +cambiarA()
        +seSolapaCon()
    }
    class ReservaRepository {
        <<interface>>
        +guardar()
        +agregarHistorial()
    }
    class ReservaRepositoryPostgres
    class Transaccion {
        <<interface>>
        +ejecutar()
    }
    class TransaccionPostgres
    class PublicadorReserva
    class ObservadorReserva {
        <<interface>>
        +alCambiar(CambioEstado)
    }
    class RegistroHistorial
    class NotificadorReserva
    MenuReservas --> ReservaFacade
    ReservaFacade --> RecursoRepository
    PublicadorReserva --> RegistroHistorial : obligatorio
    ReservaFacade --> ControlAcceso
    ReservaFacade --> ValidadorDisponibilidad
    ReservaFacade --> Reserva
    ReservaFacade --> ReservaRepository
    ReservaFacade --> Transaccion
    ReservaFacade --> PublicadorReserva
    PublicadorReserva --> ObservadorReserva
    RegistroHistorial ..|> ObservadorReserva
    NotificadorReserva ..|> ObservadorReserva
    ReservaRepositoryPostgres ..|> ReservaRepository
    TransaccionPostgres ..|> Transaccion
```

Vista parcial de las clases involucradas en el escenario de aprobación. `RegistroHistorial` se construye como el observador obligatorio del publicador.

## 6. UML · Secuencia de creación de reserva

```mermaid
sequenceDiagram
    actor S as Solicitante
    participant M as MenuReservas
    participant F as ReservaFacade
    participant T as TransaccionPostgres
    participant R as Repositorios JDBC
    participant P as PostgreSQL
    S->>M: Recurso, intervalo y motivo
    M->>F: crearReserva
    F->>T: Ejecutar unidad de trabajo
    T->>P: Abrir conexión y desactivar autocommit
    Note over F,R: ControlAcceso y ValidadorDisponibilidad usan los puertos.
    F->>R: Consultar actor y recurso
    R->>P: SELECT
    F->>F: Construir Reserva PENDIENTE y validar intervalo
    F->>R: Guardar reserva
    R->>P: INSERT RETURNING id
    T->>P: COMMIT
    F-->>M: ID de reserva
    M-->>S: Reserva PENDIENTE
```

Flujo exitoso. La creación no publica una transición de estado. El error en la unidad de trabajo provoca rollback.

## 7. UML · Secuencia de aprobación de reserva

```mermaid
sequenceDiagram
    actor A as Responsable
    participant M as MenuReservas
    participant F as ReservaFacade
    participant T as TransaccionPostgres
    participant P as PostgreSQL
    participant E as PublicadorReserva
    participant H as RegistroHistorial
    participant N as NotificadorReserva
    A->>M: Aprobar reserva por ID
    M->>F: aprobarReserva
    F->>T: Ejecutar unidad de trabajo
    T->>P: Abrir conexión y desactivar autocommit
    F->>F: Validar rol, recurso, solapamiento y transición
    Note over F,P: Lecturas y escrituras se delegan por los puertos a los adaptadores JDBC.
    alt Aprobación y observadores completan
        F->>P: Guardar APROBADA (restricción GiST)
        F->>E: Publicar CambioEstado
        E->>H: Registrar transición
        H->>P: Insertar historial
        E->>N: Generar aviso
        N->>P: Insertar notificación
        T->>P: COMMIT
        F-->>M: Reserva aprobada
    else Validación, escritura u observador falla
        T->>P: ROLLBACK
        F-->>M: Error de la operación
    end
```

La transacción abarca las tres escrituras. GiST impide dos aprobaciones solapadas del mismo recurso. Cuando se bloquea una aprobación por conflicto, la solicitud permanece pendiente. Solo una decisión posterior de rechazo cambia su estado a RECHAZADA.

## 8. Modelo entidad–relación

```mermaid
erDiagram
    USUARIO ||--o{ RESERVA : solicita
    RECURSO ||--o{ RESERVA : ocupa
    RESERVA ||--o{ HISTORIAL_RESERVA : registra
    USUARIO ||--o{ HISTORIAL_RESERVA : actua
    RESERVA ||--o{ NOTIFICACION : origina
    USUARIO ||--o{ NOTIFICACION : recibe
    USUARIO {
        bigint id PK
        varchar nombre
        varchar correo UK
        varchar rol
        boolean activo
    }
    RECURSO {
        bigint id PK
        varchar nombre
        varchar tipo
        varchar descripcion
        varchar ubicacion
        varchar estado
    }
    RESERVA {
        bigint id PK
        bigint usuario_id FK
        bigint recurso_id FK
        timestamp fecha_inicio
        timestamp fecha_fin
        varchar motivo
        varchar estado
        timestamp fecha_creacion
    }
    HISTORIAL_RESERVA {
        bigint id PK
        bigint reserva_id FK
        bigint usuario_responsable_id FK
        varchar estado_anterior
        varchar estado_nuevo
        timestamp fecha_cambio
    }
    NOTIFICACION {
        bigint id PK
        bigint usuario_id FK
        bigint reserva_id FK
        varchar mensaje
        timestamp fecha
        varchar estado_reserva
    }
```

Las claves foráneas usan `ON DELETE RESTRICT`. `usuario_responsable_id` identifica al actor de la transición, incluido el solicitante que cancela. El [DDL](../src/main/resources/sql/schema.sql) define los límites de columnas, índices, restricciones y `btree_gist`.

## 9. UML · Despliegue

```mermaid
flowchart LR
    A["Integrante · terminal"]
    subgraph H["Máquina de demostración"]
        subgraph JVM["Entorno de ejecución Java 21"]
            J["unireserva-0.1.0-SNAPSHOT.jar"]
        end
        subgraph PG["Servicio PostgreSQL"]
            DB[("Base operativa de demostración")]
        end
        F[".env en el directorio de trabajo"]
        F -->|"Parámetros JDBC"| J
        J -->|"JDBC por TCP local"| DB
    end
    A -->|"Entrada y salida de consola"| J
```

Las pruebas de integración apuntan a una base de pruebas separada. El esquema se inicializa al arrancar la aplicación. Los datos de demostración iniciales se cargan cuando los repositorios correspondientes están vacíos.

## Clases del dominio y contratos de aplicación

La figura 5 del informe expresa las asociaciones mediante identificadores. La clase Reserva guarda los identificadores del solicitante y del recurso. Cada notificación identifica a su destinatario y a la reserva que originó el aviso.

```mermaid
classDiagram
    Usuario "1" <-- "0..*" Reserva : usuarioId
    Recurso "1" <-- "0..*" Reserva : recursoId
    Reserva "1" <-- "0..*" HistorialReserva : reservaId
    Reserva "1" <-- "0..*" Notificacion : reservaId
    Usuario "1" <-- "0..*" HistorialReserva : usuarioResponsableId
    Usuario "1" <-- "0..*" Notificacion : usuarioId
```

La figura 6 amplía la coordinación de una transición. El historial se entrega al construir el publicador y se ejecuta antes de los suscriptores. El notificador guarda un aviso solamente para aprobación, rechazo y cancelación.

```mermaid
classDiagram
    MenuReservas --> ReservaFacade
    ReservaFacade --> ControlAcceso
    ReservaFacade --> ReservaRepository
    ReservaFacade --> Transaccion
    ReservaFacade --> PublicadorReserva
    ReservaRepositoryPostgres ..|> ReservaRepository
    TransaccionPostgres ..|> Transaccion
    PublicadorReserva --> RegistroHistorial : obligatorio
    PublicadorReserva --> ObservadorReserva : suscriptores
    RegistroHistorial ..|> ObservadorReserva
    NotificadorReserva ..|> ObservadorReserva
```

## Ciclo de vida de una reserva (figura RN1)

```mermaid
stateDiagram-v2
    [*] --> PENDIENTE : Crear solicitud
    PENDIENTE --> APROBADA : Aprobar
    PENDIENTE --> RECHAZADA : Rechazar
    PENDIENTE --> CANCELADA : Cancelar
    APROBADA --> CANCELADA : Cancelar
    APROBADA --> FINALIZADA : Finalizar
```

Un intento bloqueado por solapamiento conserva la solicitud pendiente. El responsable decide si la rechaza posteriormente. El solicitante propietario puede cancelar su reserva mientras esté pendiente o aprobada.

## Horarios solicitados de Sala Taller (figura 3B)

```mermaid
gantt
    title Solicitudes del 7 de diciembre de 2026
    dateFormat YYYY-MM-DD HH:mm
    axisFormat %H:%M
    Taller A (aprobada) :a, 2026-12-07 08:00, 2h
    Taller B (aprobación bloqueada) :b, 2026-12-07 09:00, 2h
    Taller C (aprobada) :c, 2026-12-07 10:00, 2h
```

Las barras representan los intervalos solicitados. Posteriormente el responsable rechazó B y finalizó A.
