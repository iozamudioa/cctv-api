package mx.london18.cctv.application.notification.model;

/**
 * Optional, client-declared information about an installation's device.
 * deviceId correlates subscriptions only if an authorized application supplies
 * the same identifier; Web Push does not expose a physical device identity.
 */
public record DeviceMetadata(
        String deviceId,
        String installationId,
        String name,
        String alias,
        String type,
        String manufacturer,
        String model,
        String platform,
        String platformVersion,
        String browser,
        String browserVersion) {
}
