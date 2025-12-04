package app.observer;

import app.models.Appointment;

/**
 * Observer Pattern - Concrete observer for email notifications
 */
public class EmailNotificationObserver implements AppointmentObserver {
    @Override
    public void update(Appointment appointment, String event) {
        String message = "";
        switch (event) {
            case "BOOKED":
                message = String.format(
                    "Email Notification: Appointment #%d booked successfully!\n" +
                    "Patient: %s\nDoctor: %s\nDate: %s",
                    appointment.getId(),
                    appointment.getPatient().getName(),
                    appointment.getDoctor().getName(),
                    appointment.getAppointmentDateTime()
                );
                break;
            case "CONFIRMED":
                message = String.format(
                    "Email Notification: Appointment #%d has been confirmed!",
                    appointment.getId()
                );
                break;
            case "CANCELLED":
                message = String.format(
                    "Email Notification: Appointment #%d has been cancelled.",
                    appointment.getId()
                );
                break;
        }
        // In a real application, this would send an actual email
        System.out.println(message);
    }
}

