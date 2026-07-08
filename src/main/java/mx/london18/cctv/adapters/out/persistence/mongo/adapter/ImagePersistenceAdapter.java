package mx.london18.cctv.adapters.out.persistence.mongo.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.out.persistence.mongo.mapper.ImageMongoMapper;
import mx.london18.cctv.adapters.out.persistence.mongo.repository.ImageMongoRepository;
import mx.london18.cctv.application.image.ports.out.ImageRepositoryPort;
import mx.london18.cctv.domain.model.Image;

@Component
@RequiredArgsConstructor
public class ImagePersistenceAdapter implements ImageRepositoryPort {

    private final ImageMongoRepository imageMongoRepository;
    private final ImageMongoMapper imageMongoMapper;

    @Override
    public Image save(Image image) {
        return imageMongoMapper
                .toDomain(imageMongoRepository.save(imageMongoMapper.toDocument(image)));
    }

    @Override
    public Optional<Image> findById(String id) {
        return imageMongoRepository.findById(id).map(imageMongoMapper::toDomain);
    }

    @Override
    public Optional<Image> findLatestByCameraId(String cameraId) {
        return imageMongoRepository.findFirstByCameraIdOrderByCreatedAtDesc(cameraId)
                .map(imageMongoMapper::toDomain);
    }

}
