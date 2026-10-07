package mx.london18.cctv.domain.model.presence;

import lombok.Getter;

public enum PresenceType {

    RADAR_ENTER("Radar Enter"), RADAR_EXIT("Radar Exit"), WIFI_CONNECTED(
            "WiFi Connected"), WIFI_DISCONNECTED("WiFi Disconnected"), UNKNOWN("Unknown");

    @Getter
    private String description;

    PresenceType(String description) {
        this.description = description;
    }

    public static PresenceType fromDescription(String description) {
        for (PresenceType type : PresenceType.values()) {
            if (type.getDescription().equals(description)) {
                return type;
            }
        }
        return UNKNOWN;
    }

}
