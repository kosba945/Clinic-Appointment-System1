package app.ui;

import app.models.Appointment;
import app.services.PaymentService;
import app.strategy.*;
import javax.swing.*;
import java.awt.*;

public class PaymentDialog extends JDialog {
    private Appointment appointment;
    private PaymentService paymentService;

    public PaymentDialog(JFrame parent, Appointment appointment) {
        super(parent, "Payment", true);
        this.appointment = appointment;
        this.paymentService = PaymentService.getInstance();

        setSize(400, 300);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Amount display
        JLabel amountLabel = new JLabel("Amount: $" + appointment.getConsultationFee());
        amountLabel.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(amountLabel, BorderLayout.NORTH);

        // Payment method selection
        JPanel methodPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        JRadioButton cashBtn = new JRadioButton("Cash");
        JRadioButton creditBtn = new JRadioButton("Credit Card");
        JRadioButton debitBtn = new JRadioButton("Debit Card");
        JRadioButton onlineBtn = new JRadioButton("Online Payment");

        ButtonGroup group = new ButtonGroup();
        group.add(cashBtn);
        group.add(creditBtn);
        group.add(debitBtn);
        group.add(onlineBtn);
        cashBtn.setSelected(true);

        methodPanel.add(cashBtn);
        methodPanel.add(creditBtn);
        methodPanel.add(debitBtn);
        methodPanel.add(onlineBtn);

        panel.add(methodPanel, BorderLayout.CENTER);

        // Process button
        JButton processBtn = new JButton("Process Payment");
        processBtn.addActionListener(e -> {
            PaymentStrategy strategy;
            if (cashBtn.isSelected()) {
                strategy = new CashPaymentStrategy();
            } else if (creditBtn.isSelected()) {
                strategy = new CreditCardPaymentStrategy();
            } else if (debitBtn.isSelected()) {
                strategy = new DebitCardPaymentStrategy();
            } else {
                strategy = new OnlinePaymentStrategy();
            }

            var payment = paymentService.processPayment(appointment, strategy);
            if (payment.getStatus().equals("COMPLETED")) {
                JOptionPane.showMessageDialog(this, "Payment processed successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Payment failed!");
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(processBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        add(panel);
    }
}

