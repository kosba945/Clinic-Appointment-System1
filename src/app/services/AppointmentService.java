package app.services;

import app.models.Appointment;
import app.models.Doctor;
import app.models.Patient;
import app.observer.AppointmentSubject;
import app.observer.EmailNotificationObserver;
import app.repository.AppointmentRepository;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for managing appointments
 * Implements Observer Pattern for notifications
 */
public class AppointmentService extends AppointmentSubject {
    private static AppointmentService instance;
    private AppointmentRepository repository;

    private AppointmentService() {
        repository = AppointmentRepository.getInstance();
        // Attach default observer
        attach(new EmailNotificationObserver());
    }

    public static AppointmentService getInstance() {
        if (instance == null) {
            instance = new AppointmentService();
        }
        return instance;
    }

    public Appointment bookAppointment(Patient patient, Doctor doctor, LocalDateTime dateTime) {
        // Check if slot is available
        if (!isSlotAvailable(doctor, dateTime)) {
            return null;
        }

        Appointment appointment = new Appointment(0, patient, doctor, dateTime, doctor.getConsultationFee());
        repository.save(appointment);
        
        // Get the saved appointment with proper ID (find the most recent one matching criteria)
        List<Appointment> allAppointments = repository.findAll();
        Appointment savedAppointment = allAppointments.stream()
            .filter(a -> a.getPatient().getId() == patient.getId() && 
                        a.getDoctor().getId() == doctor.getId() &&
                        a.getAppointmentDateTime().equals(dateTime))
            .max((a1, a2) -> Integer.compare(a1.getId(), a2.getId()))
            .orElse(null);
        
        if (savedAppointment != null) {
            doctor.addAppointment(savedAppointment);
            // Notify observers
            notifyObservers(savedAppointment, "BOOKED");
            return savedAppointment;
        }
        
        return null;
    }

    public boolean isSlotAvailable(Doctor doctor, LocalDateTime dateTime) {
        // Check if doctor has availability on this day
        String dayOfWeek = dateTime.getDayOfWeek().toString();
        if (!doctor.getAvailableDays().contains(dayOfWeek)) {
            return false;
        }

        // Check if time is within working hours
        LocalDateTime startOfDay = dateTime.toLocalDate().atTime(doctor.getStartTime());
        LocalDateTime endOfDay = dateTime.toLocalDate().atTime(doctor.getEndTime());
        if (dateTime.isBefore(startOfDay) || dateTime.isAfter(endOfDay)) {
            return false;
        }

        // Check for existing appointments at this time
        List<Appointment> existingAppointments = repository.findByDoctorId(doctor.getId());
        for (Appointment apt : existingAppointments) {
            if (apt.getAppointmentDateTime().equals(dateTime) && 
                !apt.getStatus().equals("CANCELLED")) {
                return false;
            }
        }

        return true;
    }

    public List<Appointment> getPatientAppointments(Patient patient) {
        return repository.findByPatientId(patient.getId());
    }

    public List<Appointment> getDoctorAppointments(Doctor doctor) {
        return repository.findByDoctorId(doctor.getId());
    }

    public List<Appointment> getAllAppointments() {
        return repository.findAll();
    }

    public void confirmAppointment(Appointment appointment) {
        appointment.setStatus("CONFIRMED");
        repository.update(appointment);
        notifyObservers(appointment, "CONFIRMED");
    }

    public void cancelAppointment(Appointment appointment) {
        appointment.setStatus("CANCELLED");
        repository.update(appointment);
        notifyObservers(appointment, "CANCELLED");
    }

    public void rescheduleAppointment(Appointment appointment, LocalDateTime newDateTime) {
        Doctor doctor = appointment.getDoctor();
        if (isSlotAvailable(doctor, newDateTime)) {
            appointment.setAppointmentDateTime(newDateTime);
            repository.update(appointment);
            notifyObservers(appointment, "RESCHEDULED");
        }
    }

    public Appointment getAppointmentById(int id) {
        return repository.findById(id);
    }
}

