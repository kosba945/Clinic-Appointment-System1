package app.strategy;

/**
 * Strategy Pattern - Interface for payment strategies
 */
public interface PaymentStrategy {
    boolean processPayment(double amount);
    String getPaymentMethodName();
}

