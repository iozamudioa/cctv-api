package mx.london18.cctv.application.properties.ports.in;

import java.util.List;
import mx.london18.cctv.domain.model.properties.ChannelNotifier;

public interface GetNotifiersUseCase {

    List<ChannelNotifier> findAll();

}
