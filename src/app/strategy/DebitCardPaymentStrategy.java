package app.strategy;

/**
 * Strategy Pattern - Concrete strategy for debit card payments
 */
public class DebitCardPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean processPayment(double amount) {
        // Simulate debit card processing
        System.out.println("Processing debit card payment of $" + amount);
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "DEBIT_CARD";
    }
}

