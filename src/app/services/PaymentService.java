package app.services;

import app.models.Appointment;
import app.models.Payment;
import app.strategy.PaymentStrategy;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for managing payments
 * Uses Strategy Pattern for different payment methods
 */
public class PaymentService {
    private static PaymentService instance;
    private List<Payment> payments;
    private int nextId = 1;

    private PaymentService() {
        payments = new ArrayList<>();
    }

    public static PaymentService getInstance() {
        if (instance == null) {
            instance = new PaymentService();
        }
        return instance;
    }

    public Payment processPayment(Appointment appointment, PaymentStrategy paymentStrategy) {
        double amount = appointment.getConsultationFee();
        
        if (paymentStrategy.processPayment(amount)) {
            Payment payment = new Payment(nextId++, appointment, amount, paymentStrategy.getPaymentMethodName());
            payment.setStatus("COMPLETED");
            payments.add(payment);
            return payment;
        } else {
            Payment payment = new Payment(nextId++, appointment, amount, paymentStrategy.getPaymentMethodName());
            payment.setStatus("FAILED");
            payments.add(payment);
            return payment;
        }
    }

    public List<Payment> getPaymentsByAppointment(Appointment appointment) {
        List<Payment> result = new ArrayList<>();
        for (Payment payment : payments) {
            if (payment.getAppointment().getId() == appointment.getId()) {
                result.add(payment);
            }
        }
        return result;
    }

    public List<Payment> getAllPayments() {
        return new ArrayList<>(payments);
    }
}

