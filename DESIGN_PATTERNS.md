# Design Patterns Documentation

This document provides detailed explanations of the design patterns implemented in the Clinic Appointment System.

## 1. Singleton Pattern

**Purpose**: Ensure a class has only one instance and provide global access to it.

**Implementation**:
- `LoginService`: Manages user authentication
- `RegistrationService`: Handles user registration
- `SessionManager`: Manages user sessions
- `AppointmentService`: Manages appointment operations
- `DoctorService`: Manages doctor operations
- `SpecialtyService`: Manages medical specialties
- `PaymentService`: Handles payment processing
- `AppointmentRepository`: Data access for appointments

**Example**:
```java
public class LoginService {
    private static LoginService instance;
    
    private LoginService() {}
    
    public static LoginService getInstance() {
        if (instance == null) {
            instance = new LoginService();
        }
        return instance;
    }
}
```

**Benefits**:
- Single point of access for services
- Prevents multiple instances
- Lazy initialization
- Thread-safe (in single-threaded GUI context)

## 2. Factory Pattern

**Purpose**: Create objects without specifying the exact class of object that will be created.

**Implementation**: `UserFactory`

**Example**:
```java
public class UserFactory {
    public static User createUser(int id, String name, String email, 
                                   String password, String role) {
        switch (role.toUpperCase()) {
            case "PATIENT":
                return new Patient(id, name, email, password);
            case "DOCTOR":
                return new Doctor(id, name, email, password);
            case "ADMIN":
                return new Admin(id, name, email, password);
            default:
                throw new IllegalArgumentException("Invalid role");
        }
    }
}
```

**Benefits**:
- Encapsulates object creation logic
- Centralizes user creation
- Easy to extend with new user types
- Reduces coupling between client code and concrete classes

## 3. Repository Pattern

**Purpose**: Encapsulate the logic needed to access data sources, providing a more object-oriented view of the persistence layer.

**Implementation**:
- `Repository<T>`: Generic interface
- `AppointmentRepository`: Concrete implementation

**Example**:
```java
public interface Repository<T> {
    void save(T entity);
    T findById(int id);
    List<T> findAll();
    void delete(int id);
    void update(T entity);
}

public class AppointmentRepository implements Repository<Appointment> {
    // Implementation with in-memory storage
    // Can be easily replaced with database implementation
}
```

**Benefits**:
- Separation of concerns
- Abstraction of data access
- Easy to swap data sources (memory, database, file)
- Testability (can mock repositories)
- Centralized data access logic

## 4. Observer Pattern

**Purpose**: Define a one-to-many dependency between objects so that when one object changes state, all its dependents are notified and updated automatically.

**Implementation**:
- `AppointmentSubject`: Abstract subject class
- `AppointmentObserver`: Observer interface
- `EmailNotificationObserver`: Concrete observer
- `AppointmentService`: Acts as subject

**Example**:
```java
public abstract class AppointmentSubject {
    private List<AppointmentObserver> observers = new ArrayList<>();
    
    public void attach(AppointmentObserver observer) {
        observers.add(observer);
    }
    
    protected void notifyObservers(Appointment appointment, String event) {
        for (AppointmentObserver observer : observers) {
            observer.update(appointment, event);
        }
    }
}

public class AppointmentService extends AppointmentSubject {
    public Appointment bookAppointment(...) {
        // ... booking logic ...
        notifyObservers(appointment, "BOOKED");
        return appointment;
    }
}
```

**Benefits**:
- Loose coupling between subject and observers
- Dynamic subscription/unsubscription
- Open/Closed Principle (can add new observers without modifying subject)
- Used for notifications, logging, UI updates

## 5. Strategy Pattern

**Purpose**: Define a family of algorithms, encapsulate each one, and make them interchangeable.

**Implementation**:
- `PaymentStrategy`: Strategy interface
- `CashPaymentStrategy`: Cash payment implementation
- `CreditCardPaymentStrategy`: Credit card implementation
- `DebitCardPaymentStrategy`: Debit card implementation
- `OnlinePaymentStrategy`: Online payment implementation
- `PaymentService`: Context that uses strategies

**Example**:
```java
public interface PaymentStrategy {
    boolean processPayment(double amount);
    String getPaymentMethodName();
}

public class CashPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean processPayment(double amount) {
        // Cash payment logic
        return true;
    }
}

public class PaymentService {
    public Payment processPayment(Appointment appointment, 
                                  PaymentStrategy strategy) {
        if (strategy.processPayment(amount)) {
            // Create payment record
        }
    }
}
```

**Benefits**:
- Encapsulates algorithms
- Easy to add new payment methods
- Eliminates conditional statements for payment type selection
- Runtime algorithm selection
- Follows Open/Closed Principle

## Pattern Relationships

1. **Singleton + Repository**: Repository uses Singleton to ensure single data store instance
2. **Factory + Models**: Factory creates different User types (Patient, Doctor, Admin)
3. **Observer + Service**: Service acts as Subject, notifies observers on events
4. **Strategy + Service**: Service uses Strategy pattern for payment processing
5. **All patterns work together**: Factory creates users, Repository stores data, Observer notifies, Strategy processes payments

## Design Principles Applied

- **Single Responsibility Principle**: Each class has one reason to change
- **Open/Closed Principle**: Open for extension, closed for modification (Strategy, Observer)
- **Dependency Inversion**: Depend on abstractions (Repository interface, PaymentStrategy interface)
- **Liskov Substitution Principle**: All User subclasses can be used interchangeably
- **Interface Segregation**: Small, focused interfaces (Repository, PaymentStrategy)

## Benefits of Using These Patterns

1. **Maintainability**: Code is easier to understand and modify
2. **Extensibility**: Easy to add new features (new payment methods, new observers)
3. **Testability**: Patterns enable easier unit testing
4. **Reusability**: Components can be reused in different contexts
5. **Scalability**: Architecture supports future growth
6. **Separation of Concerns**: Clear boundaries between different responsibilities

