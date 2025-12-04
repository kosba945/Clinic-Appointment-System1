package app.strategy;

/**
 * Strategy Pattern - Concrete strategy for credit card payments
 */
public class CreditCardPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean processPayment(double amount) {
        // Simulate credit card processing
        System.out.println("Processing credit card payment of $" + amount);
        // In real application, this would integrate with payment gateway
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "CREDIT_CARD";
    }
}

