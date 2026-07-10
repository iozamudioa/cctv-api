# CCTV API

> **De eventos a acciones.**
> Un backend modular para cámaras, seguimiento de vuelos y notificaciones orientadas a eventos, construido con Arquitectura Hexagonal.

![Java](https://img.shields.io/badge/Java-17-007396)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F)
![MongoDB](https://img.shields.io/badge/MongoDB-Database-47A248)
![Docker](https://img.shields.io/badge/Docker-Ready-2496ED)
![License](https://img.shields.io/badge/license-MIT-blue)

---

# Resumen

CCTV API es el backend que impulsa mi ecosistema personal de vigilancia y automatización en homelab.

Comenzó como una pequeña REST API para almacenar imágenes generadas por MotionEye, y evolucionó hacia una plataforma orientada a eventos capaz de recibir, persistir y reaccionar a eventos del mundo real como:

* Capturas de cámaras
* Aeronaves detectadas por FlightRadar24
* Automatizaciones de Home Assistant
* Futuros eventos IoT

En lugar de acoplar la lógica de negocio con las integraciones, cada evento puede disparar uno o múltiples canales de notificación configurados externamente.

El proyecto sigue una filosofía simple:

> **Las reglas de negocio nunca deberían preocuparse por de dónde vienen los datos o hacia dónde van las notificaciones.**

### Captura de la API

![API Screenshot](docs/images/api-capture.png)

---

# Características

* REST API
* Arquitectura Hexagonal (Ports & Adapters)
* Persistencia en MongoDB (metadatos)
* Almacenamiento de imágenes en FileSystem (archivos binarios)
* Notificaciones orientadas a eventos
* Plantillas dinámicas de notificación vía SpEL
* Envío asíncrono de notificaciones
* Canales de notificación configurables (`http`, `log`)
* Manejo global de errores REST
* Soporte de paginación para consultas de eventos

---

# Matriz de Compatibilidad

| Componente | Actual |
|---|---|
| Java | 17 |
| Spring Boot | 4.1.0 |
| Spring Web MVC | Incluido |
| Spring Data MongoDB | Incluido |
| MongoDB | Requerido |
| Herramienta de build | Maven Wrapper (`mvnw`) |

Si ejecutas con otra versión de Java, la aplicación podría funcionar, pero la base soportada para este proyecto es Java 17.

---

# Arquitectura

La aplicación sigue una arquitectura de Ports & Adapters (Hexagonal).

```mermaid
flowchart TD
    REST --> UseCases
    UseCases --> Ports
    Ports --> Mongo
    Ports --> Storage
    Ports --> Notifications
    Notifications --> HTTP
    Notifications --> LOG
    Notifications --> ???
```

La dirección de dependencias siempre apunta hacia el dominio.

* Domain no conoce Spring.
* Application depende de puertos.
* Adapters implementan esos puertos.

---

# Estructura del Proyecto

```text
src/main/java/mx/london18/cctv/
  adapters/
    in/rest/
      controller/
      exception/
      mapper/
      request/
      response/
      support/
    out/
      notification/
      persistence/mongo/
      storage/filesystem/
  application/
    camera/
    flight/
    image/
    notification/
    shared/
  config/
  domain/
    exception/
    model/
```

Cada capa tiene una responsabilidad única.

---

# Contrato REST API

## Camera

* `POST /api/cameras`
* `GET /api/cameras/{cameraCode}/events?date=YYYY-MM-DD&page=0&size=10`
* `GET /api/cameras/{cameraCode}/latest`

Ejemplo de request:

```json
{
  "code": "saloncito",
  "name": "Saloncito"
}
```

Ejemplo de response:

```json
{
  "id": "686ecc2f6d69f523afaf7d0f"
}
```

## Image

* `POST /api/images`
* `GET /api/images/{imageId}`

Ejemplo de request:

```json
{
  "cameraCode": "saloncito",
  "absolutePath": "/media/saloncito/2026-07-10/01-03-22.jpg"
}
```

Ejemplo de response:

```json
{
  "id": "686ecd8e6d69f523afaf7d20"
}
```

## Flight

* `POST /api/flights`
* `GET /api/flights?date=YYYY-MM-DD&page=0&size=10`
* `GET /api/flights/latest`

Ejemplo mínimo de request:

```json
{
  "airline": "Aeromexico",
  "callsign": "AMX123",
  "altitude": 32000,
  "timestamp": "2026-07-10T06:20:00Z"
}
```

---

# Modelo de Errores

Todos los errores de la API usan un formato de respuesta unificado:

```json
{
  "timestamp": "2026-07-10T07:30:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Camera not found with code: patio",
  "path": "/api/cameras/patio/latest",
  "details": []
}
```

Los errores de validación incluyen detalles por campo:

```json
{
  "details": [
    { "field": "cameraCode", "message": "Camera code is required" }
  ]
}
```

---

# Motor de Notificaciones

Las notificaciones se despachan por canales independientes que implementan un contrato:

```java
ChannelAdapter
```

Canales actuales:

* `http`
* `log`

Agregar un nuevo canal requiere:

1. Crear una nueva clase adapter.
2. Implementar `ChannelAdapter`.
3. Registrar el adapter como Spring Bean.

Sin cirugía de switch-case en el dispatcher.

---

# Despacho Asíncrono

La entrega de notificaciones usa un executor dedicado y despacha cada canal de manera independiente.

Qué garantiza:

* El hilo principal de la request no espera llamadas remotas de canales.
* Un canal fallando no bloquea a los demás.

Qué no garantiza (todavía):

* Retries
* Dead Letter Queue
* Tracking de confirmación de entrega
* Rate limiting por canal

En resumen: rápido y práctico, no una plataforma de mensajería distribuida fingiendo serlo.

---

# Plantillas Dinámicas (SpEL)

Los payloads de notificación se configuran en `application.yml` y se evalúan en runtime.

Raíz de configuración:

```yaml
notification:
  routes:
    <event-type>:
      <channel-id>:
        enabled: true|false
        uri: https://example.com/webhook          # http channel
        method: GET|POST|PUT|PATCH|DELETE         # optional, defaults to POST
        query:                                    # optional (http)
          key: <spel-expression>
        payload:                                  # optional (http/log)
          any: <spel-expression>
```

Claves soportadas por canal:

* `enabled`
* `uri` (http)
* `method` (http)
* `query` (http)
* `payload` (http, log)

Contexto SpEL disponible (el objeto raíz es `Notification`):

* `id`
* `type`
* `createdAt`
* `event.<field>` (por ejemplo `event.cameraCode`, `event.model`)

Ejemplo:

```yaml
notification:
  routes:
    image-created:
      http:
        enabled: true
        method: POST
        uri: https://example.com/webhook
        payload:
          imageId: event.imageId
          cameraCode: event.cameraCode
          createdAt: event.createdAt
      log:
        enabled: true
        payload: |
          imageId: {{ event.imageId }}
          camera: {{ event.cameraName }}
```

---

# Persistencia

## MongoDB

Almacena metadatos de:

* Cameras
* Images
* Flights

## FileSystem

Almacena archivos binarios de imágenes a partir de rutas absolutas.

Como metadatos y almacenamiento binario están separados, reemplazar FileSystem por S3/MinIO/Azure Blob solo requiere un nuevo adapter de `ImageStoragePort`.

---

# Configuración por Entorno

La configuración local actual usa endpoints de homelab y credenciales de Mongo en configuración.

Para despliegues portables, se recomiendan variables de entorno:

```yaml
spring:
  mongodb:
    uri: ${MONGO_URI}

cctv:
  public-url: ${CCTV_PUBLIC_URL}
```

Perfiles recomendados:

* `application-dev.yml`
* `application-prod.yml`

---

# Docker y Homelab

Esta API corre en mi homelab como un contenedor orquestado con Docker Compose.

Sí, realmente está corriendo ahí, no solo "docker-ready" en términos espirituales.

Ejemplo de servicio Compose:

```yaml
services:
  cctv-api:
    image: your-registry/cctv-api:latest
    container_name: cctv-api
    restart: unless-stopped
    ports:
      - "8080:8080"
    environment:
      MONGO_URI: mongodb://admin:admin123@mongo:27017/cctv?authSource=admin
      CCTV_PUBLIC_URL: https://cctv-api.ioza.dev
    networks:
      - homelab

networks:
  homelab:
    external: true
```

Si tu stack Compose también corre MongoDB, conecta ambos servicios a la misma red y usa el nombre del servicio de Mongo como host.

---

# Ejecución del Proyecto (Local)

Requisitos:

* Java 17
* MongoDB

Ejecutar:

```bash
./mvnw spring-boot:run
```

Generar paquete:

```bash
./mvnw clean package
```

---

# Estado de Pruebas

Las pruebas automatizadas actuales son intencionalmente mínimas:

* Spring context load test

Expansión planificada de pruebas:

* Servicios de Application (use cases)
* Pruebas de integración de adapters (Mongo, canales de notificación)
* Pruebas de contrato REST

---

# Principios de Diseño

* SOLID
* Ports & Adapters
* Open/Closed Principle
* Dependency Inversion
* Composition over Inheritance
* Configuration over Code
* Single Responsibility Principle

Objetivo: software que se mantenga sostenible después de uso real, no cosplay de arquitectura.

---

# Ideas Futuras

* Telegram Channel
* Discord Channel
* Email Channel
* Microsoft Teams Channel
* WebSocket notifications
* Retry policies
* Dead Letter Queue
* Metrics with Micrometer
* OpenTelemetry tracing
* Amazon S3 storage
* Rate limiting per channel
* Notification history
* Notification dashboard
* Scheduled notifications

---

# ¿Por qué este proyecto?

Porque la arquitectura se aprende construyendo.

Esta aplicación corre en mi homelab y procesa eventos reales de MotionEye, Home Assistant y FlightRadar24.

Cada nueva feature existe porque realmente la necesitaba.

Esa restricción mantiene el diseño práctico en lugar de académico.

---

# About

Este proyecto es parte de mi homelab personal y funciona como un playground para experimentar con arquitectura de software, Spring Boot, integraciones distribuidas y diseño orientado a eventos.

Cada feature agregada aquí resolvió (o está resolviendo) primero un problema real. Si una abstracción sobrevive al uso real, probablemente sea una buena abstracción.

Creo firmemente que la mejor arquitectura es la que sigue teniendo sentido seis meses después, cuando ya olvidaste por qué la escribiste.
