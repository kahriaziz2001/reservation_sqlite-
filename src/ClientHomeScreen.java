import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.util.List;
import Model.Event;
import Model.Reservation;
import service.EventService;
import service.ReservationService;

public class ClientHomeScreen {

    private final Stage primaryStage;
    private final ReservationService reservationService;
    private final EventService eventService;
    private final String clientName;

    public ClientHomeScreen(Stage primaryStage, EventService eventService,
                            ReservationService reservationService, String clientName) {
        this.primaryStage = primaryStage;
        this.eventService = eventService;
        this.reservationService = reservationService;
        this.clientName = clientName;
    }

    public Scene getScene() {

        // ── Outer background ──────────────────────────────
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #EEEDFE;");

        // ── Card ──────────────────────────────────────────
        VBox card = new VBox(0);
        card.setMaxWidth(420);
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

        // ── Header (purple) ───────────────────────────────
        VBox header = new VBox(6);
        header.setPadding(new Insets(28, 28, 24, 28));
        header.setStyle("-fx-background-color: #534AB7; -fx-background-radius: 16 16 0 0;");

        // Avatar circle with first letter
        StackPane avatar = new StackPane();
        avatar.setMinSize(48, 48);
        avatar.setMaxSize(48, 48);
        avatar.setStyle(
                "-fx-background-color: rgba(255,255,255,0.2);" +
                        "-fx-background-radius: 24;"
        );
        String initial = clientName != null && !clientName.isEmpty()
                ? clientName.substring(0, 1).toUpperCase() : "?";
        Label avatarLabel = new Label(initial);
        avatarLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");
        avatar.getChildren().add(avatarLabel);
        VBox.setMargin(avatar, new Insets(0, 0, 10, 0));

        Label nameLabel = new Label(clientName);
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold;");

        Label roleLabel = new Label("Client account");
        roleLabel.setStyle("-fx-text-fill: #CECBF6; -fx-font-size: 12px;");

        header.getChildren().addAll(avatar, nameLabel, roleLabel);

        // ── Body ──────────────────────────────────────────
        VBox body = new VBox(12);
        body.setPadding(new Insets(24));

        // Browse events button
        HBox eventsBtn = createMenuRow(
                "#EEEDFE", "#CECBF6",
                "#534AB7", "🎭",
                "Browse events",    "#3C3489",
                "See all available events", "#7F77DD"
        );
        eventsBtn.setOnMouseClicked(e -> showEventList());
        eventsBtn.setCursor(Cursor.HAND);

        // My reservations button
        HBox bookingsBtn = createMenuRow(
                "#E1F5EE", "#9FE1CB",
                "#0F6E56", "🎟",
                "My reservations",  "#085041",
                "View and manage your tickets", "#1D9E75"
        );
        bookingsBtn.setOnMouseClicked(e -> showBookingHistory());
        bookingsBtn.setCursor(Cursor.HAND);

        // Sign out button
        HBox logoutBtn = createMenuRow(
                "#F1EFE8", "#D3D1C7",
                "#888780", "🚪",
                "Sign out",         "#444441",
                "Back to login",    "#888780"
        );
        logoutBtn.setOnMouseClicked(e -> {
            LoginScreen loginScreen = new LoginScreen(primaryStage);
            primaryStage.setScene(loginScreen.getScene());
        });
        logoutBtn.setCursor(Cursor.HAND);

        body.getChildren().addAll(eventsBtn, bookingsBtn, logoutBtn);

        card.getChildren().addAll(header, body);
        root.getChildren().add(card);

        return new Scene(root, 800, 600);
    }

