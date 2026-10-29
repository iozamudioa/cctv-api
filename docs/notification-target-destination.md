# Generic NotificationTarget: destination and options

The direct Sender accepts one channel-agnostic target contract:

```json
{
  "integrationId": "beacon-gmail",
  "destination": "recipient@example.com",
  "options": {
    "cc": ["copy@example.com"],
    "bcc": ["blind@example.com"],
    "html": false
  }
}
```

`integrationId` resolves a configured integration in MongoDB; `destination` identifies the recipient, and `options` contains per-delivery settings. Both are kept separate from `Integration.configuration`, so request-supplied options cannot overwrite SMTP credentials, host, username, or sender identity. `options` is optional (defaults to empty).

## SMTP

Send a plain message with the existing endpoint:

```http
POST /api/notifications/send
Content-Type: application/json
X-Notification-Key: <sender-api-key>
```

```json
{
  "id": "beacon-email-001",
  "source": "beacon",
  "title": "Prueba SMTP",
  "message": "El cartero sigue funcionando",
  "targets": [
    {
      "integrationId": "beacon-gmail",
      "destination": "recipient@example.com",
      "options": { "cc": ["copy@example.com"] }
    }
  ]
}
```

The `EmailNotificationChannel` maps `destination` to the primary To address and `options.cc`, `options.bcc`, and `options.html` to delivery-specific email parameters. The sender address, display name, and SMTP transport settings remain in `config_integrations`. Native SpEL `templateId` remains unchanged.

## Other channels and backward compatibility

For WebSocket, `destination` may be a topic such as `/topic/default`, and it is still subject to the integration's configured topic/prefix authorization.

HTTP, Telegram via Home Assistant, and Alexa via Home Assistant may omit `destination`; the delivery body and configured URL are unchanged.

Existing **event-driven** `NotifierDispatcher` deliveries retain their 4-argument `Delivery` constructor. Their configuration/payload-based recipient resolution remains supported in Email and WebSocket.

**Breaking request contract:** direct Sender JSON using `recipient: { "email": "..." }` must migrate to `destination: "..."`. Unknown `recipient` fields are not mapped to the new target and email deliveries without `destination` return HTTP 400. No new test cases were added; the existing service test was only updated for the changed Java record signature.

`202 Accepted` still means queued, not delivered. Spring MVC Mono and SMTP delivery remain as before.
