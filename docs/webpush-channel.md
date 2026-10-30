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

Al desplegar Raven, Spring Boot sirve la página directamente desde sus recursos
estáticos:

**https://cctv-api.ioza.dev/push-test/**

Los archivos son `src/main/resources/static/push-test/index.html` y
`src/main/resources/static/push-test/sw.js`. No hace falta Nginx adicional,
ni servidor Node/Python para la prueba. La página consulta automáticamente
`GET /api/push/vapid-public-key` desde el **mismo origen** y registra
`./sw.js` con alcance `/push-test/`.

Pulsa **Activar notificaciones** y acepta los permisos. A continuación
**Mostrar notificación local** permite comprobar Service Worker y permisos,
pero **no** es un envío Web Push real. Copia el JSON con
**Copiar JSON para POST** y regístralo desde tu cliente REST.

La página usa HTTPS y no contiene `NOTIFICATION_SENDER_API_KEY`;
si el despliegue usa un proxy inverso, verifica que permita
`/push-test/`, `/push-test/sw.js` y `/api/push/vapid-public-key`.
El navegador solo se suscribe al origen actual. Si pruebas con localhost,
la suscripción será distinta de la creada en el dominio público.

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

## 7. Publicación de la página de prueba

`/push-test/` se sirve desde el JAR de Spring Boot, por lo que necesitas
fusionar y desplegar la rama del canal Web Push antes de abrirla.
No debe publicarse la clave de envío en JavaScript: el JSON generado se
registra mediante un cliente REST o, más adelante, por un backend autorizado.
La página es una herramienta de diagnóstico y se puede retirar cuando
ZamVel Academy disponga de su propio Service Worker.

## 8. Botón Test Notification (Push real)

La página `/push-test/` incluye **Test Notification (Push real)** además de
la prueba local. El botón **no utiliza ni solicita** `X-Notification-Key`.
Para usarlo debes:

1. Activar notificaciones en el navegador y copiar el JSON generado.
2. Registrar ese JSON desde un cliente HTTP autorizado con
   `POST /api/push/subscriptions`.
3. Activar expresamente la prueba en el servidor (solo durante pruebas):
   ```env
   RAVEN_PUSH_TEST_ENABLED=true
   RAVEN_PUSH_TEST_ORIGIN=https://cctv-api.ioza.dev
   ```
4. Volver a la página, seleccionar la integración `zamvel-webpush` y pulsar
   **Test Notification (Push real)**.

El frontend calcula localmente el mismo `subscriberKey` determinista que
devuelve el registro en MongoDB, sin exponer el secreto servidor. El botón llama
a `POST /api/push/test`, con el endpoint y claves de **su propia**
suscripción como prueba de posesión. Raven verifica el registro activo, las
claves y la pertenencia a la integración, y manda un mensaje **fijo**
mediante el `NotificationSender` existente.

El endpoint solo funciona con el `Origin` exacto permitido, se encuentra
**deshabilitado por defecto** y permite como máximo una prueba por minuto y
suscripción en una instancia. En instalaciones con múltiples instancias se debe
usar rate limiting compartido en la capa de entrada o deshabilitar esta
funcionalidad. Es una herramienta de diagnóstico, **no una API pública de envío**.

El resultado `202 Accepted` significa que el envío real se encoló; la
aceptación del proveedor y la aparición en el navegador se revisan en los
logs y en el dispositivo.

## 9. Ruta abreviada y resolución de errores

Spring MVC no resuelve automáticamente `/push-test/` como `index.html` dentro
 de un subdirectorio estático. `PushTestPageController` redirige tanto
`/push-test` como `/push-test/` a `/push-test/index.html` mediante HTTP 302.
Si el recurso no existe en el JAR desplegado, responde HTTP 404 (no 500).
Para verificar el artefacto:

```bash
jar tf target/*.jar | grep 'BOOT-INF/classes/static/push-test/'
```

Deben encontrarse `index.html` y `sw.js`. Si no aparecen, despliega la rama
que contiene el PR #5, vuelve a construir y recrea el contenedor.

## 10. Diagnóstico HTTP 403 del proveedor Push

