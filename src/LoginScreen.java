import database.DatabaseHelper;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import service.EventService;
import service.ReservationService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginScreen {

    private Stage stage;
    private EventService eventService;
    private ReservationService reservationService;

    public LoginScreen(Stage stage) {
        this.stage = stage;
    }

    public Scene getScene() {

        Label title = new Label("Sign In");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Label message = new Label();

        Button loginBtn = new Button("Login");

        loginBtn.setOnAction(e -> {
            String email = emailField.getText();
            String password = passwordField.getText();

            int role = authenticate(email, password);

            if (role == -1) {
                message.setText("Invalid email or password");

            } else {
                this.eventService = new EventService();
                this.reservationService = new ReservationService(eventService);

                if (role == 1) {
                    // Manager
                    ManagerView managerView = new ManagerView(stage, eventService, reservationService);
                    stage.setScene(managerView.createManagerScene());

                } else if (role == 2) {
                    // Client
                    ClientHomeScreen clientHome = new ClientHomeScreen(stage, eventService, reservationService, email);
                    stage.setScene(clientHome.getScene());
                }

                stage.show();
            }
        });

        VBox root = new VBox(10, title, emailField, passwordField, loginBtn, message);
        root.setAlignment(Pos.CENTER);

        return new Scene(root, 400, 300);
    }

    private int authenticate(String email, String password) {
        String sql = "SELECT role FROM users WHERE email = ? AND password = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("role"); // returns 1 or 2
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1; // login failed
    }
}