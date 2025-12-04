package app.strategy;

/**
 * Strategy Pattern - Concrete strategy for online payments
 */
public class OnlinePaymentStrategy implements PaymentStrategy {
    @Override
    public boolean processPayment(double amount) {
        // Simulate online payment processing
        System.out.println("Processing online payment of $" + amount);
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "ONLINE";
    }
}

