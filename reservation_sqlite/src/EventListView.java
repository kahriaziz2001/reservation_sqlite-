import Model.Event;
import Model.Reservation;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.geometry.Pos;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.value.ChangeListener;
import javafx.scene.text.FontWeight;
import service.EventService;
import service.ReservationService;

public class EventListView extends VBox {
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private Stage primaryStage;
    private final ReservationService reservationService;
    private final EventService eventService;
    private List<Event> events;

    public EventListView(List<Event> events, Stage primaryStage, ReservationService reservationService) {
        this.primaryStage = primaryStage;
        this.reservationService = reservationService;
        this.eventService = new EventService();
        this.events = events;
        initializeUI(events);
    }

    private void initializeUI(List<Event> events) {
        setSpacing(15);
        setPadding(new Insets(20));

        // Header amélioré avec boutons d'action
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER);

        Button backBtn = new Button("← Retour");
        backBtn.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        backBtn.setOnAction(e -> {
            SelectionScreen selectionScreen = new SelectionScreen(primaryStage, eventService, reservationService);
            primaryStage.setScene(selectionScreen.getScene());
        });

        Label title = new Label("Événements Disponibles");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        Button historyBtn = new Button("Mes Réservations");
        historyBtn.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
        historyBtn.setOnAction(e -> showReservationHistory());

        header.getChildren().addAll(backBtn, title, historyBtn);
        getChildren().add(header);

