package app.ui;

import app.models.*;
import app.security.SessionManager;
import app.services.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdminDashboard extends JFrame {
    private Admin admin;
    private AppointmentService appointmentService;
    private DoctorService doctorService;
    private SpecialtyService specialtyService;
    private PaymentService paymentService;

    public AdminDashboard(Admin admin) {
        this.admin = admin;
        this.appointmentService = AppointmentService.getInstance();
        this.doctorService = DoctorService.getInstance();
        this.specialtyService = SpecialtyService.getInstance();
        this.paymentService = PaymentService.getInstance();

        setTitle("Admin Dashboard - " + admin.getName());
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabbedPane = new JTabbedPane();

        // Doctor Management Tab
        tabbedPane.addTab("Doctor Management", createDoctorManagementPanel());

        // Appointment Management Tab
        tabbedPane.addTab("Appointment Management", createAppointmentManagementPanel());

        // Specialty Management Tab
        tabbedPane.addTab("Specialty Management", createSpecialtyManagementPanel());

        // Payments Overview Tab
        tabbedPane.addTab("Payments Overview", createPaymentsPanel());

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

    private JPanel createDoctorManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Table for doctors
        String[] columns = {"ID", "Name", "Email", "Specialty", "Start Time", "End Time", "Fee"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        updateDoctorsTable(model);

        // Action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshBtn = new JButton("Refresh");
        JButton editBtn = new JButton("Edit Doctor");
        JButton viewScheduleBtn = new JButton("View Schedule");

        refreshBtn.addActionListener(e -> updateDoctorsTable(model));

        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int doctorId = (Integer) model.getValueAt(row, 0);
                Doctor doctor = doctorService.getDoctorById(doctorId);
                if (doctor != null) {
                    new DoctorEditDialog(this, doctor).setVisible(true);
                    updateDoctorsTable(model);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a doctor!");
            }
        });

        viewScheduleBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int doctorId = (Integer) model.getValueAt(row, 0);
                Doctor doctor = doctorService.getDoctorById(doctorId);
                if (doctor != null) {
                    showDoctorSchedule(doctor);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a doctor!");
            }
        });

        buttonPanel.add(refreshBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(viewScheduleBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void updateDoctorsTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Doctor> doctors = doctorService.getAllDoctors();
        for (Doctor doctor : doctors) {
            model.addRow(new Object[]{
                doctor.getId(),
                doctor.getName(),
                doctor.getEmail(),
                doctor.getSpecialty() != null ? doctor.getSpecialty().getName() : "Not set",
                doctor.getStartTime().toString(),
                doctor.getEndTime().toString(),
                "$" + doctor.getConsultationFee()
            });
        }
    }

    private void showDoctorSchedule(Doctor doctor) {
        JDialog dialog = new JDialog(this, "Schedule for Dr. " + doctor.getName(), true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        StringBuilder schedule = new StringBuilder();
        schedule.append("Available Days:\n");
        for (String day : doctor.getAvailableDays()) {
            schedule.append("- ").append(day).append("\n");
        }
        schedule.append("\nWorking Hours: ").append(doctor.getStartTime())
                .append(" - ").append(doctor.getEndTime());

        JTextArea textArea = new JTextArea(schedule.toString());
        textArea.setEditable(false);
        panel.add(new JScrollPane(textArea), BorderLayout.CENTER);

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel btnPanel = new JPanel();
        btnPanel.add(closeBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private JPanel createAppointmentManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columns = {"ID", "Patient", "Doctor", "Date/Time", "Status", "Fee"};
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

        buttonPanel.add(refreshBtn);
        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void updateAppointmentsTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Appointment> appointments = appointmentService.getAllAppointments();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Appointment apt : appointments) {
            model.addRow(new Object[]{
                apt.getId(),
                apt.getPatient().getName(),
                apt.getDoctor().getName(),
                apt.getAppointmentDateTime().format(formatter),
                apt.getStatus(),
                "$" + apt.getConsultationFee()
            });
        }
    }

    private JPanel createSpecialtyManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Table for specialties
        String[] columns = {"ID", "Name", "Description"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        updateSpecialtiesTable(model);

        // Add specialty form
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.add(new JLabel("Name:"));
        JTextField nameField = new JTextField();
        formPanel.add(nameField);
        formPanel.add(new JLabel("Description:"));
        JTextField descField = new JTextField();
        formPanel.add(descField);

        JButton addBtn = new JButton("Add Specialty");
        addBtn.addActionListener(e -> {
            String name = nameField.getText();
            String desc = descField.getText();
            if (!name.isEmpty()) {
                specialtyService.addSpecialty(name, desc);
                updateSpecialtiesTable(model);
                nameField.setText("");
                descField.setText("");
                JOptionPane.showMessageDialog(this, "Specialty added!");
            } else {
                JOptionPane.showMessageDialog(this, "Please enter a name!");
            }
        });
        formPanel.add(addBtn);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> updateSpecialtiesTable(model));
        formPanel.add(refreshBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(formPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void updateSpecialtiesTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Specialty> specialties = specialtyService.getAllSpecialties();
        for (Specialty spec : specialties) {
            model.addRow(new Object[]{
                spec.getId(),
                spec.getName(),
                spec.getDescription()
            });
        }
    }

    private JPanel createPaymentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columns = {"Payment ID", "Appointment ID", "Patient", "Doctor", "Amount", "Method", "Status", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        // Load all payments
        List<Payment> payments = paymentService.getAllPayments();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        double totalRevenue = 0;
        for (Payment payment : payments) {
            Appointment apt = payment.getAppointment();
            model.addRow(new Object[]{
                payment.getId(),
                apt.getId(),
                apt.getPatient().getName(),
                apt.getDoctor().getName(),
                "$" + payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getPaymentDateTime().format(formatter)
            });
            if (payment.getStatus().equals("COMPLETED")) {
                totalRevenue += payment.getAmount();
            }
        }

        JLabel revenueLabel = new JLabel("Total Revenue: $" + String.format("%.2f", totalRevenue));
        revenueLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(revenueLabel);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }
}

