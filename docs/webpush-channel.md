# Beacon Web Push channel

Web Push delivers notifications to browser subscriptions using VAPID and the existing
`NotificationTarget(integrationId, destination, options)` contract.

## Configuration

Add to Beacon container environment (never commit private keys):

```env
WEB_PUSH_VAPID_PUBLIC_KEY=...
WEB_PUSH_VAPID_PRIVATE_KEY=...
WEB_PUSH_VAPID_SUBJECT=mailto:admin@example.com
WEB_PUSH_ALLOWED_HOSTS=fcm.googleapis.com,updates.push.services.mozilla.com,web.push.apple.com
NOTIFICATION_SENDER_API_KEY=...
```

Generate **one persistent P-256 VAPID key pair**, for example using the
[`web-push` CLI](https://github.com/web-push-libs/web-push):
`npx web-push generate-vapid-keys --json`.
Keep the private key secret and the same across restarts; otherwise
existing subscriptions need to be recreated. Configure allowlisted HTTPS
push-service hosts as needed; no arbitrary outgoing push URLs are allowed.

Configure a channel in database `cctv` (existing dynamic registry):

```javascript
db.config_integrations.updateOne(
  { _id: "zamvel-webpush" },
  { $set: { channel: "webpush", configuration: { appId: "zamvel-academy" } } },
  { upsert: true }
)
```

The integration registry picks this up on its normal refresh cycle.

## Registration (server-to-server)

The VAPID public key is accessible without credentials:

```http
GET /api/push/vapid-public-key
```

```json
{ "publicKey": "B..." }
```

The browser uses this value as `PushManager.subscribe({userVisibleOnly:true,
applicationServerKey: ...})`, and its backend registers the returned subscription.

**Never expose `NOTIFICATION_SENDER_API_KEY` in browser JavaScript.** In this
initial version, registration and revocation use the existing shared server-side
`X-Notification-Key` credential; a trusted backend must proxy authorized
subscriptions. Beacon itself does not yet implement per-client authentication.

```http
POST /api/push/subscriptions
X-Notification-Key: <server-side-key>
Content-Type: application/json
```

```json
{
  "appId": "zamvel-academy",
  "endpoint": "https://fcm.googleapis.com/fcm/send/...",
  "keys": {
    "p256dh": "<browser-subscription-p256dh>",
    "auth": "<browser-subscription-auth>"
  }
}
```

Response `201 Created`:

```json
{ "subscriberKey": "sub_..." }
```

Identical `appId + endpoint` yields the same `subscriberKey`; a new browser
endpoint yields a new key. Store the returned subscriberKey in the application
backend. Mongo collection: `push_subscriptions`.

To deactivate (authorized server-to-server):

```http
DELETE /api/push/subscriptions/sub_...
X-Notification-Key: <server-side-key>
```

Returns `204 No Content`.

## Sending

```http
POST /api/notifications/send
X-Notification-Key: <server-side-key>
Content-Type: application/json
```

```json
{
  "id": "task-completed-123",
  "source": "zamvel-academy",
  "title": "¡Gaby terminó Matemáticas!",
  "message": "La tarea fue marcada como completada.",
  "targets": [
    {
      "integrationId": "zamvel-webpush",
      "destination": "sub_...",
      "options": { "url": "/tareas/123", "ttl": 300 }
    }
  ]
}
```

`options.url` and `options.icon` must be same-origin relative paths,
`options.ttl` is optional and limited to 0–86400 seconds. The push body
is encrypted JSON with `title`, `message`, `url`, optionally `icon`.
The browser's **Service Worker** must show a notification on the `push`
event and handle `notificationclick` (not implemented in this repository).

A subscription can only be delivered via an integration whose `appId`
matches the subscription. Expired subscriptions (push service 404/410)
are marked inactive. HTTP 202 means queued, not displayed on a device.

## Limitations

- First version of the backend only; SPA worker and subscriptions will be integrated separately.
- Registration uses one shared server-side key, not per-app credentials or user sessions.
- No push scheduling, groups, WebSocket behavior changes, or Firebase dependency.
- Currently no new unit tests; compile and smoke-test with a real subscription before release.
- Some mobile browsers restrict push to installed web apps, notably iOS.
