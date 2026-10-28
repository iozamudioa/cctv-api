package mx.london18.cctv.domain.exception;

public class NotificationTemplateNotFoundException extends RuntimeException {

    public NotificationTemplateNotFoundException(String id) {
        super("Notification template not found: " + id);
    }
}
