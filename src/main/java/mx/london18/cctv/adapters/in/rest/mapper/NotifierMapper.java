package mx.london18.cctv.adapters.in.rest.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.in.rest.request.SaveNotifierRequest;
import mx.london18.cctv.adapters.in.rest.response.NotifierResponse;
import mx.london18.cctv.application.properties.commands.SaveNotifierCommand;
import mx.london18.cctv.domain.model.configuration.Notifier;

@Component
public class NotifierMapper {

    public SaveNotifierCommand toCommand(String id, SaveNotifierRequest request) {
        return new SaveNotifierCommand(id, request.notificationType(), request.enabled(),
                request.schedule(), request.integrationId(), request.deliveryTemplate());
    }

    public NotifierResponse toResponse(Notifier notifier) {
        return new NotifierResponse(notifier.id(), notifier.notificationType(), notifier.enabled(),
                notifier.schedule(), notifier.integrationId(), notifier.deliveryTemplate());
    }

}
