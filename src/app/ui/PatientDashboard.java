package app.ui;

import app.models.*;
import app.security.SessionManager;
import app.services.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PatientDashboard extends JFrame {
    private Patient patient;
    private AppointmentService appointmentService;
    private DoctorService doctorService;
    private SpecialtyService specialtyService;
    private PaymentService paymentService;

    public PatientDashboard(Patient patient) {
        this.patient = patient;
        this.appointmentService = AppointmentService.getInstance();
        this.doctorService = DoctorService.getInstance();
        this.specialtyService = SpecialtyService.getInstance();
        this.paymentService = PaymentService.getInstance();

        setTitle("Patient Dashboard - " + patient.getName());
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabbedPane = new JTabbedPane();

        // Book Appointment Tab
        tabbedPane.addTab("Book Appointment", createBookAppointmentPanel());

        // My Appointments Tab
        tabbedPane.addTab("My Appointments", createMyAppointmentsPanel());

        // Payments Tab
        tabbedPane.addTab("Payments", createPaymentsPanel());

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

    private JPanel createBookAppointmentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Specialty selection
        JPanel specialtyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        specialtyPanel.add(new JLabel("Specialty:"));
        JComboBox<Specialty> specialtyCombo = new JComboBox<>();
        specialtyService.getAllSpecialties().forEach(specialtyCombo::addItem);
        specialtyPanel.add(specialtyCombo);

        // Doctor selection
        JPanel doctorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        doctorPanel.add(new JLabel("Doctor:"));
        JComboBox<Doctor> doctorCombo = new JComboBox<>();
        updateDoctorCombo(doctorCombo, (Specialty) specialtyCombo.getSelectedItem());
        specialtyCombo.addActionListener(e -> 
            updateDoctorCombo(doctorCombo, (Specialty) specialtyCombo.getSelectedItem()));
        doctorPanel.add(doctorCombo);

        // Date and time selection
        JPanel dateTimePanel = new JPanel(new GridLayout(2, 2, 10, 10));
        dateTimePanel.add(new JLabel("Date (YYYY-MM-DD):"));
        JTextField dateField = new JTextField();
        dateField.setText(LocalDateTime.now().plusDays(1).toLocalDate().toString());
        dateTimePanel.add(dateField);

        dateTimePanel.add(new JLabel("Time (HH:MM):"));
        JTextField timeField = new JTextField();
        timeField.setText("10:00");
        dateTimePanel.add(timeField);

        // Book button
        JButton bookBtn = new JButton("Book Appointment");
        bookBtn.addActionListener(e -> {
            try {
                Doctor selectedDoctor = (Doctor) doctorCombo.getSelectedItem();
                if (selectedDoctor == null) {
                    JOptionPane.showMessageDialog(this, "Please select a doctor!");
                    return;
                }

                String dateStr = dateField.getText();
                String timeStr = timeField.getText();
                LocalDateTime dateTime = LocalDateTime.parse(dateStr + "T" + timeStr);

                Appointment appointment = appointmentService.bookAppointment(patient, selectedDoctor, dateTime);
                if (appointment != null) {
                    JOptionPane.showMessageDialog(this, 
                        "Appointment booked successfully!\nAppointment ID: " + appointment.getId());
                    dateField.setText(LocalDateTime.now().plusDays(1).toLocalDate().toString());
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Slot not available! Please select another date/time.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date/time format!");
            }
        });

        JPanel formPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        formPanel.add(specialtyPanel);
        formPanel.add(doctorPanel);
        formPanel.add(dateTimePanel);
        formPanel.add(bookBtn);

        panel.add(formPanel, BorderLayout.CENTER);
        return panel;
    }

    private void updateDoctorCombo(JComboBox<Doctor> combo, Specialty specialty) {
        combo.removeAllItems();
        if (specialty != null) {
            doctorService.getDoctorsBySpecialty(specialty).forEach(combo::addItem);
        }
    }

    private JPanel createMyAppointmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columns = {"ID", "Doctor", "Date/Time", "Status", "Fee"};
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
        JButton cancelBtn = new JButton("Cancel Appointment");
        JButton payBtn = new JButton("Pay Now");

        refreshBtn.addActionListener(e -> updateAppointmentsTable(model));
        
        cancelBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int appointmentId = (Integer) model.getValueAt(row, 0);
                Appointment appointment = appointmentService.getAppointmentById(appointmentId);
                if (appointment != null && !appointment.getStatus().equals("CANCELLED")) {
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

        payBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int appointmentId = (Integer) model.getValueAt(row, 0);
                Appointment appointment = appointmentService.getAppointmentById(appointmentId);
                if (appointment != null) {
                    new PaymentDialog(this, appointment).setVisible(true);
                    updateAppointmentsTable(model);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an appointment!");
            }
        });

        buttonPanel.add(refreshBtn);
        buttonPanel.add(cancelBtn);
        buttonPanel.add(payBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void updateAppointmentsTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Appointment> appointments = appointmentService.getPatientAppointments(patient);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Appointment apt : appointments) {
            model.addRow(new Object[]{
                apt.getId(),
                apt.getDoctor().getName(),
                apt.getAppointmentDateTime().format(formatter),
                apt.getStatus(),
                "$" + apt.getConsultationFee()
            });
        }
    }

    private JPanel createPaymentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columns = {"Payment ID", "Appointment ID", "Amount", "Method", "Status", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        // Load payments
        List<Appointment> appointments = appointmentService.getPatientAppointments(patient);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Appointment apt : appointments) {
            List<Payment> payments = paymentService.getPaymentsByAppointment(apt);
            for (Payment payment : payments) {
                model.addRow(new Object[]{
                    payment.getId(),
                    apt.getId(),
                    "$" + payment.getAmount(),
                    payment.getPaymentMethod(),
                    payment.getStatus(),
                    payment.getPaymentDateTime().format(formatter)
                });
            }
        }

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
}

