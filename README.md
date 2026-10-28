# CCTV API

> **From events to actions.** Backend de cámaras, vuelos y presencia con notificaciones basadas en eventos, construido con Java 17, Spring Boot y arquitectura hexagonal.

### Tecnologías utilizadas

**Core y arquitectura**

![Java 17](https://img.shields.io/badge/Java-17-007396?logo=openjdk&logoColor=white)
![Spring Boot 4.1.0](https://img.shields.io/badge/Spring_Boot-4.1.0-6DB33F?logo=springboot&logoColor=white)
![Spring Web MVC](https://img.shields.io/badge/Spring-Web_MVC-6DB33F?logo=spring&logoColor=white)
![Hexagonal Architecture](https://img.shields.io/badge/Architecture-Ports_%26_Adapters-2F6FEB)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)

**Datos, integraciones y comunicación**

![MongoDB](https://img.shields.io/badge/MongoDB-Persistence-47A248?logo=mongodb&logoColor=white)
![Spring Data MongoDB](https://img.shields.io/badge/Spring_Data-MongoDB-6DB33F?logo=spring&logoColor=white)
![REST](https://img.shields.io/badge/API-REST-2563EB)
![Spring WebSocket](https://img.shields.io/badge/Spring-WebSocket-6DB33F?logo=spring&logoColor=white)
![STOMP](https://img.shields.io/badge/Messaging-STOMP-5B21B6)
![SockJS](https://img.shields.io/badge/Transport-SockJS-5B21B6)
![RestClient](https://img.shields.io/badge/HTTP_Client-RestClient-2563EB)

**Notificaciones y procesamiento**

![Spring AOP](https://img.shields.io/badge/Spring-AOP-6DB33F?logo=spring&logoColor=white)
![AspectJ](https://img.shields.io/badge/AOP-AspectJ-6D28D9)
![SpEL](https://img.shields.io/badge/Expressions-SpEL-7C3AED)
![Async](https://img.shields.io/badge/Execution-ThreadPoolTaskExecutor-D97706)
![Spring Scheduling](https://img.shields.io/badge/Spring-Scheduling-6DB33F?logo=spring&logoColor=white)
![Jakarta Validation](https://img.shields.io/badge/Validation-Jakarta-ED8B00)
![Lombok](https://img.shields.io/badge/Boilerplate-Lombok-EA2845)
![Instancio](https://img.shields.io/badge/Test_Data-Instancio-0F766E)

## ¿Qué es esto y por qué terminé construyéndolo?

Todo empezó con algo bastante razonable: **guardar las imágenes que generaban mis cámaras**. Pero, como aparentemente un endpoint y una colección de MongoDB eran demasiado sencillos para mi tranquilidad, terminé construyendo una API que también registra vuelos, detecta eventos de presencia y convierte lo que sucede en mi homelab en notificaciones. Lo normal cuando uno dice: *«voy a hacer algo rápido»*.

**CCTV API** es mi backend de eventos domésticos, desarrollado con **Java 17 y Spring Boot 4.1.0**. Recibe información por **REST**, ejecuta casos de uso, persiste metadatos en **MongoDB** y publica eventos de aplicación. Las imágenes siguen viviendo en el **filesystem**; sus referencias y metadatos se administran por separado. En el módulo de vuelos también integro información de aeronaves y fotografías mediante **Planespotters**. Y sí, todo esto corre en mi homelab, porque al parecer tener servidores en casa también implica darles trabajo.

Este motor tampoco salió de la nada. **Aproveché la experiencia que he ganado administrando un sistema de notificaciones en mi trabajo**: conocer de cerca cómo se configuran, se enrutan y se entregan mensajes me ayudó a trasladar esas ideas a un proyecto propio, con mis propias decisiones de arquitectura. No es una copia del sistema del trabajo, sino una aplicación práctica de lo aprendido. Porque una cosa es mantener funcionando las notificaciones de un sistema y otra es llegar a casa y pensar: *«¿y si construyo el mío para enterarme de que pasó un avión?»*. Claramente, una manera perfectamente normal de desconectarse del trabajo.

La parte que más me interesa no es recibir un `POST`, sino **qué ocurre después**. Diseñé el proyecto con **arquitectura hexagonal (Ports & Adapters)** para separar dominio, casos de uso e infraestructura; uso **inyección de dependencias, contratos e implementaciones intercambiables**, no una colección de controllers que conocen hasta la contraseña del servidor. Las notificaciones se modelan con dos conceptos independientes: un **`Notifier`** decide *qué evento atender, cuándo y con qué plantilla*; una **`Integration`** define *por qué canal y con qué configuración* se entrega.

Ahí entran las piezas con las que más disfruto trabajar: **Spring AOP / AspectJ** aplica políticas de habilitación y horarios antes de despachar; **Spring Expression Language (SpEL)** evalúa expresiones sobre el evento para construir payloads y configuraciones dinámicas; **Spring Data MongoDB** persiste notifiers e integraciones; y un **`ThreadPoolTaskExecutor`** despacha las entregas hacia adaptadores **HTTP (`RestClient`), log o WebSocket (STOMP/SockJS)**. Todo siguiendo contratos, sin meter un `switch` de veinte canales en la lógica de negocio. Una pequeña muestra de mi afición por **Java, Spring, diseño orientado a objetos, AOP y sistemas desacoplados**… aplicada, por supuesto, al importantísimo problema de saber qué avión pasó cerca de mi casa.

**En una frase:** de una API para cámaras salió una plataforma personal de eventos y automatización donde **la lógica de negocio no necesita saber quién recibió la notificación**. Y eso es precisamente lo divertido.

## Contenido

- [¿Qué es esto y por qué terminé construyéndolo?](#qué-es-esto-y-por-qué-terminé-construyéndolo)
- [Qué hace](#qué-hace)
- [Stack y organización](#stack-y-organización)
- [API REST](#api-rest)
- [Eventos publicados](#eventos-publicados)
- [Motor de notificaciones](#motor-de-notificaciones)
- [Modelo de clases: Notifier, Integration y ChannelAdapter](#modelo-de-clases-notifier-integration-y-channeladapter)
- [Políticas de notificación](#políticas-de-notificación)
- [Motor SpEL](#motor-spel)
- [Canales de entrega](#canales-de-entrega)
- [Configuración en MongoDB](#configuración-en-mongodb)
- [Persistencia y almacenamiento](#persistencia-y-almacenamiento)
- [Ejecución](#ejecución)

## Qué hace

CCTV API recibe eventos del entorno doméstico, conserva sus datos y publica notificaciones mediante integraciones configurables. Implementa cuatro áreas funcionales:

| Área | Comportamiento implementado |
| --- | --- |
| **Cámaras** | Alta de cámaras, consulta paginada de capturas y acceso a la última imagen. |
| **Imágenes** | Registro de metadatos en MongoDB, referencia a archivos existentes en el sistema de archivos y recuperación de JPEG. |
| **Vuelos** | Registro individual y por lote, consultas paginadas, último vuelo, enriquecimiento de información de aeronaves y metadatos. |
| **Presencia** | Registro de entrada/salida por radar y conexión/desconexión Wi-Fi, con cálculo de duración respecto al evento opuesto anterior. |

Los casos de uso emiten eventos de aplicación. Un subsistema independiente encuentra los notifiers asociados al tipo de evento, evalúa sus políticas, compone una entrega y la envía mediante un adaptador de canal.

![Captura de la API](docs/images/api-capture.png)

## Stack y organización

| Componente | Implementación |
| --- | --- |
| Lenguaje | Java 17 |
| Framework | Spring Boot 4.1.0 |
| API | Spring Web MVC + Jakarta Validation |
| Persistencia | Spring Data MongoDB |
| Mensajería WebSocket | Spring WebSocket, STOMP y SockJS |
| Motor de expresiones | Spring Expression Language (SpEL) |
| Políticas | Spring AOP / AspectJ |
| HTTP saliente | `RestClient` |
| Ejecución de entregas | `ThreadPoolTaskExecutor` |
| Generación de eventos para validación | Instancio |
| Build | Maven Wrapper |

Las capas se distribuyen bajo `src/main/java/mx/london18/cctv/`:

```text
mx.london18.cctv
|
+-- domain/
|   +-- model/                    # Camera, Image, Flight, Presence
|   |   +-- configuration/        # Notifier, Integration, DeliveryTemplate
|   +-- exception/
|
+-- application/
|   +-- camera/                   # Casos de uso de cámaras
|   +-- image/                    # Casos de uso y eventos de imágenes
|   +-- flight/                   # Casos de uso y eventos de vuelos
|   +-- presence/                 # Casos de uso y eventos de presencia
|   +-- notification/             # Notification, Delivery, puertos y anotaciones
|   +-- properties/               # Servicios y registros de configuración
|   +-- shared/
|
+-- adapters/
|   +-- in/rest/                  # Controllers, requests, responses, mappers
|   +-- out/
|       +-- persistence/mongo/    # Documents, repositories, mappers, adapters
|       +-- storage/filesystem/   # Lectura de imágenes
|       +-- flight/planespotters/ # Consulta de fotografías de aeronaves
|       +-- notification/         # Dispatch, AOP, políticas, SpEL y canales
|
+-- config/                       # Propiedades y configuración HTTP/CORS
```

La lógica de casos de uso depende de puertos; los adaptadores proporcionan implementaciones para MongoDB, filesystem, consultas externas y notificaciones.

```mermaid
flowchart TD
    REST["REST Controllers"] --> UC["Application / Use Cases"]
    UC --> RP["RepositoryPort"]
    RP --> MONGO["Mongo Adapters"]
    UC --> NP["NotificationPublisher"]
    NP --> ND["NotificationDispatcher"]
    ND --> NTD["NotifierDispatcher"]
    NTD --> DS["DeliverySender"]
    DS --> DD["DeliveryDispatcher"]
    DD --> CA["ChannelAdapter(s)"]
```

## API REST

Las siguientes rutas están declaradas en los controllers del repositorio.

| Método | Ruta | Operación |
| --- | --- | --- |
| `POST` | `/api/cameras` | Crear cámara. |
| `GET` | `/api/cameras/{cameraCode}/events` | Consultar capturas (`date`, `page`, `size`). |
| `GET` | `/api/cameras/{cameraCode}/latest` | Obtener la última imagen JPEG. |
| `POST` | `/api/images` | Registrar imagen por cámara y ruta absoluta. |
| `GET` | `/api/images/{imageId}` | Obtener imagen JPEG por ID. |
| `POST` | `/api/flights/{provider}` | Registrar un vuelo. |
| `POST` | `/api/flights/{provider}/batch` | Registrar una lista de vuelos. |
| `POST` | `/api/flights/{provider}/debug` | Endpoint de depuración con cuerpo genérico (sin procesamiento en su implementación actual). |
| `GET` | `/api/flights` | Consultar vuelos (`date`, `page`, `size`). |
| `GET` | `/api/flights/latest` | Consultar el último vuelo. |
| `POST` | `/api/presence` | Registrar evento de presencia. |
| `GET` | `/api/notifiers` | Listar notifiers. |
| `GET` | `/api/notifiers/{id}` | Consultar un notifier. |
| `PUT` | `/api/notifiers/{id}` | Guardar un notifier y recargar el registro. |
| `PATCH` | `/api/notifiers/{id}/enabled` | Cambiar estado de un notifier y recargar el registro. |

Ejemplos de contratos de entrada:

**Crear cámara:**

```json
{
  "code": "saloncito",
  "name": "Saloncito"
}
```

**Registrar imagen:**

```json
{
  "cameraCode": "saloncito",
  "absolutePath": "/media/saloncito/2026-10-28/01-03-22.jpg"
}
```

**Registrar presencia:**

```json
{
  "person": "olda",
  "source": "MacroDroid",
  "type": "Radar Enter",
  "zone": "casa"
}
```

Los valores de `type` reconocidos por `PresenceType` son `Radar Enter`, `Radar Exit`, `WiFi Connected` y `WiFi Disconnected`. La respuesta incorpora `presence`, `duration` y el valor calculado `formattedDuration()` cuando se utiliza desde las plantillas SpEL.

Los vuelos utilizan `RegisterFlightRequest` con nombres JSON en `snake_case` (`aircraft_code`, `aircraft_registration`, `callsign`, `altitude`, `tracked_by_device`, `id`, entre otros). El valor de la ruta `{provider}` forma parte del comando de registro.

Las consultas paginadas devuelven un `PagedResponse` con `content`, `totalElements`, `totalPages`, `page`, `size`, `first`, `last`, `hasNext` y `hasPrevious`.

## Eventos publicados

Los eventos concretos implementan `NotificationEvent` y declaran su identificador mediante `@NotificationType`. Un `Notification` envuelve el evento con un UUID y un instante de creación.

```java
public record Notification(UUID id, NotificationEvent event, Instant createdAt) {
    public Notification(NotificationEvent event) {
        this(UUID.randomUUID(), event, Instant.now());
    }
}
```

| Tipo (`@NotificationType`) | Clase de evento | Origen |
| --- | --- | --- |
| `image-created` | `ImageCreatedEvent` | `SaveImageService` |
| `flight-detected` | `FlightRegisteredEvent` | `RegisterFlightService` |
| `presence-radar-enter` | `PresenceRadarEnterEvent` | `CreatePresenceService` |
| `presence-radar-exit` | `PresenceRadarExitEvent` | `CreatePresenceService` |
| `presence-wifi-connected` | `PresenceWifiConnectedEvent` | `CreatePresenceService` |
| `presence-wifi-disconnected` | `PresenceWifiDisconnectedEvent` | `CreatePresenceService` |

Para imágenes, el evento contiene `cameraCode`, `cameraName`, `imageId`, `imageUrl` y `createdAt`. Para vuelos, contiene `flightView`; para presencia, contiene `presence` (un `PresenceView` con el registro y su duración).

En vuelos, `RegisterFlightService` construye un ID a partir del dispositivo que realiza el seguimiento y el identificador externo; para vuelos registrados previamente, actualiza y publica un nuevo evento cuando se cumple la ventana de un minuto implementada en el servicio.

## Motor de notificaciones

El motor separa tres conceptos:

1. **Evento:** lo que ocurrió (`NotificationEvent` envuelto en `Notification`).
2. **Notifier:** cuándo reaccionar, a qué evento y con qué plantilla.
3. **Integration:** cómo entregar el resultado: canal y configuración base.

Una notificación puede corresponder a varios `Notifier`. Cada uno referencia una `Integration` mediante `integrationId`.

### Flujo de publicación

```mermaid
flowchart TD
    SOURCE["SaveImageService / RegisterFlightService / CreatePresenceService"]
    SOURCE -->|"publish(new Notification(event))"| ND["NotificationDispatcher"]
    ND -->|"@NotificationType"| NR["NotifierRegistry"]
    NR -->|"Notifiers por tipo"| NTD["NotifierDispatcher"]
    NTD -->|"@ApplyNotificationPolicies"| ASPECT["NotificationPolicyAspect"]
    ASPECT --> POL["EnabledNotificationPolicy + ScheduleNotificationPolicy"]
    POL --> ALLOWED{"¿Las políticas permiten el envío?"}
    ALLOWED -->|"No"| STOP["Finaliza el despacho del notifier"]
    ALLOWED -->|"Sí"| IR["IntegrationRegistry"]
    IR --> TEMPLATE["DeliveryTemplate + SpelNotificationTemplateEngine"]
    TEMPLATE --> DEL["Delivery"]
    DEL --> DISP["DeliveryDispatcher"]
    DISP --> EXEC["notificationExecutor"]
    EXEC --> TYPE{"ChannelAdapter.type()"}
    TYPE --> HTTP["HttpNotificationChannel"]
    TYPE --> LOG["LogNotificationChannel"]
    TYPE --> WS["WebSocketNotificationChannel"]
```

`NotificationDispatcher` obtiene el identificador de `@NotificationType` a partir de la clase concreta del evento y consulta `NotifierRegistry.findByNotificationType(...)`.

`NotifierDispatcher` aplica las políticas mediante AOP, obtiene la integración desde `IntegrationRegistry`, evalúa la plantilla sobre la notificación y crea un `Delivery`.

`DeliveryDispatcher` resuelve el canal registrado por `ChannelAdapter.type()` y ejecuta su método `send(...)` en el executor `notificationExecutor`. La ejecución del envío es asíncrona; el armado de la entrega y la evaluación SpEL ocurren antes de enviarla al executor.

## Modelo de clases: Notifier, Integration y ChannelAdapter

Este es el modelo real de las clases del subsistema; el nombre del contrato de canal en el código es **`ChannelAdapter`**.

```mermaid
classDiagram
    direction LR
    class Notifier {
        <<record>>
        +String id
        +String notificationType
        +boolean enabled
        +String schedule
        +String integrationId
        +DeliveryTemplate deliveryTemplate
    }
    class Integration {
        <<record>>
        +String id
        +String channel
        +Map configuration
    }
    class DeliveryTemplate {
        <<record>>
        +Map configuration
        +Map payload
    }
    class Notification {
        <<record>>
        +UUID id
        +NotificationEvent event
        +Instant createdAt
    }
    class NotificationEvent {
        <<interface>>
    }
    class Delivery {
        <<record>>
        +String integrationId
        +String channel
        +Map configuration
        +Object payload
    }
    class ChannelAdapter {
        <<interface>>
        +type() String
        +send(Delivery) void
    }
    class HttpNotificationChannel {
        +type() String
        +send(Delivery) void
    }
    class LogNotificationChannel {
        +type() String
        +send(Delivery) void
    }
    class WebSocketNotificationChannel {
        +type() String
        +send(Delivery) void
    }
    Notifier *-- DeliveryTemplate : deliveryTemplate
    Notifier ..> Integration : integrationId
    Notification --> NotificationEvent : event
    ChannelAdapter <|.. HttpNotificationChannel
    ChannelAdapter <|.. LogNotificationChannel
    ChannelAdapter <|.. WebSocketNotificationChannel
    HttpNotificationChannel ..> Delivery : send
    LogNotificationChannel ..> Delivery : send
    WebSocketNotificationChannel ..> Delivery : send
```

**Relaciones operativas de despacho:**

```mermaid
classDiagram
    direction LR
    class NotificationPublisher {
        <<interface>>
        +publish(Notification) void
    }
    class NotificationDispatcher {
        +publish(Notification) void
    }
    class NotifierDispatcher {
        +dispatch(Notifier, Notification) void
    }
    class DeliverySender {
        <<interface>>
        +send(Delivery) void
    }
    class DeliveryDispatcher {
        +send(Delivery) void
    }
    class NotifierRegistry
    class IntegrationRegistry
    class SpelNotificationTemplateEngine
    class ChannelAdapter {
        <<interface>>
        +type() String
        +send(Delivery) void
    }
    class Executor
    NotificationPublisher <|.. NotificationDispatcher
    NotificationDispatcher --> NotifierRegistry
    NotificationDispatcher --> NotifierDispatcher
    NotifierDispatcher --> IntegrationRegistry
    NotifierDispatcher --> SpelNotificationTemplateEngine
    NotifierDispatcher --> DeliverySender
    DeliverySender <|.. DeliveryDispatcher
    DeliveryDispatcher --> ChannelAdapter : availableChannels
    DeliveryDispatcher --> Executor : notificationExecutor
```

Las integraciones no contienen reglas de evento; los notifiers no implementan protocolos de transporte. El vínculo entre ambos es el `integrationId`.

## Políticas de notificación

Antes de construir el `Delivery`, el aspecto `NotificationPolicyAspect` intercepta el método `NotifierDispatcher.dispatch(...)`, anotado con `@ApplyNotificationPolicies`. Recorre los beans `NotificationPolicy`: cada política declara `supports(notifier)` y `allow(notification, notifier)`.

```mermaid
classDiagram
    direction TB
    class NotificationPolicy {
        <<interface>>
        +supports(Notifier) boolean
        +allow(Notification, Notifier) boolean
    }
    class EnabledNotificationPolicy {
        +supports(Notifier) boolean
        +allow(Notification, Notifier) boolean
    }
    class ScheduleNotificationPolicy {
        +supports(Notifier) boolean
        +allow(Notification, Notifier) boolean
    }
    class NotificationPolicyAspect {
        +applyPolicies(ProceedingJoinPoint, Notifier, Notification) Object
    }
    NotificationPolicy <|.. EnabledNotificationPolicy
    NotificationPolicy <|.. ScheduleNotificationPolicy
    NotificationPolicyAspect --> NotificationPolicy : evalúa políticas aplicables
```

**Habilitación:** `EnabledNotificationPolicy` permite el envío si `notifier.enabled()` es `true`.

**Horario:** `ScheduleNotificationPolicy` evalúa `schedule` respecto a la fecha/hora local del servidor (`LocalDateTime.now()`). Soporta `DAILY`, días abreviados (`MON` ... `SUN`), rangos de días, rangos horarios inclusivos y reglas alternativas separadas por `;`.

```text
DAILY 08:00-22:00
MON-FRI 09:00-18:00
SAT-SUN 10:00-16:00
DAILY 22:00-06:00
MON-FRI 08:00-12:00;SAT 10:00-14:00
```

Si un notifier no tiene `schedule`, la política de horario no se aplica. Si cualquiera de las políticas aplicables rechaza la notificación, el método de envío del notifier no continúa.

## Motor SpEL

### Clases y responsabilidades

```mermaid
classDiagram
    direction TB
    class NotificationTemplateEngine {
        <<interface>>
        +render(Notification, Object) Object
        +evaluate(Notification, Object, Class) T
        +interpolate(Notification, String) Object
    }
    class SpelNotificationTemplateEngine {
        -ExpressionParser parser
        -renderValue(Object, StandardEvaluationContext) Object
        +render(Notification, Object) Object
        +evaluate(Notification, Object, Class) T
        +interpolate(Notification, String) Object
    }
    class NotificationExpressionValidator {
        <<interface>>
        +validate(String, Map) void
    }
    class SpelNotificationExpressionValidator {
        +validate(String, Map) void
    }
    class NotificationEventTypeRegistry {
        -Map eventTypes
        +get(String) Class
    }
    NotificationTemplateEngine <|.. SpelNotificationTemplateEngine
    NotificationExpressionValidator <|.. SpelNotificationExpressionValidator
    SpelNotificationExpressionValidator --> NotificationTemplateEngine : valida payload
    SpelNotificationExpressionValidator --> NotificationEventTypeRegistry : resuelve clase anotada
```

El **objeto raíz** del contexto SpEL es `Notification`, no el evento por separado. Por eso las propiedades del evento se consultan con `event.*`:

| Expresión SpEL | Valor evaluado |
| --- | --- |
| `id.toString()` | UUID de la notificación. |
| `createdAt.toString()` | Momento de creación de la notificación. |
| `event.cameraCode` | Código de cámara (`image-created`). |
| `event.cameraName` | Nombre de cámara (`image-created`). |
| `event.imageId` | ID de imagen (`image-created`). |
| `event.imageUrl` | URL pública de imagen (`image-created`). |
| `event.flightView.aircraft.registration` | Matrícula (`flight-detected`). |
| `event.flightView.metadata.heavyAircraft` | Indicador de aeronave pesada (`flight-detected`). |
| `event.presence.presence.person` | Persona (`presence-*`). |
| `event.presence.presence.zone` | Zona (`presence-*`). |
| `event.presence.formattedDuration()` | Duración legible (`presence-*`). |

### Cómo se resuelve una plantilla

`SpelNotificationTemplateEngine.render(...)` recorre mapas y listas recursivamente. Cada valor de tipo `String` se interpreta como una **expresión SpEL completa**; los valores de otros tipos se mantienen.

```mermaid
flowchart TD
    DT["DeliveryTemplate"]
    DT --> PAYLOAD["payload: Map"]
    DT --> CONFIG["configuration: Map"]
    PAYLOAD --> P1["camera = event.cameraCode"]
    PAYLOAD --> P2["image = event.imageUrl"]
    PAYLOAD --> P3["kind = literal SpEL: 'snapshot'"]
    CONFIG --> QUERY["query.camera = event.cameraCode"]
    P1 --> ENGINE["SpelNotificationTemplateEngine.render()"]
    P2 --> ENGINE
    P3 --> ENGINE
    QUERY --> ENGINE
    ENGINE --> R1["payload: camera = saloncito"]
    ENGINE --> R2["payload: image = URL evaluada"]
    ENGINE --> R3["payload: kind = snapshot"]
    ENGINE --> R4["configuration: query.camera = saloncito"]
```

Para producir un **literal de texto** en `render`, la expresión debe contener comillas propias de SpEL: `"'snapshot'"`. Un string como `"snapshot"` sin esas comillas sería interpretado como acceso a una propiedad llamada `snapshot`.

`interpolate(...)` también está implementado y reemplaza fragmentos `{{ expresion }}` dentro de una cadena. Es una operación **distinta**: el flujo de `NotifierDispatcher` utiliza `render(...)` tanto para `payload` como para `deliveryTemplate.configuration`; no invoca `interpolate(...)`.

### Validación de expresiones al guardar

Cuando se usa `PUT /api/notifiers/{id}`, `NotifierConfigurationService` llama a `NotificationExpressionValidator`. `SpelNotificationExpressionValidator` resuelve la clase anotada con `@NotificationType`, genera un evento de prueba mediante Instancio y evalúa el **payload** contra una `Notification` de prueba. Si la evaluación falla, lanza `InvalidNotifierExpressionException`.

El validador de guardado recibe `deliveryTemplate.payload()`; la configuración dinámica (`deliveryTemplate.configuration`) se procesa en el despacho.

## Canales de entrega

`DeliveryDispatcher` registra los beans `ChannelAdapter` en un mapa indexado por `type()`. Cada entrega contiene:

```java
public record Delivery(
    String integrationId,
    String channel,
    Map<String, Object> configuration,
    Object payload
) {}
```

Para construirla, `NotifierDispatcher` comienza con `Integration.configuration` y superpone las claves obtenidas al evaluar `DeliveryTemplate.configuration`. El payload se evalúa con el mismo motor SpEL.

| Canal | Clase | Configuración utilizada | Comportamiento |
| --- | --- | --- | --- |
| `http` | `HttpNotificationChannel` | `uri`, `method`, `query` | Envía con `RestClient`. `POST` por defecto; admite `GET`, `POST`, `PUT`, `PATCH`, `DELETE`. |
| `log` | `LogNotificationChannel` | `payload` (clave consultada) | Escribe el payload en el log. |
| `websocket` | `WebSocketNotificationChannel` | `topic` | Publica con `SimpMessagingTemplate.convertAndSend(...)`. |

**HTTP:** los parámetros `query` se añaden a la URI. `POST`, `PUT` y `PATCH` envían `Delivery.payload()` como cuerpo; `GET` y `DELETE` realizan una petición sin cuerpo.

**WebSocket:** el endpoint STOMP/SockJS es `/ws`. El broker simple atiende destinos `/topic` y el prefijo de aplicación es `/app`. Cuando no se configura `topic`, se usa `/topic/default`.

**Ejecución:** `notificationExecutor` utiliza `ThreadPoolTaskExecutor`, con `corePoolSize` igual al número de procesadores disponibles, `maxPoolSize` al doble y cola de 100. `DeliveryDispatcher` ejecuta los adaptadores en ese pool y registra las excepciones de cada envío.

## Configuración en MongoDB

La configuración de notificaciones se almacena en **dos colecciones distintas**:

- `config_integrations`: canal y parámetros base de transporte.
- `config_channel_notifiers`: suscripción al tipo de evento, estado, horario, integración y plantilla.

Los siguientes son **documentos de ejemplo compatibles con los modelos de persistencia del código**; las URLs e identificadores se muestran como valores ilustrativos.

### `config_integrations`

```json
{
  "_id": "cctv-webhook",
  "channel": "http",
  "configuration": {
    "uri": "https://example.com/hooks/cctv",
    "method": "POST"
  }
}
```

### `config_channel_notifiers`

```json
{
  "_id": "image-created-webhook",
  "notificationType": "image-created",
  "integrationId": "cctv-webhook",
  "enabled": true,
  "schedule": "DAILY 08:00-22:00",
  "deliveryTemplate": {
    "configuration": {
      "query": {
        "camera": "event.cameraCode"
      }
    },
    "payload": {
      "cameraCode": "event.cameraCode",
      "cameraName": "event.cameraName",
      "imageId": "event.imageId",
      "imageUrl": "event.imageUrl",
      "eventType": "'image-created'"
    }
  }
}
```

Para el evento de ejemplo de la cámara `saloncito`, el motor construye un cuerpo con datos resueltos y agrega `camera=saloncito` a los parámetros de consulta del HTTP saliente.

### Administración de notifiers

**Guardar o actualizar:** `PUT /api/notifiers/image-created-webhook`

```json
{
  "notificationType": "image-created",
  "integrationId": "cctv-webhook",
  "enabled": true,
  "schedule": "DAILY 08:00-22:00",
  "deliveryTemplate": {
    "configuration": {},
    "payload": {
      "cameraCode": "event.cameraCode",
      "imageUrl": "event.imageUrl"
    }
  }
}
```

**Habilitar o deshabilitar:** `PATCH /api/notifiers/image-created-webhook/enabled`

```json
{
  "enabled": false
}
```

La consulta, escritura y actualización de notifiers pasan por `NotifierConfigurationService` y los puertos de repositorio correspondientes.

### Carga y actualización de registros

```mermaid
flowchart LR
    M[(MongoDB)]
    M --> NC["config_channel_notifiers"]
    M --> IC["config_integrations"]
    NC --> NR["NotifierRegistry"]
    IC --> IR["IntegrationRegistry"]
    NR --> NM["Map: notificationType → List of Notifier"]
    IR --> IM["Map: id → Integration"]
    NM --> ND["NotificationDispatcher / NotifierDispatcher"]
    IM --> ND
```

Ambos registros cargan los datos al recibir `ApplicationReadyEvent`. Después se actualizan por tareas `@Scheduled` con retraso fijo, predeterminado de 60 000 ms:

```properties
notifications.reload-interval-ms=60000
integrations.reload-interval-ms=60000
```

Los mapas cargados se sustituyen por nuevas instantáneas inmutables (`Map.copyOf(...)`) mediante referencias `volatile`. Guardar o cambiar el estado de un notifier también recarga `NotifierRegistry` en ese momento.

## Persistencia y almacenamiento

| Colección MongoDB | Entidad |
| --- | --- |
| `cameras` | Cámara. |
| `images` | Metadatos de imagen, cámara, ubicación y fecha de creación. |
| `flights` | Vuelo, seguimiento, aeronave, posición, tiempos y metadatos. |
| `presence_events` | Persona, tipo de evento, fecha, fuente y zona. |
| `config_integrations` | Integración de entrega. |
| `config_channel_notifiers` | Notifier y plantilla. |

Los archivos de imagen **no se escriben en MongoDB**. Se registra su ubicación (`ImageLocation`, directorio y nombre) y `FilesystemImageStorageAdapter` los lee del sistema de archivos cuando se consultan.

El enriquecimiento de vuelos incluye fotografías de aeronaves consultadas mediante el adaptador externo de **Planespotters** y propiedades de clasificación configuradas bajo `flight`.

## Ejecución

Requisitos: **Java 17** y un servidor **MongoDB** accesible. Se utiliza el Maven Wrapper incluido en el repositorio.

```bash
./mvnw spring-boot:run
```

Para generar el artefacto:

```bash
./mvnw clean package
```

El servicio utiliza el puerto **8080** declarado en `application.yml`. Las propiedades de conexión MongoDB, URL pública, CORS, catálogos de aeronaves y Planespotters están definidas en ese archivo. Por ejemplo, para sustituir la URI de MongoDB al ejecutar:

```bash
SPRING_MONGODB_URI='mongodb://usuario:password@localhost:27017/cctv?authSource=admin' ./mvnw spring-boot:run
```

Para la URL pública usada en las referencias de imágenes se utiliza `cctv.public-url`; los intervalos del registro de notifiers e integraciones corresponden a `notifications.reload-interval-ms` e `integrations.reload-interval-ms`.

---

**CCTV API — From events to actions.**