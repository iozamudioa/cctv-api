package mx.london18.cctv.application.properties.ports.out;

import java.util.List;
import mx.london18.cctv.domain.model.properties.ChannelNotifier;

public interface ChannelNotifierRepositoryPort {

    List<ChannelNotifier> findAll();

}
