package app.repository;

import app.models.Appointment;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Repository Pattern - Concrete implementation for Appointment
 */
public class AppointmentRepository implements Repository<Appointment> {
    private static AppointmentRepository instance;
    private List<Appointment> appointments;
    private int nextId = 1;

    private AppointmentRepository() {
        appointments = new ArrayList<>();
    }

    public static AppointmentRepository getInstance() {
        if (instance == null) {
            instance = new AppointmentRepository();
        }
        return instance;
    }

    @Override
    public void save(Appointment appointment) {
        if (appointment.getId() == 0 || appointment.getId() >= nextId) {
            // Create new appointment with auto-increment ID
            Appointment newAppointment = new Appointment(
                nextId,
                appointment.getPatient(),
                appointment.getDoctor(),
                appointment.getAppointmentDateTime(),
                appointment.getConsultationFee()
            );
            newAppointment.setStatus(appointment.getStatus());
            newAppointment.setNotes(appointment.getNotes());
            appointments.add(newAppointment);
            nextId++;
        } else {
            // Check if appointment already exists
            boolean exists = appointments.stream().anyMatch(a -> a.getId() == appointment.getId());
            if (!exists) {
                appointments.add(appointment);
            }
        }
    }

    @Override
    public Appointment findById(int id) {
        return appointments.stream()
            .filter(a -> a.getId() == id)
            .findFirst()
            .orElse(null);
    }

    @Override
    public List<Appointment> findAll() {
        return new ArrayList<>(appointments);
    }

    @Override
    public void delete(int id) {
        appointments.removeIf(a -> a.getId() == id);
    }

    @Override
    public void update(Appointment appointment) {
        for (int i = 0; i < appointments.size(); i++) {
            if (appointments.get(i).getId() == appointment.getId()) {
                appointments.set(i, appointment);
                return;
            }
        }
    }

    public List<Appointment> findByPatientId(int patientId) {
        return appointments.stream()
            .filter(a -> a.getPatient().getId() == patientId)
            .collect(Collectors.toList());
    }

    public List<Appointment> findByDoctorId(int doctorId) {
        return appointments.stream()
            .filter(a -> a.getDoctor().getId() == doctorId)
            .collect(Collectors.toList());
    }
}

