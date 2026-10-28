# Notification Sender: plantillas y mensajes directos

El endpoint existente `POST /api/notifications/send` acepta ahora **dos modalidades**:

- **Plain:** omitir `templateId` y enviar `message` literalmente; no se ejecuta SpEL.
- **Template:** enviar `templateId` y un objeto `metadata`; se busca la plantilla en MongoDB y se renderiza con el motor SpEL existente.

La plantilla define el mensaje; `message` y `title` del request no sobreescriben el texto cuando existe `templateId`.

## Preparar la plantilla de prueba

En la misma base de MongoDB que utiliza CCTV API:

```javascript
db.config_notification_templates.updateOne(
  { _id: "telegram-greeting" },
  { $set: {
    title: null,
    message: "Hola <<nombre>> este es la hora: <<hora>>"
  } },
  { upsert: true }
)
```

Los marcadores `<<nombre>>` y `<<hora>>` se traducen internamente al contexto `event.metadata` y se procesan reutilizando `SpelNotificationTemplateEngine.interpolate()`. También se admiten plantillas SpEL existentes con `{{event.metadata['nombre']}}`. Los valores se suministran como datos; no se evalúan como código.

## Enviar a Telegram mediante tu integración HTTP/Home Assistant existente

Sustituye `ID_DE_TU_INTEGRACION_TELEGRAM` por el `id` **real** en `config_integrations` que ya funciona con Telegram.

```http
POST /api/notifications/send
Content-Type: application/json
X-Notification-Key: <NOTIFICATION_SENDER_API_KEY>
```

```json
{
  "id": "saludo-001",
  "source": "homelab",
  "templateId": "telegram-greeting",
  "metadata": {
    "nombre": "Olda",
    "hora": "08:45"
  },
  "targets": [
    {
      "integrationId": "ID_DE_TU_INTEGRACION_TELEGRAM"
    }
  ]
}
```

El contenido de `message` que se entrega en el payload será:

```text
Hola Olda este es la hora: 08:45
```

La API no consulta la hora del servidor; `hora` es el valor recibido en `metadata`.

## Comportamiento y errores

- Sin `templateId`, se exige `message` no vacío; el formato original del payload queda intacto.
- Con `templateId`, `message` no es obligatorio.
- Plantilla inexistente: HTTP 404.
- Metadatos requeridos por marcadores simples que faltan: HTTP 400.
- Integración inexistente: HTTP 400.
- HTTP 202 significa solicitud aceptada para despacho asíncrono; no confirma entrega por Telegram.
- La clave `NOTIFICATION_SENDER_API_KEY` sigue siendo obligatoria.

No se agregaron todavía canales Push, SMTP ni una API CRUD de plantillas: las plantillas se registran en MongoDB. El flujo de eventos, notifiers, AOP y SpEL existentes no cambia.