    // ── Reusable menu row ─────────────────────────────────
    private HBox createMenuRow(String bg, String border, String iconBg,
                               String icon, String label, String labelColor,
                               String sub, String subColor) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 16, 14, 16));
        row.setStyle(
                "-fx-background-color: " + bg + ";" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        // Icon box
        StackPane iconBox = new StackPane();
        iconBox.setMinSize(36, 36);
        iconBox.setMaxSize(36, 36);
        iconBox.setStyle(
                "-fx-background-color: " + iconBg + ";" +
                        "-fx-background-radius: 8;"
        );
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 16px;");
        iconBox.getChildren().add(iconLabel);

        // Text
        VBox text = new VBox(2);
        Label labelNode = new Label(label);
        labelNode.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;" +
                "-fx-text-fill: " + labelColor + ";");
        Label subNode = new Label(sub);
        subNode.setStyle("-fx-font-size: 12px; -fx-text-fill: " + subColor + ";");
        text.getChildren().addAll(labelNode, subNode);

        // Arrow
        Label arrow = new Label("→");
        arrow.setStyle("-fx-text-fill: " + subColor + "; -fx-font-size: 14px;");
        HBox.setHgrow(text, Priority.ALWAYS);

        row.getChildren().addAll(iconBox, text, arrow);

        // Hover effect
        row.setOnMouseEntered(e -> row.setStyle(
                "-fx-background-color: derive(" + bg + ", -5%);" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        ));
        row.setOnMouseExited(e -> row.setStyle(
                "-fx-background-color: " + bg + ";" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        ));

        return row;
    }

    // ── Navigate to event list ────────────────────────────
    private void showEventList() {
        List<Event> events = eventService.getAllEvents();
        EventListView eventListView = new EventListView(
                events, primaryStage, reservationService, clientName);
        primaryStage.setScene(eventListView.createScene());
    }

    // ── Show booking history ──────────────────────────────
    private void showBookingHistory() {
        Stage historyStage = new Stage();

        VBox root = new VBox(12);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #EEEDFE;");

        Label title = new Label("My reservations");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #26215C;");
        VBox.setMargin(title, new Insets(0, 0, 8, 0));

        List<Reservation> clientReservations =
                reservationService.getClientReservations(clientName);

        if (clientReservations.isEmpty()) {
            Label empty = new Label("No reservations found.");
            empty.setStyle("-fx-text-fill: #888780; -fx-font-size: 14px;");
            root.getChildren().addAll(title, empty);
        } else {
            root.getChildren().add(title);
            for (Reservation res : clientReservations) {
                root.getChildren().add(createReservationCard(res, root, historyStage));
            }
        }

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #EEEDFE; -fx-border-color: transparent;");

        Scene scene = new Scene(scroll, 500, 520);
        historyStage.setScene(scene);
        historyStage.setTitle("My Reservations");
        historyStage.show();
    }

    private VBox createReservationCard(Reservation res, VBox parent, Stage stage) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(16));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #CECBF6;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        Label eventName = new Label(res.getEvent().getName());
        eventName.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #26215C;");

        // Type badge
        Label typeBadge = new Label(res.getTicketType());
        typeBadge.setStyle(
                "-fx-background-color: #EEEDFE;" +
                        "-fx-text-fill: #534AB7;" +
                        "-fx-border-color: #CECBF6;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 20;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 3 10;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );

        Label qty = new Label("Quantity: " + res.getQuantity());
        qty.setStyle("-fx-font-size: 13px; -fx-text-fill: #5F5E5A;");

        Label price = new Label(String.format("Total: %.2f DT", res.getTotalPrice()));
        price.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #534AB7;");

        Label date = new Label("Booked on: " + res.getReservationDate());
        date.setStyle("-fx-font-size: 12px; -fx-text-fill: #888780;");

        // Delete button
        Button deleteBtn = new Button("Cancel reservation");
        deleteBtn.setStyle(
                "-fx-background-color: #FCEBEB;" +
                        "-fx-text-fill: #A32D2D;" +
                        "-fx-border-color: #F7C1C1;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 6 14;" +
                        "-fx-cursor: hand;"
        );

        deleteBtn.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Cancel reservation");
            confirm.setHeaderText("Are you sure?");
            confirm.setContentText("This action cannot be undone.");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    reservationService.cancelReservation(res.getId());
                    parent.getChildren().remove(card);
                }
            });
        });

        card.getChildren().addAll(eventName, typeBadge, qty, price, date, deleteBtn);
        return card;
    }

    public VBox getRoot() {
        return new VBox();
    }
}