La biblioteca `nl.martijndwars:web-push:5.1.2` tiene un problema documentado
con el relleno Base64URL en `Crypto-Key` que Chrome/FCM puede rechazar con HTTP 403:
https://github.com/web-push-libs/webpush-java/issues/216.

`VapidHeaderNormalizingPushService` conserva la implementación de cifrado y firma del
proveedor, pero elimina el relleno incorrecto de la cabecera antes del envío.
`WebPushSenderAdapter` usa explícitamente `Encoding.AES128GCM` (el método
`send(notification)` de esa versión usa por defecto el antiguo AESGCM).

Cuando un proveedor responde 4xx/5xx, el log incluye el **host**, HTTP status
y hasta 300 caracteres de su mensaje de error, sin registrar URL de suscripción,
claves, JWT ni contenido enviado.

Si persiste HTTP 403 y el proveedor informa que la clave VAPID no coincide,
verifica que el par `WEB_PUSH_VAPID_PUBLIC_KEY` y
`WEB_PUSH_VAPID_PRIVATE_KEY` no haya cambiado y vuelve a suscribir el navegador
después de mantener el mismo par en el servidor. La página de pruebas compara
su VAPID pública con la usada por la suscripción al pulsar activar.

## 11. Dispositivo lógico y múltiples suscripciones

Cada documento de `push_subscriptions` es **una suscripción Web Push**.
No existe una restricción de un registro por dispositivo.
El `subscriberKey` conserva su algoritmo y contrato anterior (`appId + endpoint`),
de modo que las suscripciones existentes permanecen válidas.

`POST /api/push/subscriptions` acepta metadatos opcionales:
```json
{
  "appId": "zamvel-academy",
  "endpoint": "https://fcm.googleapis.com/fcm/send/...",
  "keys": {"p256dh": "...", "auth": "..."},
  "device": {
    "deviceId": "device-provided-by-trusted-app",
    "installationId": "inst_browser_1",
    "name": "Teléfono principal",
    "alias": "Mi celular",
    "type": "MOBILE",
    "platform": "Android",
    "browser": "Chrome"
  },
  "client": {
    "origin": "https://academy.example.com",
    "appVersion": "1.3.0",
    "tags": ["personal"]
  },
  "externalUserId": "user-123"
}
```

`deviceId` solo permite asociar suscripciones cuando **el backend confiable**
lo suministra; no debe generarse a partir de fingerprinting, IMEI o identificadores
ocultos. `installationId` identifica una instalación/origen y no implica que
dos orígenes sean el mismo dispositivo físico. `origin` es un metadato
declarado por el cliente, no una prueba criptográfica de procedencia.

Ejemplo: un Pixel puede tener tres entradas independientes con el mismo
`deviceId` declarado, pero distintos `appId`, `client.origin`, `endpoint`
y `subscriberKey`. Un mismo `appId` también puede tener suscripciones
de distintos orígenes.

Consultas administrativas protegidas con `X-Notification-Key`:
```http
GET /api/push/subscriptions?appId=zamvel-academy&deviceId=dev_123&page=0&size=20
GET /api/push/subscriptions?appId=zamvel-academy&externalUserId=user-123
GET /api/push/subscriptions?appId=zamvel-academy&origin=https%3A%2F%2Facademy.example.com
GET /api/push/subscriptions/{subscriberKey}
```

Las respuestas de consulta contienen metadatos y salud de entrega, pero
**nunca** `endpoint`, `p256dh` ni `auth`. La búsqueda exige `appId`,
máximo 100 registros por página y la clave administrativa del servidor.
Los contadores y fechas describen la aceptación por el proveedor o fallas de
entrega; no garantizan que el navegador mostró el aviso.
Los clientes previos pueden registrar usando solo `appId`, `endpoint` y
`keys`; los documentos anteriores se leen con metadatos vacíos.

En esta primera versión la lista y los contadores de entrega no incluyen
autenticación independiente por aplicación. El servidor confiable es el
único autorizado para usarlos. Las marcas de actividad son útiles para
diagnóstico, y no indican presencia física ni actividad en tiempo real.
