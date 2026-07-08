package mx.london18.cctv.adapters.out.persistence.mongo.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import mx.london18.cctv.adapters.out.persistence.mongo.document.CameraDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.mapper.CameraMongoMapper;
import mx.london18.cctv.adapters.out.persistence.mongo.repository.CameraMongoRepository;
import mx.london18.cctv.application.camera.ports.out.CameraRepositoryPort;
import mx.london18.cctv.domain.model.Camera;

@RequiredArgsConstructor
@Component
public class CameraPersistenceAdapter implements CameraRepositoryPort {

    private final CameraMongoRepository cameraMongoRepository;
    private final CameraMongoMapper cameraMongoMapper;

    @Override
    public Camera save(Camera camera) {
        CameraDocument document = cameraMongoMapper.toDocument(camera);
        CameraDocument savedDocument = cameraMongoRepository.save(document);
        return cameraMongoMapper.toDomain(savedDocument);
    }

    @Override
    public Optional<Camera> findByCode(String code) {
        return cameraMongoRepository.findByCode(code).map(cameraMongoMapper::toDomain);
    }

}
