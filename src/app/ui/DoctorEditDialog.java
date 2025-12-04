package app.ui;

import app.models.Doctor;
import app.models.Specialty;
import app.services.DoctorService;
import app.services.SpecialtyService;
import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class DoctorEditDialog extends JDialog {
    private Doctor doctor;
    private DoctorService doctorService;
    private SpecialtyService specialtyService;

    public DoctorEditDialog(JFrame parent, Doctor doctor) {
        super(parent, "Edit Doctor", true);
        this.doctor = doctor;
        this.doctorService = DoctorService.getInstance();
        this.specialtyService = SpecialtyService.getInstance();

        setSize(500, 400);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));

        // Name (read-only)
        formPanel.add(new JLabel("Name:"));
        formPanel.add(new JLabel(doctor.getName()));

        // Email (read-only)
        formPanel.add(new JLabel("Email:"));
        formPanel.add(new JLabel(doctor.getEmail()));

        // Specialty
        formPanel.add(new JLabel("Specialty:"));
        JComboBox<Specialty> specialtyCombo = new JComboBox<>();
        specialtyService.getAllSpecialties().forEach(specialtyCombo::addItem);
        if (doctor.getSpecialty() != null) {
            specialtyCombo.setSelectedItem(doctor.getSpecialty());
        }
        formPanel.add(specialtyCombo);

        // Start Time
        formPanel.add(new JLabel("Start Time (HH:MM):"));
        JTextField startTimeField = new JTextField(doctor.getStartTime().toString());
        formPanel.add(startTimeField);

        // End Time
        formPanel.add(new JLabel("End Time (HH:MM):"));
        JTextField endTimeField = new JTextField(doctor.getEndTime().toString());
        formPanel.add(endTimeField);

        // Consultation Fee
        formPanel.add(new JLabel("Consultation Fee ($):"));
        JTextField feeField = new JTextField(String.valueOf(doctor.getConsultationFee()));
        formPanel.add(feeField);

        // Available Days
        JPanel daysPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        String[] days = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"};
        JCheckBox[] dayBoxes = new JCheckBox[days.length];
        for (int i = 0; i < days.length; i++) {
            dayBoxes[i] = new JCheckBox(days[i]);
            if (doctor.getAvailableDays().contains(days[i])) {
                dayBoxes[i].setSelected(true);
            }
            daysPanel.add(dayBoxes[i]);
        }

        JPanel daysContainer = new JPanel(new BorderLayout());
        daysContainer.add(new JLabel("Available Days:"), BorderLayout.NORTH);
        daysContainer.add(daysPanel, BorderLayout.CENTER);

        // Buttons
        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> {
            try {
                Specialty specialty = (Specialty) specialtyCombo.getSelectedItem();
                LocalTime startTime = LocalTime.parse(startTimeField.getText());
                LocalTime endTime = LocalTime.parse(endTimeField.getText());
                double fee = Double.parseDouble(feeField.getText());

                List<String> selectedDays = new ArrayList<>();
                for (JCheckBox box : dayBoxes) {
                    if (box.isSelected()) {
                        selectedDays.add(box.getText());
                    }
                }

                doctorService.updateDoctorSpecialty(doctor, specialty);
                doctorService.updateDoctorSchedule(doctor, startTime, endTime, selectedDays);
                doctorService.updateConsultationFee(doctor, fee);

                JOptionPane.showMessageDialog(this, "Doctor updated successfully!");
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input! Please check your entries.");
            }
        });

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(daysContainer, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        add(panel);
    }
}

