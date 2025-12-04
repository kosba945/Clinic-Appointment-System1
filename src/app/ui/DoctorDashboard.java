package app.ui;

import app.models.*;
import app.security.SessionManager;
import app.services.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DoctorDashboard extends JFrame {
    private Doctor doctor;
    private AppointmentService appointmentService;
    private SpecialtyService specialtyService;

    public DoctorDashboard(Doctor doctor) {
        this.doctor = doctor;
        this.appointmentService = AppointmentService.getInstance();
        this.specialtyService = SpecialtyService.getInstance();

        setTitle("Doctor Dashboard - Dr. " + doctor.getName());
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabbedPane = new JTabbedPane();

        // Schedule Management Tab
        tabbedPane.addTab("My Schedule", createSchedulePanel());

        // Appointments Tab
        tabbedPane.addTab("My Appointments", createAppointmentsPanel());

        // Profile Settings Tab
        tabbedPane.addTab("Profile Settings", createProfilePanel());

        add(tabbedPane);

        // Logout button
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            SessionManager.getInstance().logout();
            new LoginForm().setVisible(true);
            dispose();
        });
        topPanel.add(logoutBtn);
        add(topPanel, BorderLayout.NORTH);
    }

    private JPanel createSchedulePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));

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
        formPanel.add(new JLabel("Available Days:"));
        JPanel daysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        String[] days = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"};
        JCheckBox[] dayBoxes = new JCheckBox[days.length];
        for (int i = 0; i < days.length; i++) {
            dayBoxes[i] = new JCheckBox(days[i]);
            if (doctor.getAvailableDays().contains(days[i])) {
                dayBoxes[i].setSelected(true);
            }
            daysPanel.add(dayBoxes[i]);
        }
        formPanel.add(daysPanel);

        // Save button
        JButton saveBtn = new JButton("Save Schedule");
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

                DoctorService.getInstance().updateDoctorSpecialty(doctor, specialty);
                DoctorService.getInstance().updateDoctorSchedule(doctor, startTime, endTime, selectedDays);
                DoctorService.getInstance().updateConsultationFee(doctor, fee);

                JOptionPane.showMessageDialog(this, "Schedule updated successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input! Please check your entries.");
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveBtn);

        panel.add(formPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createAppointmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columns = {"ID", "Patient", "Date/Time", "Status", "Fee"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        updateAppointmentsTable(model);

        // Action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshBtn = new JButton("Refresh");
        JButton confirmBtn = new JButton("Confirm");
        JButton cancelBtn = new JButton("Cancel");
        JButton rescheduleBtn = new JButton("Reschedule");

        refreshBtn.addActionListener(e -> updateAppointmentsTable(model));

        confirmBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int appointmentId = (Integer) model.getValueAt(row, 0);
                Appointment appointment = appointmentService.getAppointmentById(appointmentId);
                if (appointment != null) {
                    appointmentService.confirmAppointment(appointment);
                    updateAppointmentsTable(model);
                    JOptionPane.showMessageDialog(this, "Appointment confirmed!");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an appointment!");
            }
        });

        cancelBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int appointmentId = (Integer) model.getValueAt(row, 0);
                Appointment appointment = appointmentService.getAppointmentById(appointmentId);
                if (appointment != null) {
                    int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to cancel this appointment?",
                        "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        appointmentService.cancelAppointment(appointment);
                        updateAppointmentsTable(model);
                        JOptionPane.showMessageDialog(this, "Appointment cancelled!");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an appointment!");
            }
        });

        rescheduleBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int appointmentId = (Integer) model.getValueAt(row, 0);
                Appointment appointment = appointmentService.getAppointmentById(appointmentId);
                if (appointment != null) {
                    String newDateTime = JOptionPane.showInputDialog(this,
                        "Enter new date/time (YYYY-MM-DDTHH:MM):");
                    if (newDateTime != null && !newDateTime.isEmpty()) {
                        try {
                            LocalDateTime newDT = LocalDateTime.parse(newDateTime);
                            appointmentService.rescheduleAppointment(appointment, newDT);
                            updateAppointmentsTable(model);
                            JOptionPane.showMessageDialog(this, "Appointment rescheduled!");
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(this, "Invalid date/time format!");
                        }
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an appointment!");
            }
        });

        buttonPanel.add(refreshBtn);
        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);
        buttonPanel.add(rescheduleBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void updateAppointmentsTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Appointment> appointments = appointmentService.getDoctorAppointments(doctor);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Appointment apt : appointments) {
            model.addRow(new Object[]{
                apt.getId(),
                apt.getPatient().getName(),
                apt.getAppointmentDateTime().format(formatter),
                apt.getStatus(),
                "$" + apt.getConsultationFee()
            });
        }
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel infoPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        infoPanel.add(new JLabel("Name:"));
        infoPanel.add(new JLabel(doctor.getName()));
        infoPanel.add(new JLabel("Email:"));
        infoPanel.add(new JLabel(doctor.getEmail()));
        infoPanel.add(new JLabel("Role:"));
        infoPanel.add(new JLabel(doctor.getRole()));
        infoPanel.add(new JLabel("Specialty:"));
        infoPanel.add(new JLabel(doctor.getSpecialty() != null ? doctor.getSpecialty().getName() : "Not set"));

        panel.add(infoPanel, BorderLayout.CENTER);
        return panel;
    }
}

