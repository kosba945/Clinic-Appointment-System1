package app.models;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Doctor extends User {
    private Specialty specialty;
    private LocalTime startTime;
    private LocalTime endTime;
    private List<String> availableDays; // MONDAY, TUESDAY, etc.
    private double consultationFee;
    private List<Appointment> appointments;

    public Doctor(int id, String name, String email, String password) {
        super(id, name, email, password, "DOCTOR");
        this.availableDays = new ArrayList<>();
        // Set default available days (Monday to Friday)
        this.availableDays.add("MONDAY");
        this.availableDays.add("TUESDAY");
        this.availableDays.add("WEDNESDAY");
        this.availableDays.add("THURSDAY");
        this.availableDays.add("FRIDAY");
        this.appointments = new ArrayList<>();
        this.startTime = LocalTime.of(9, 0);
        this.endTime = LocalTime.of(17, 0);
        this.consultationFee = 100.0;
    }

    public Specialty getSpecialty() {
        return specialty;
    }

    public void setSpecialty(Specialty specialty) {
        this.specialty = specialty;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public List<String> getAvailableDays() {
        return availableDays;
    }

    public void setAvailableDays(List<String> availableDays) {
        this.availableDays = availableDays;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public void addAppointment(Appointment appointment) {
        this.appointments.add(appointment);
    }

    public void removeAppointment(Appointment appointment) {
        this.appointments.remove(appointment);
    }

    @Override
    public void openDashboard() {
        System.out.println("Opening Doctor Dashboard...");
    }
}

