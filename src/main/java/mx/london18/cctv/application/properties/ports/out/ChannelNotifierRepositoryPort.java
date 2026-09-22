package mx.london18.cctv.application.properties.ports.out;

import java.util.List;
import java.util.Optional;
import mx.london18.cctv.domain.model.properties.ChannelNotifier;

public interface ChannelNotifierRepositoryPort {

    List<ChannelNotifier> findAll();

    Optional<ChannelNotifier> findById(String id);

    ChannelNotifier save(ChannelNotifier channelNotifier);

}
