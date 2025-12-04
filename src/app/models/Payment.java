package app.models;

import java.time.LocalDateTime;

public class Payment {
    private int id;
    private Appointment appointment;
    private double amount;
    private String paymentMethod; // CASH, CREDIT_CARD, DEBIT_CARD, ONLINE
    private LocalDateTime paymentDateTime;
    private String status; // PENDING, COMPLETED, FAILED

    public Payment(int id, Appointment appointment, double amount, String paymentMethod) {
        this.id = id;
        this.appointment = appointment;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentDateTime = LocalDateTime.now();
        this.status = "PENDING";
    }

    public int getId() {
        return id;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public double getAmount() {
        return amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDateTime getPaymentDateTime() {
        return paymentDateTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("Payment #%d - $%.2f via %s", id, amount, paymentMethod);
    }
}

