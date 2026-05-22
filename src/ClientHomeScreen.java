import database.DatabaseHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.util.List;
import Model.Event;
import service.EventService;
import service.ReservationService;
import Model.Reservation;

public class ClientHomeScreen {
    private final Stage primaryStage;
    private final VBox root;
    private final ReservationService reservationService;
    private final EventService eventService;

    private final String clientName;

    public ClientHomeScreen(Stage primaryStage, EventService eventService, ReservationService reservationService, String clientName) {
        this.primaryStage = primaryStage;
        this.eventService = eventService;
        this.reservationService = reservationService;
        this.root = new VBox(30);
        this.clientName = clientName;
        initializeUI();
    }

    private void initializeUI() {
        root.setPadding(new Insets(40));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f5f5f5");

        Label title = new Label("Espace Client");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));

        Button viewEventsBtn = createMenuButton("Voir les Événements", "#2196F3");
        viewEventsBtn.setOnAction(e -> showEventList());

        Button viewBookingsBtn = createMenuButton("Mes Réservations", "#FF9800");
        viewBookingsBtn.setOnAction(e -> showBookingHistory());

        Button backBtn = createMenuButton("LOGOUT", "#9E9E9E");
        backBtn.setOnAction(e -> goBackToMain());

        root.getChildren().addAll(title, viewEventsBtn, viewBookingsBtn, backBtn);
    }

    private Button createMenuButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                "-fx-font-size: 16px; -fx-padding: 15 30; -fx-background-radius: 8;");
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    private void showEventList() {
        List<Event> events = eventService.getAllEvents();
        EventListView eventListView = new EventListView(events, primaryStage, reservationService, clientName);
        primaryStage.setScene(eventListView.createScene());
    }

    private void showBookingHistory() {
        Stage historyStage = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        Label title = new Label("Mes Réservations");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        List<Reservation> clientReservations = reservationService.getClientReservations(clientName);

        if (clientReservations.isEmpty()) {
            root.getChildren().add(new Label("Aucune réservation trouvée"));
        } else {
            for (Reservation res : clientReservations) {
                VBox resBox = new VBox(5);
                resBox.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-padding: 10;");

                resBox.getChildren().addAll(
                        new Label("Événement: " + res.getEvent().getName()),
                        new Label("Type: " + res.getTicketType()),
                        new Label("Quantité: " + res.getQuantity()),
                        new Label("Prix total: " + res.getTotalPrice() + " DT"),
                        new Label("Date: " + res.getReservationDate())
                );
                root.getChildren().add(resBox);
            }
        }

        Button closeBtn = new Button("Fermer");
        closeBtn.setOnAction(e -> historyStage.close());
        root.getChildren().add(closeBtn);

        Scene scene = new Scene(root, 500, 400);
        historyStage.setScene(scene);
        historyStage.setTitle("Mes Réservations");
        historyStage.show();
    }

    private void goBackToMain() {
        DatabaseHelper.initDatabase();

        // Création de l'écran de sélection
        LoginScreen loginScreen = new LoginScreen(primaryStage);

        primaryStage.setScene(loginScreen.getScene());
        primaryStage.setTitle("Connexion - Système de Réservation");
        primaryStage.show();
    }

    public Scene getScene() {
        return new Scene(root, 600, 500);
    }
}