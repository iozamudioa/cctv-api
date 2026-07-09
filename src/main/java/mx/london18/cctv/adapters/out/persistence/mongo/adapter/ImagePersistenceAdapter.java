package mx.london18.cctv.adapters.out.persistence.mongo.adapter;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.adapters.out.persistence.mongo.document.ImageDocument;
import mx.london18.cctv.adapters.out.persistence.mongo.mapper.ImageMongoMapper;
import mx.london18.cctv.adapters.out.persistence.mongo.repository.ImageMongoRepository;
import mx.london18.cctv.application.image.ports.out.ImageRepositoryPort;
import mx.london18.cctv.application.shared.PageResult;
import mx.london18.cctv.domain.model.Image;

@Component
@RequiredArgsConstructor
@Slf4j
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

    @Override
    public PageResult<Image> findByCameraId(String cameraId, LocalDate date, int page, int size) {

        Page<ImageDocument> result;

        Pageable pageable =
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, ImageDocument::createdAt));

        if (date == null) {
            result = imageMongoRepository.findByCameraIdOrderByCreatedAtDesc(cameraId,
                    PageRequest.of(page, size));
        } else {

            ZoneId zone = ZoneId.systemDefault();

            Instant from = date.atStartOfDay(zone).toInstant();
            Instant to = date.plusDays(1).atStartOfDay(zone).toInstant();
            result = imageMongoRepository.findEventsByCameraIdAndDate(cameraId, from, to, pageable);
        }

        return new PageResult<>(
                result.getContent().stream().map(imageMongoMapper::toDomain).toList(),
                result.getTotalElements(), result.getTotalPages(), result.getNumber(),
                result.getSize(), result.isFirst(), result.isLast(), result.hasNext(),
                result.hasPrevious());
    }

}
