package mx.london18.cctv.application.notification.commands;

public record RegisterPushSubscriptionCommand(
        String appId,
        String endpoint,
        String p256dh,
        String auth) {
}

