package mx.london18.cctv.adapters.out.persistence.mongo.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.out.persistence.mongo.document.PresenceDocument;
import mx.london18.cctv.domain.model.presence.Presence;
import mx.london18.cctv.domain.model.presence.PresenceType;

@Component
public class PresenceMongoMapper {


    public PresenceDocument toDocument(Presence presence) {
        return new PresenceDocument(null, presence.person(), presence.type().getDescription(),
                presence.occurredAt(), presence.source());
    }

    public Presence toDomain(PresenceDocument document) {
        return new Presence(document.person(), document.source(),
                PresenceType.fromDescription(document.presenceType()), document.occurredAt());
    }

}
