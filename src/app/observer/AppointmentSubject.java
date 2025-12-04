package app.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Observer Pattern - Subject interface for managing observers
 */
public abstract class AppointmentSubject {
    private List<AppointmentObserver> observers = new ArrayList<>();

    public void attach(AppointmentObserver observer) {
        observers.add(observer);
    }

    public void detach(AppointmentObserver observer) {
        observers.remove(observer);
    }

    protected void notifyObservers(app.models.Appointment appointment, String event) {
        for (AppointmentObserver observer : observers) {
            observer.update(appointment, event);
        }
    }
}

