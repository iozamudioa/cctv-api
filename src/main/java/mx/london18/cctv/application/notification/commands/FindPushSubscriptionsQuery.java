package mx.london18.cctv.application.notification.commands;

public record FindPushSubscriptionsQuery(
        String appId,
        String deviceId,
        String externalUserId,
        String origin,
        Boolean active,
        int page,
        int size) {
}
