package mx.london18.cctv.adapters.out.persistence.mongo.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.out.persistence.mongo.document.properties.ChannelNotifierDocument;
import mx.london18.cctv.domain.model.properties.ChannelNotifier;

@Component
public class ChannelNotifierMongoMapper {

    public ChannelNotifier toDomain(ChannelNotifierDocument document) {
        return new ChannelNotifier(document.id(), document.notificationType(), document.channel(),
                document.enabled(), document.schedule(), document.configuration(),
                document.payload());
    }

    public ChannelNotifierDocument toEntity(ChannelNotifier domain) {
        return new ChannelNotifierDocument(domain.id(), domain.notificationType(), domain.channel(),
                domain.enabled(), domain.schedule(), domain.configuration(), domain.payload());
    }

}
