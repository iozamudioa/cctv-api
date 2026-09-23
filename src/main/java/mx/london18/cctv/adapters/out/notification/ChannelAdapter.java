package mx.london18.cctv.adapters.out.notification;

import mx.london18.cctv.application.notification.model.Delivery;

public interface ChannelAdapter {

    String type();

    void publish(Delivery delivery);

}
