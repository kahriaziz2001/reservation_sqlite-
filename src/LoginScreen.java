import database.DatabaseHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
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

        // ── Outer background ──────────────────────────────
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #EEEDFE;");

        // ── Card ──────────────────────────────────────────
        VBox card = new VBox(0);
        card.setMaxWidth(380);
        card.setPadding(new Insets(40, 36, 40, 36));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-color: #CECBF6;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 16;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web("#534AB7", 0.12));
        shadow.setRadius(24);
        shadow.setOffsetY(8);
        card.setEffect(shadow);

        // ── Logo box ──────────────────────────────────────
        StackPane logoBox = new StackPane();
        logoBox.setMinSize(48, 48);
        logoBox.setMaxSize(48, 48);
        logoBox.setStyle(
                "-fx-background-color: #534AB7;" +
                        "-fx-background-radius: 12;"
        );
        Label logoIcon = new Label("🎟");
        logoIcon.setStyle("-fx-font-size: 22px;");
        logoBox.getChildren().add(logoIcon);
        VBox.setMargin(logoBox, new Insets(0, 0, 20, 0));

        // ── Title ─────────────────────────────────────────
        Label title = new Label("Welcome back");
        title.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #26215C;"
        );
        VBox.setMargin(title, new Insets(0, 0, 4, 0));

        Label subtitle = new Label("Sign in to your reservation account");
        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #888780;"
        );
        VBox.setMargin(subtitle, new Insets(0, 0, 28, 0));

        // ── Email field ───────────────────────────────────
        Label emailLabel = createFieldLabel("EMAIL");
        TextField emailField = createStyledTextField("you@example.com");
        VBox.setMargin(emailField, new Insets(6, 0, 16, 0));

        // ── Password field ────────────────────────────────
        Label passLabel = createFieldLabel("PASSWORD");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("••••••••");
        passwordField.setStyle(getFieldStyle());
        VBox.setMargin(passwordField, new Insets(6, 0, 24, 0));

        // ── Error message ─────────────────────────────────
        Label message = new Label();
        message.setStyle("-fx-text-fill: #E24B4A; -fx-font-size: 13px;");
        message.setVisible(false);
        VBox.setMargin(message, new Insets(0, 0, 12, 0));

        // ── Login button ──────────────────────────────────
        Button loginBtn = new Button("Sign in");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle(
                "-fx-background-color: #534AB7;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 12 0;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );

        // hover effect
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(
                "-fx-background-color: #3C3489;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 12 0;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        ));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(
                "-fx-background-color: #534AB7;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 12 0;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        ));

        // ── Divider ───────────────────────────────────────
        HBox divider = createDivider();
        VBox.setMargin(divider, new Insets(20, 0, 16, 0));

        // ── Role badges ───────────────────────────────────
        Label managerBadge = createBadge("Manager", "#EEEDFE", "#534AB7", "#CECBF6");
        Label clientBadge  = createBadge("Client",  "#E1F5EE", "#0F6E56", "#9FE1CB");
        HBox badges = new HBox(8, managerBadge, clientBadge);

        // ── Assemble card ─────────────────────────────────
        card.getChildren().addAll(
                logoBox, title, subtitle,
                emailLabel, emailField,
                passLabel, passwordField,
                message, loginBtn,
                divider, badges
        );

        root.getChildren().add(card);

        // ── Login action ──────────────────────────────────
        loginBtn.setOnAction(e -> {
            String email = emailField.getText().trim();
            String password = passwordField.getText();

            int role = authenticate(email, password);

            if (role == -1) {
                message.setText("Invalid email or password");
                message.setVisible(true);
                card.setStyle(
                        "-fx-background-color: white;" +
                                "-fx-background-radius: 16;" +
                                "-fx-border-color: #F09595;" +
                                "-fx-border-width: 1;" +
                                "-fx-border-radius: 16;"
                );
            } else {
                message.setVisible(false);
                this.eventService = new EventService();
                this.reservationService = new ReservationService(eventService);

                if (role == 1) {
                    ManagerView managerView = new ManagerView(stage, eventService, reservationService);
                    stage.setScene(managerView.createManagerScene());
                } else if (role == 2) {
                    ClientHomeScreen clientHome = new ClientHomeScreen(stage, eventService, reservationService, email);
                    stage.setScene(clientHome.getScene());
                }
                stage.show();
            }
        });

        return new Scene(root, 800, 600);
    }

    // ── Helpers ───────────────────────────────────────────

    private Label createFieldLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #534AB7;" +
                        "-fx-letter-spacing: 0.05em;"
        );
        return label;
    }

    private TextField createStyledTextField(String placeholder) {
        TextField field = new TextField();
        field.setPromptText(placeholder);
        field.setStyle(getFieldStyle());
        return field;
    }

    private String getFieldStyle() {
        return
                "-fx-background-color: #EEEDFE;" +
                        "-fx-border-color: #CECBF6;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10 14;" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: #26215C;";
    }

    private HBox createDivider() {
        Region left = new Region();
        HBox.setHgrow(left, Priority.ALWAYS);
        left.setStyle("-fx-background-color: #CECBF6; -fx-max-height: 1;");

        Label text = new Label("role based access");
        text.setStyle("-fx-font-size: 11px; -fx-text-fill: #AFA9EC; -fx-padding: 0 8;");

        Region right = new Region();
        HBox.setHgrow(right, Priority.ALWAYS);
        right.setStyle("-fx-background-color: #CECBF6; -fx-max-height: 1;");

        HBox divider = new HBox();
        divider.setAlignment(Pos.CENTER);
        divider.getChildren().addAll(left, text, right);
        return divider;
    }

    private Label createBadge(String text, String bg, String fg, String border) {
        Label badge = new Label(text);
        badge.setStyle(
                "-fx-background-color: " + bg + ";" +
                        "-fx-text-fill: " + fg + ";" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 20;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 5 14;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;"
        );
        return badge;
    }

    private int authenticate(String email, String password) {
        String sql = "SELECT role FROM users WHERE email = ? AND password = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("role");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }
}