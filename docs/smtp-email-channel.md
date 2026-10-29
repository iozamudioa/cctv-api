# Email channel — SMTP configurable por integración

Beacon utiliza el mismo motor de notificaciones existente:

`NotificationSender / NotificationPublisher → DeliverySender → DeliveryDispatcher → EmailNotificationChannel → SendMailUseCase → SendMailService → MailSenderPort → SmtpMailAdapter`.

**No hay un servicio SMTP global:** el canal `email` lee la configuración de la integración seleccionada en `config_integrations`. El adaptador utiliza Spring Mail / Jakarta Mail, sin acoplamiento a Gmail, Outlook ni otro proveedor. Se reutilizan los IDs de integración y el payload del Sender o las plantillas SpEL existentes.

## 1. Agregar una integración en MongoDB

Selecciona la base de datos `cctv`:

```javascript
use cctv
db.config_integrations.updateOne(
  { _id: "fueler-email" },
  {
    $set: {
      channel: "email",
      configuration: {
        host: "smtp.example.com",
        port: 587,
        username: "notifications@example.com",
        passwordEnv: "BEACON_SMTP_PASSWORD",
        auth: true,
        startTls: true,
        from: "notifications@example.com",
        fromName: "Fueler",
        replyTo: "soporte@example.com",
        connectionTimeoutMs: 10000,
        timeoutMs: 10000,
        writeTimeoutMs: 10000
      }
    }
  },
  { upsert: true }
)
```

Configura la variable `BEACON_SMTP_PASSWORD` **en el proceso / contenedor donde ejecutas Beacon** (no en MongoDB), con una credencial válida para tu proveedor SMTP. El campo `passwordEnv` es el nombre de esa variable, **no su valor**. No incluyas secretos en commits ni documentos Mongo.

Si usas Docker Compose, por ejemplo:

```yaml
services:
  cctv:
    environment:
      BEACON_SMTP_PASSWORD: ${BEACON_SMTP_PASSWORD}
```

El nombre del servicio en Compose anterior es ilustrativo; ajusta al nombre real. No registres contraseñas en el `compose.yaml`.

El `IntegrationRegistry` existente recarga las integraciones periódicamente (normalmente cada 60 segundos), por lo que puede tomar ese tiempo ver la configuración nueva sin reiniciar. Sí debes recrear/reiniciar el contenedor si agregas una variable de entorno nueva.

### Variantes de transporte

| Proveedor | Host (referencial) | Puerto | TLS |
| --- | --- | --- | --- |
| Gmail | `smtp.gmail.com` | 587 | `startTls: true` |
| Microsoft 365 | `smtp.office365.com` | 587 | `startTls: true` |
| SMTP compatible con SSL implícito | Host de tu proveedor | 465 | `ssl: true`, `startTls: false` |

Usa únicamente servidores/cuentas autorizados. Gmail habitualmente requiere contraseña de aplicación para SMTP con contraseña si la cuenta es elegible. En Microsoft 365, SMTP AUTH puede estar deshabilitado o necesitar OAuth2/políticas específicas; **esta primera versión implementa SMTP AUTH con usuario y contraseña**, no OAuth2. Por lo tanto, no funcionará con cuentas que solo acepten OAuth2. El remitente `from` debe estar permitido por el proveedor SMTP. `fromName` cambia solo el nombre visible.

## 2. POST del Sender (texto plano)

```http
POST /api/notifications/send
Content-Type: application/json
X-Notification-Key: <tu-clave>
```

```json
{
  "id": "fueler-email-001",
  "source": "fueler",
  "title": "Prueba de correo desde Beacon",
  "message": "Hola, este correo se entregó utilizando el canal SMTP.",
  "targets": [
    {
      "integrationId": "fueler-email",
      "recipient": {
        "email": "destinatario@example.com"
      }
    }
  ]
}
```

El `EmailNotificationChannel` utiliza `payload.title` como asunto y `payload.message` como cuerpo. Los destinatarios directos aceptan `recipient.email` o `recipient.to`, y opcionalmente `recipient.cc` y `recipient.bcc`. Cada destinatario puede ser una dirección o una lista. Si no hay destinatario directo, el canal permite `to`, `cc` y `bcc` provenientes del payload del evento o de la integración, lo cual permite usar también `NotifierDispatcher`.

## 3. POST del Sender (plantilla SpEL)

Registra una plantilla mediante la colección existente:

```javascript
db.config_notification_templates.updateOne(
  { _id: "fueler-email-welcome" },
  { $set: {
    title: "'Bienvenido a Fueler, ' + event.metadata.nombre",
    message: "'Hola ' + event.metadata.nombre + ', tu acceso ya está habilitado.'"
  }},
  { upsert: true }
)
```

Después:

```json
{
  "id": "fueler-email-002",
  "source": "fueler",
  "templateId": "fueler-email-welcome",
  "metadata": { "nombre": "Olda" },
  "targets": [
    {
      "integrationId": "fueler-email",
      "recipient": { "email": "destinatario@example.com" }
    }
  ]
}
```

El resultado será un correo con asunto **Bienvenido a Fueler, Olda** y cuerpo **Hola Olda, tu acceso ya está habilitado.**

## 4. Identidades y HTML

Para otra aplicación, crea otra integración `channel: "email"` con el mismo `host`/`username`/`passwordEnv`, pero un `fromName` diferente. No necesitas otro adaptador ni código específico del cliente; por ahora las identidades se configuran directamente en `config_integrations`.

De forma opcional, configura `html: true` en la integración para que el cuerpo se interprete como HTML. El valor predeterminado es texto plano. No envíes contenido HTML aportado por usuarios sin sanitizarlo.

Los campos `from`, `fromName` y parámetros SMTP se resuelven de la configuración de la integración, no del `recipient` del request.

## Alcance y limitaciones

- Canales actuales (`http`, `websocket`, `log`) y Notifiers existentes: sin modificaciones.
- SMTP configurable por integración; soporta autenticación básica, STARTTLS y SSL implícito. No se incorpora soporte OAuth2 ni adjuntos en esta versión.
- Sin nuevas colecciones: se utiliza `config_integrations` y `config_notification_templates`.
- `202 Accepted` en el endpoint significa encolado, **no garantiza que el servidor SMTP aceptó o entregó el correo**. Las fallas SMTP quedan registradas en los logs del `DeliveryDispatcher`.
- Esta implementación **no agrega pruebas unitarias**; compila y valida la conexión SMTP con una cuenta de prueba antes de desplegar a producción.
