# Reactive Notification Sender over Spring MVC

The POST /api/notifications/send endpoint now returns Mono<ResponseEntity<Void>>.

Spring MVC supports asynchronous reactive return values through ReactiveAdapterRegistry. This is still a Servlet application, NOT a migration to WebFlux or Netty.

Request -> API key and JSON validation -> lazy Mono -> boundedElastic -> blocking SendNotificationUseCase.send() -> existing DeliveryDispatcher -> asynchronous ChannelAdapter -> 202 Accepted after enqueue.

Existing blocking MongoDB template retrieval is offloaded from the servlet request thread. Existing SMTP sends remain on the notificationExecutor; this does not make JavaMailSender or MongoDB nonblocking.

Keep existing headers (X-Notification-Key), payload schema, response codes and templateId / plain modes. Errors thrown during the deferred execution are propagated to Spring MVC exception handling.

Do not manually call subscribe(), block(), or migrate the main application's web starter.

202 Accepted means deliveries were queued, not that the SMTP provider delivered the email.

No new tests were added.

Smoke check: POST a valid plain notification and a SpEL template notification; check 202, real delivery, and 400 for unknown integration / 404 for missing template.
