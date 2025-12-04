package app.services;

import app.models.Specialty;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for managing specialties
 */
public class SpecialtyService {
    private static SpecialtyService instance;
    private List<Specialty> specialties;
    private int nextId = 1;

    private SpecialtyService() {
        specialties = new ArrayList<>();
        // Initialize with default specialties
        specialties.add(new Specialty(nextId++, "General Medicine", "General health consultations"));
        specialties.add(new Specialty(nextId++, "Cardiology", "Heart and cardiovascular system"));
        specialties.add(new Specialty(nextId++, "Dermatology", "Skin conditions and treatments"));
        specialties.add(new Specialty(nextId++, "Pediatrics", "Child healthcare"));
        specialties.add(new Specialty(nextId++, "Orthopedics", "Bones and joints"));
    }

    public static SpecialtyService getInstance() {
        if (instance == null) {
            instance = new SpecialtyService();
        }
        return instance;
    }

    public List<Specialty> getAllSpecialties() {
        return new ArrayList<>(specialties);
    }

    public Specialty getSpecialtyById(int id) {
        return specialties.stream()
            .filter(s -> s.getId() == id)
            .findFirst()
            .orElse(null);
    }

    public void addSpecialty(String name, String description) {
        specialties.add(new Specialty(nextId++, name, description));
    }

    public void removeSpecialty(int id) {
        specialties.removeIf(s -> s.getId() == id);
    }
}

