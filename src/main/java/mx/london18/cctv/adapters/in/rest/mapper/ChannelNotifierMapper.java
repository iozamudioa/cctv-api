package mx.london18.cctv.adapters.in.rest.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.in.rest.request.SaveChannelNotifierRequest;
import mx.london18.cctv.adapters.in.rest.response.ChannelNotifierResponse;
import mx.london18.cctv.application.properties.commands.SaveChannelNotifierCommand;
import mx.london18.cctv.domain.model.properties.ChannelNotifier;

@Component
public class ChannelNotifierMapper {

    public SaveChannelNotifierCommand toCommand(String id, SaveChannelNotifierRequest request) {
        return new SaveChannelNotifierCommand(id, request.notificationType(), request.channel(),
                request.enabled(), request.schedule(), request.configuration(), request.payload());
    }

    public ChannelNotifierResponse toResponse(ChannelNotifier notifier) {
        return new ChannelNotifierResponse(notifier.id(), notifier.notificationType(),
                notifier.channel(), notifier.enabled(), notifier.schedule(),
                notifier.configuration(), notifier.payload());
    }

}
