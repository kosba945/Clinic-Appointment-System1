package app.services;

import app.models.Doctor;
import app.models.Specialty;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing doctors
 */
public class DoctorService {
    private static DoctorService instance;

    private DoctorService() {}

    public static DoctorService getInstance() {
        if (instance == null) {
            instance = new DoctorService();
        }
        return instance;
    }

    public List<Doctor> getAllDoctors() {
        return LoginService.getInstance().getUsers().stream()
            .filter(user -> user instanceof Doctor)
            .map(user -> (Doctor) user)
            .collect(Collectors.toList());
    }

    public Doctor getDoctorById(int id) {
        return getAllDoctors().stream()
            .filter(d -> d.getId() == id)
            .findFirst()
            .orElse(null);
    }

    public void updateDoctorSpecialty(Doctor doctor, Specialty specialty) {
        doctor.setSpecialty(specialty);
    }

    public void updateDoctorSchedule(Doctor doctor, LocalTime startTime, LocalTime endTime, List<String> days) {
        doctor.setStartTime(startTime);
        doctor.setEndTime(endTime);
        doctor.setAvailableDays(days);
    }

    public void updateConsultationFee(Doctor doctor, double fee) {
        doctor.setConsultationFee(fee);
    }

    public List<Doctor> getDoctorsBySpecialty(Specialty specialty) {
        return getAllDoctors().stream()
            .filter(d -> d.getSpecialty() != null && d.getSpecialty().getId() == specialty.getId())
            .collect(Collectors.toList());
    }
}

