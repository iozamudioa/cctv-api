package mx.london18.cctv.application.flight.event;

import mx.london18.cctv.application.flight.view.FlightView;
import mx.london18.cctv.application.notification.model.NotificationEvent;

public record FlightRegisteredEvent(FlightView flightView) implements NotificationEvent {

}
