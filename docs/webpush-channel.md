# Raven Web Push — nuevo ChannelAdapter `webpush`

El canal no conoce las aplicaciones ni los usuarios. Recibe `destination = subscriberKey`,
resuelve la suscripción desde MongoDB y envía un mensaje Web Push cifrado y firmado con VAPID.

```text
NotificationSender -> DeliveryDispatcher -> WebPushNotificationChannel
  -> SendWebPushService -> PushSubscriptionRepositoryPort (MongoDB)
  -> WebPushSenderPort -> proveedor Push -> navegador / Service Worker
```

## 1. Preparación: VAPID y configuración

Genera **una pareja P-256** de claves VAPID (una sola vez):

```bash
docker run --rm node:22-alpine sh -c 'npx --yes web-push generate-vapid-keys --json'
```

Configura en el **contenedor de Raven** (nunca en MongoDB, el frontend ni GitHub):

```env
WEB_PUSH_VAPID_PUBLIC_KEY=...
WEB_PUSH_VAPID_PRIVATE_KEY=...
WEB_PUSH_VAPID_SUBJECT=mailto:admin@example.com
NOTIFICATION_SENDER_API_KEY=...
# Opcional: lista permitida de proveedores Push
WEB_PUSH_ALLOWED_HOSTS=fcm.googleapis.com,updates.push.services.mozilla.com,web.push.apple.com
```

La llave VAPID privada **debe permanecer estable** entre despliegues. Recrea el contenedor
si agregas/cambias variables de entorno. Esta implementación usa
`nl.martijndwars:web-push:5.1.2`, con Bouncy Castle y jose4j declarados
explícitamente. Suscribirse y recibir Push requiere un contexto seguro
(`localhost` para pruebas o HTTPS).

## 2. Registrar integración `webpush` en Mongo

En la base `cctv`, reutiliza la colección existente:

```javascript
db.config_integrations.updateOne(
  { _id: "zamvel-webpush" },
  {
    $set: {
      channel: "webpush",
      configuration: { appId: "zamvel-academy" }
    }
  },
  { upsert: true }
)
```

`IntegrationRegistry` recarga las integraciones periódicamente. `appId` separa
los destinos de cada cliente: una integración solo puede enviar a suscripciones
registradas para ese mismo `appId`.

## 3. Obtener suscripción del navegador

```http
GET https://cctv-api.ioza.dev/api/push/vapid-public-key
```

```json
{ "publicKey": "B..." }
```

Para una primera prueba, abre `docs/examples/webpush/index.html` desde un
servidor local:

```bash
cd docs/examples/webpush
python3 -m http.server 8081
# abre http://localhost:8081
```

Introduce la clave VAPID pública, pulsa **Activar notificaciones** y copia el
JSON que devuelve el navegador. El `sw.js` contiguo muestra las notificaciones
y abre la URL relativa al tocarlas.

**NO pongas `NOTIFICATION_SENDER_API_KEY` en el JavaScript de la SPA.**
La suscripción real contiene un `endpoint` y dos claves (`p256dh`, `auth`).
Un backend confiable debe autenticar al usuario y registrar la suscripción
en Raven (para la demo, copia manualmente el JSON a tu cliente REST).

## 4. Registrar en Raven

```http
POST https://cctv-api.ioza.dev/api/push/subscriptions
X-Notification-Key: <clave-privada-del-servidor>
Content-Type: application/json
```

```json
{
  "appId": "zamvel-academy",
  "endpoint": "https://fcm.googleapis.com/fcm/send/...",
  "keys": {
    "p256dh": "<clave-real-del-navegador>",
    "auth": "<secreto-real-del-navegador>"
  }
}
```

Respuesta **201 Created**:

```json
{ "subscriberKey": "sub_..." }
```

Mongo guarda `push_subscriptions`, con `appId`, `endpoint`, claves de cifrado,
`active` y timestamps. Registrar otra vez el mismo `appId + endpoint` produce
el mismo identificador; si el navegador cambia su endpoint, entrega uno nuevo.

Baja autorizada (idempotente):

```http
DELETE https://cctv-api.ioza.dev/api/push/subscriptions/sub_...
X-Notification-Key: <clave-privada-del-servidor>
```

Devuelve **204 No Content**.

## 5. Enviar usando nuestro Sender existente

```http
POST https://cctv-api.ioza.dev/api/notifications/send
X-Notification-Key: <clave-privada-del-servidor>
Content-Type: application/json
```

```json
{
  "id": "raven-push-001",
  "source": "zamvel-academy",
  "title": "🐦‍⬛ Raven",
  "message": "¡Qué tranza, Olda! El cuervo llegó al navegador.",
  "targets": [
    {
      "integrationId": "zamvel-webpush",
      "destination": "sub_TU_SUBSCRIBER_KEY",
      "options": {
        "url": "/",
        "ttl": 300,
        "icon": "/icon.png"
      }
    }
  ]
}
```

Puedes enviar a más de un navegador incluyendo varios `targets`, cada uno
con su propio `destination`. No hay grupos, cuentas ni lógica de tareas dentro
de Raven. `options.url` / `options.icon` aceptan rutas relativas al origen;
`options.ttl` admite 0 a 86400 segundos. Un `templateId` SpEL existente
también funciona.

El servidor Push puede aceptar el envío sin que el dispositivo lo muestre;
el **202 Accepted** significa que Raven encoló la entrega, no confirmación
visual. Ante HTTP 404/410 del servicio Push, Raven desactiva esa suscripción.

## 6. Seguridad y alcance

- La **clave pública VAPID** es compartible, pero la **privada no**.
- El `subscriberKey` identifica la dirección, **no es una contraseña**.
- El frontend no envía directamente a Raven con `X-Notification-Key`:
  el backend de la aplicación media el registro y el envío.
- Los endpoints Push aceptan solo URLs HTTPS de servicios Push explícitamente
  permitidos en `WEB_PUSH_ALLOWED_HOSTS`; no hacen POST a URLs arbitrarias.
- `appId` se comprueba contra la integración al enviar. La primera versión usa
  una clave servidor compartida, sin autenticación multi-tenant por aplicación.
- Los eventos Notifier también pueden configurar un `destination` dinámico
  en la configuración renderizada, aunque el camino recomendado para aplicaciones
  externas es `NotificationSender`.
- No se añadieron pruebas unitarias. La compilación se comprueba mediante CI
  sin ejecutar tests; el envío real se valida al desplegar y registrar un navegador.
- iOS exige agregar la aplicación web a la pantalla de inicio para Web Push.
