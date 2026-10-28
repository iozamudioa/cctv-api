# Notification Sender: SpEL y mensajes directos

`POST /api/notifications/send` tiene dos modalidades:

- **PLAIN**: sin `templateId`, envía `message` literalmente; SpEL no se evalúa.
- **TEMPLATE**: con `templateId`, busca la plantilla en MongoDB, evalúa sus expresiones **SpEL** usando `metadata`, y envía el texto generado.

La plantilla gobierna `title` y `message`; los valores del request no los sustituyen al usar `templateId`.

## 1. Guardar la plantilla en MongoDB

La colección es `config_notification_templates` (la misma base de datos de CCTV API).

```javascript
db.config_notification_templates.updateOne(
  { _id: "telegram-greeting" },
  {
    $set: {
      title: null,
      message: "'Hola ' + event.metadata.nombre + ', esta es la hora: ' + event.metadata.hora"
    }
  },
  { upsert: true }
)
```

**Importante:** `message` es una expresión SpEL completa, **no** una cadena con `<<variables>>`. Los textos fijos dentro de la expresión llevan comillas simples, como en `'Hola '`. Si deseas un título fijo, utiliza una expresión literal, por ejemplo `title: "'Saludo'" `.

Se reutiliza `SpelNotificationTemplateEngine.evaluate()`, con `Notification` como raíz del contexto. Los datos llegan por `event.metadata.nombre` y `event.metadata.hora`. La notación por índice `event.metadata['nombre']` sigue siendo válida. También funciona el acceso a mapas anidados, por ejemplo `event.metadata.vehiculo.referencia`.

## 2. Enviar por la integración HTTP de Home Assistant → Telegram

Conserva el header `X-Notification-Key` correspondiente a `NOTIFICATION_SENDER_API_KEY`, y sustituye `ID_DE_TU_INTEGRACION_TELEGRAM` por el id real ya configurado en `config_integrations`.

```http
POST /api/notifications/send
Content-Type: application/json
X-Notification-Key: <tu-clave>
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

El campo `message` del payload resultante será:

```text
Hola Olda, esta es la hora: 08:45
```

`hora` es el dato que aporta el cliente, no la hora calculada por el servidor.

## Compatibilidad y alcance

- Sin `templateId`, `message` sigue siendo obligatorio y se entrega literalmente, sin evaluar SpEL.
- Con `templateId`, `message` del request es opcional y el mensaje sale de la plantilla.
- No existe conversión de `<<nombre>>` ni sintaxis de reemplazo adicional.
- Plantilla inexistente: HTTP 404.
- Sin mensaje en modo PLAIN: HTTP 400.
- Integración inexistente: HTTP 400.
- HTTP 202 significa aceptado para despacho asíncrono, no confirmación de recepción en Telegram.
- Las plantillas se administran en MongoDB; aún no existe un CRUD para ellas.

Los eventos, notifiers y su mecanismo SpEL/AOP permanecen intactos.
