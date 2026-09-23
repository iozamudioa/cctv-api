package mx.london18.cctv.adapters.out.persistence.mongo.mapper;

import org.springframework.stereotype.Component;
import mx.london18.cctv.adapters.out.persistence.mongo.document.properties.IntegrationDocument;
import mx.london18.cctv.domain.model.configuration.Integration;

@Component
public class IntegrationMongoMapper {

    public Integration toDomain(IntegrationDocument document) {
        return new Integration(document.id(), document.channel(), document.configuration());
    }

    public IntegrationDocument toEntity(Integration domain) {
        return new IntegrationDocument(domain.id(), domain.channel(), domain.configuration());
    }

}
