package app.observer;

import app.models.Appointment;

/**
 * Observer Pattern - Interface for appointment observers
 */
public interface AppointmentObserver {
    void update(Appointment appointment, String event);
}