        // Liste des événements avec carte stylisée
        for (Event event : events) {
            getChildren().add(createEventCard(event));
        }
    }

    private VBox createEventCard(Event event) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: white; -fx-border-color: #E0E0E0; " +
                "-fx-border-radius: 8; -fx-background-radius: 8; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 5, 0, 0)");

        Label nameLabel = new Label(event.getName());
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        HBox details = new HBox(20);
        details.getChildren().addAll(
                createDetailBox("📍", event.getLocation()),
                createDetailBox("🎭", event.getCategory()),
                createDetailBox("🗓️", fmt.format(event.getDate()))
        );

        // Section tickets avec style
        VBox ticketsBox = new VBox(5);
        event.getTickets().forEach((type, qty) -> {
            if (qty > 0) {
                HBox ticketRow = new HBox(10);
                ticketRow.setAlignment(Pos.CENTER_LEFT);
                ticketRow.getChildren().addAll(
                        new Label(type + ": " + qty + " disponibles"),
                        new Label(event.getPriceForType(type) + " DT")
                );
                ticketsBox.getChildren().add(ticketRow);
            }
        });

        Button reserveBtn = new Button("Réserver");
        reserveBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        reserveBtn.setOnAction(e -> showReservationDialog(event));

        card.getChildren().addAll(nameLabel, details, ticketsBox, reserveBtn);
        return card;
    }

    private VBox createDetailBox(String icon, String text) {
        VBox box = new VBox();
        box.getChildren().addAll(
                new Label(icon),
                new Label(text)
        );
        return box;
    }

    private void showReservationDialog(Event event) {
        Stage dialog = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        Label title = new Label("Réservation pour " + event.getName());
        title.setFont(new Font(18));

        Label stdLabel = new Label("Billets Standard (" + event.getTickets().getOrDefault("Standard", 0) + " disponibles)");
        Spinner<Integer> stdSpinner = new Spinner<>(0, event.getTickets().getOrDefault("Standard", 0), 0);

        Label vipLabel = new Label("Billets VIP (" + event.getTickets().getOrDefault("VIP", 0) + " disponibles)");
        Spinner<Integer> vipSpinner = new Spinner<>(0, event.getTickets().getOrDefault("VIP", 0), 0);

        Label totalLabel = new Label("Total: 0.00 DT");

        // Calcul dynamique du total
        ChangeListener<Integer> changeListener = (obs, oldVal, newVal) -> {
            double total = stdSpinner.getValue() * 20 + vipSpinner.getValue() * 50;
            totalLabel.setText(String.format("Total: %.2f DT", total));
        };

        stdSpinner.valueProperty().addListener(changeListener);
        vipSpinner.valueProperty().addListener(changeListener);

        Button payBtn = new Button("Payer");
        payBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        payBtn.setOnAction(e -> showPaymentDialog(event, stdSpinner.getValue(), vipSpinner.getValue()));

        root.getChildren().addAll(title, stdLabel, stdSpinner, vipLabel, vipSpinner, totalLabel, payBtn);

        Scene scene = new Scene(root, 400, 300);
        dialog.setScene(scene);
        dialog.setTitle("Réservation");
        dialog.show();
    }

    private void showPaymentDialog(Event event, int stdQty, int vipQty) {
        Stage paymentStage = new Stage();
        VBox root = new VBox(15);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f9f9f9");

        Label title = new Label("Finaliser votre réservation");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        GridPane form = new GridPane();
        form.setVgap(10);
        form.setHgap(10);

        // Ajout des champs du formulaire
        addFormField(form, 0, "Nom complet:", new TextField());
        addFormField(form, 1, "Email:", new TextField());
        addFormField(form, 2, "Carte bancaire:", new TextField());
        addFormField(form, 3, "Date expiration (MM/AA):", new TextField());
        addFormField(form, 4, "CVV:", new PasswordField());

        // Récapitulatif de la commande
        VBox summary = new VBox(5);
        summary.setPadding(new Insets(15));
        summary.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e0e0e0");

        if (stdQty > 0) {
            summary.getChildren().add(new Label("Standard: " + stdQty + " x 20 DT = " + (stdQty * 20) + " DT"));
        }
        if (vipQty > 0) {
            summary.getChildren().add(new Label("VIP: " + vipQty + " x 50 DT = " + (vipQty * 50) + " DT"));
        }

        Label totalLabel = new Label("Total: " + (stdQty * 20 + vipQty * 50) + " DT");
        totalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        summary.getChildren().add(totalLabel);

        Button confirmBtn = new Button("Confirmer le paiement");
        confirmBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        confirmBtn.setOnAction(e -> {
            // Récupérer les informations du formulaire
            String clientName = ((TextField)form.getChildren().get(1)).getText(); // Nom complet
            String cardNumber = ((TextField)form.getChildren().get(3)).getText(); // Numéro de carte

            // Enregistrer les réservations
            if (stdQty > 0) {
                reservationService.bookTicket(event, "Standard", stdQty, clientName, cardNumber);
            }
            if (vipQty > 0) {
                reservationService.bookTicket(event, "VIP", vipQty, clientName, cardNumber);
            }

            paymentStage.close();
            showConfirmation(event, stdQty, vipQty);
        });

        root.getChildren().addAll(title, form, summary, confirmBtn);

        Scene scene = new Scene(root, 500, 500);
        paymentStage.setScene(scene);
        paymentStage.setTitle("Paiement");
        paymentStage.show();
    }

    private void addFormField(GridPane grid, int row, String label, Control field) {
        grid.add(new Label(label), 0, row);
        grid.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
        field.setMinWidth(200);
    }

    private void showConfirmation(Event event, int stdQty, int vipQty) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Réservation confirmée");
        alert.setHeaderText("Merci pour votre réservation !");

        VBox content = new VBox(5);
        content.getChildren().addAll(
                new Label("Événement: " + event.getName()),
                new Label("Lieu: " + event.getLocation()),
                new Label("Date: " + fmt.format(event.getDate()))
        );

        if (stdQty > 0) content.getChildren().add(new Label("Standard: " + stdQty + " billet(s)"));
        if (vipQty > 0) content.getChildren().add(new Label("VIP: " + vipQty + " billet(s)"));

        content.getChildren().add(new Label("Un email de confirmation vous a été envoyé."));

        alert.getDialogPane().setContent(content);
        alert.showAndWait();

        // Retour à la liste des événements
        List<Event> events = new MainApp().loadSampleEvents();
        EventListView eventListView = new EventListView(events, primaryStage, reservationService);
        primaryStage.setScene(eventListView.createScene());
    }

    private void showReservationHistory() {
        Stage historyStage = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        Label title = new Label("Mon Historique de Réservations");
        title.setFont(new Font(20));

        List<Reservation> clientReservations = reservationService.getAllReservations();

        if (clientReservations.isEmpty()) {
            root.getChildren().add(new Label("Aucune réservation effectuée"));
        } else {
            for (Reservation res : clientReservations) {
                VBox resBox = new VBox(5);
                resBox.setStyle("-fx-border-color: #ddd; -fx-padding: 10;");

                Label eventLabel = new Label("Événement: " + res.getEvent().getName());
                Label typeLabel = new Label("Type: " + res.getTicketType());
                Label qtyLabel = new Label("Quantité: " + res.getQuantity());
                Label priceLabel = new Label("Prix total: " + res.getTotalPrice() + " DT");

                resBox.getChildren().addAll(eventLabel, typeLabel, qtyLabel, priceLabel);
                root.getChildren().add(resBox);
            }
        }

        Button closeBtn = new Button("Fermer");
        closeBtn.setOnAction(e -> historyStage.close());
        root.getChildren().add(closeBtn);

        Scene scene = new Scene(root, 500, 400);
        historyStage.setScene(scene);
        historyStage.setTitle("Historique des Réservations");
        historyStage.show();
    }

    public Scene createScene() {
        return new Scene(this, 800, 600);
    }
}