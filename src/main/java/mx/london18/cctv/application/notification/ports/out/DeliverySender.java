package mx.london18.cctv.application.notification.ports.out;

import mx.london18.cctv.application.notification.model.Delivery;

public interface DeliverySender {

    void send(Delivery delivery);

}
