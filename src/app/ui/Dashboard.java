package app.ui;

import javax.swing.*;
import app.security.SessionManager;
import app.models.*;

public class Dashboard extends JFrame {

    public Dashboard() {
        User current = SessionManager.getInstance().getLoggedUser();
        if(current == null) {
            JOptionPane.showMessageDialog(this, "No user logged in!");
            new LoginForm().setVisible(true);
            this.dispose();
            return;
        }

        // Route to appropriate dashboard based on role
        this.dispose();
        switch (current.getRole()) {
            case "PATIENT":
                new PatientDashboard((Patient) current).setVisible(true);
                break;
            case "DOCTOR":
                new DoctorDashboard((Doctor) current).setVisible(true);
                break;
            case "ADMIN":
                new AdminDashboard((Admin) current).setVisible(true);
                break;
            default:
                JOptionPane.showMessageDialog(this, "Unknown role!");
                new LoginForm().setVisible(true);
        }
    }
}
