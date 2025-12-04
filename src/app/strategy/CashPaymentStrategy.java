package app.strategy;

/**
 * Strategy Pattern - Concrete strategy for cash payments
 */
public class CashPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean processPayment(double amount) {
        // Cash payment is always successful
        System.out.println("Processing cash payment of $" + amount);
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "CASH";
    }
}

