# Clinic Appointment System (CAS)

A comprehensive Java-based desktop application for managing clinic appointments, built with Swing GUI. The system supports three user roles: Patients, Doctors, and Administrators.

## Features

### User Registration and Login
- Role-based authentication (Patient, Doctor, Admin)
- Secure session management
- User registration with role selection

### Doctor & Specialty Management
- Admin and doctors can manage doctor profiles
- Set working hours and available days
- Associate doctors with medical specialties
- Configure consultation fees

### Appointment Booking
- Patients can book appointments with doctors
- Real-time availability checking
- Prevents double bookings
- Booking confirmation with notifications

### Appointment Management
- Doctors and admins can view schedules
- Approve, cancel, or reschedule appointments
- View daily/weekly schedules
- Block slots for leave

### Billing & Payments
- Multiple payment methods (Cash, Credit Card, Debit Card, Online)
- Payment processing and tracking
- Revenue overview for administrators

## Design Patterns Implemented

### 1. Singleton Pattern
- **LoginService**: Manages user authentication
- **RegistrationService**: Handles user registration
- **SessionManager**: Manages user sessions
- **AppointmentService**: Manages appointments
- **DoctorService**: Manages doctor operations
- **SpecialtyService**: Manages medical specialties
- **PaymentService**: Handles payment processing
- **AppointmentRepository**: Data access for appointments

### 2. Factory Pattern
- **UserFactory**: Creates User objects (Patient, Doctor, Admin) based on role

### 3. Repository Pattern
- **Repository<T>**: Generic interface for data access
- **AppointmentRepository**: Concrete implementation for appointment persistence

### 4. Observer Pattern
- **AppointmentSubject**: Abstract subject for managing observers
- **AppointmentObserver**: Interface for appointment event observers
- **EmailNotificationObserver**: Concrete observer for email notifications
- **AppointmentService**: Acts as subject, notifies observers on appointment events

### 5. Strategy Pattern
- **PaymentStrategy**: Interface for payment processing strategies
- **CashPaymentStrategy**: Cash payment implementation
- **CreditCardPaymentStrategy**: Credit card payment implementation
- **DebitCardPaymentStrategy**: Debit card payment implementation
- **OnlinePaymentStrategy**: Online payment implementation

## Project Structure

```
src/
├── Main.java                          # Application entry point
├── app/
│   ├── models/                       # Domain models
│   │   ├── User.java                 # Abstract user class
│   │   ├── Patient.java              # Patient model
│   │   ├── Doctor.java               # Doctor model
│   │   ├── Admin.java                # Admin model
│   │   ├── Specialty.java            # Medical specialty model
│   │   ├── Appointment.java          # Appointment model
│   │   └── Payment.java              # Payment model
│   ├── factory/                      # Factory pattern
│   │   └── UserFactory.java         # User factory
│   ├── repository/                   # Repository pattern
│   │   ├── Repository.java           # Generic repository interface
│   │   └── AppointmentRepository.java # Appointment repository
│   ├── observer/                     # Observer pattern
│   │   ├── AppointmentObserver.java  # Observer interface
│   │   ├── AppointmentSubject.java   # Subject abstract class
│   │   └── EmailNotificationObserver.java # Email observer
│   ├── strategy/                    # Strategy pattern
│   │   ├── PaymentStrategy.java      # Payment strategy interface
│   │   ├── CashPaymentStrategy.java
│   │   ├── CreditCardPaymentStrategy.java
│   │   ├── DebitCardPaymentStrategy.java
│   │   └── OnlinePaymentStrategy.java
│   ├── services/                     # Business logic services
│   │   ├── LoginService.java
│   │   ├── RegistrationService.java
│   │   ├── AppointmentService.java
│   │   ├── DoctorService.java
│   │   ├── SpecialtyService.java
│   │   └── PaymentService.java
│   ├── security/                     # Security management
│   │   └── SessionManager.java       # Session management
│   └── ui/                          # User interface
│       ├── LoginForm.java           # Login window
│       ├── RegisterForm.java        # Registration window
│       ├── Dashboard.java           # Main dashboard router
│       ├── PatientDashboard.java    # Patient interface
│       ├── DoctorDashboard.java     # Doctor interface
│       ├── AdminDashboard.java     # Admin interface
│       ├── PaymentDialog.java       # Payment dialog
│       └── DoctorEditDialog.java   # Doctor editing dialog
```

## How to Run

1. Compile the project:
   ```bash
   javac -d out/production/Clinic\ Appointment\ System src/**/*.java
   ```

2. Run the application:
   ```bash
   java -cp out/production/Clinic\ Appointment\ System Main
   ```

Or use your IDE (IntelliJ IDEA, Eclipse, etc.) to run the `Main.java` file.

## Usage

### For Patients:
1. Register or login with Patient role
2. Book appointments by selecting specialty, doctor, date, and time
3. View and manage your appointments
4. Make payments for appointments

### For Doctors:
1. Register or login with Doctor role
2. Set your schedule (working hours, available days)
3. Select your specialty
4. View and manage appointment requests
5. Confirm, cancel, or reschedule appointments

### For Administrators:
1. Register or login with Admin role
2. Manage doctors (view, edit doctor profiles)
3. Manage specialties (add new specialties)
4. View all appointments and manage them
5. View payment overview and revenue

## UML Class Diagram

A comprehensive UML class diagram is provided in `UML_Class_Diagram.puml` (PlantUML format). You can view it using:
- PlantUML plugin in your IDE
- Online PlantUML viewer: http://www.plantuml.com/plantuml/uml/
- VS Code with PlantUML extension

The diagram shows:
- All classes and their relationships
- Design patterns implementation
- Package structure
- Method signatures

## Technologies Used

- **Java**: Core programming language
- **Java Swing**: GUI framework
- **Design Patterns**: Singleton, Factory, Repository, Observer, Strategy

## Future Enhancements

- Database integration for persistent storage
- Email notification system
- Calendar view for appointments
- Reminder system
- Report generation
- Multi-clinic support

## License

This project is created for educational purposes.
