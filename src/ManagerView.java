import Model.Event;
import Model.Reservation;
import database.DatabaseHelper;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.text.FontWeight;
import javafx.geometry.Pos;
import service.EventService;
import service.ReservationService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ManagerView extends VBox {
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private final Stage primaryStage;
    private final EventService eventService;
    private final ReservationService reservationService;
    private List<Event> events;

    public ManagerView(Stage primaryStage, EventService eventService, ReservationService reservationService) {
        this.primaryStage = primaryStage;
        this.eventService = eventService;
        this.reservationService = reservationService;
        this.events = eventService.getAllEvents();
        initializeUI();
    }

    private void initializeUI() {
        setSpacing(20);
        setPadding(new Insets(30));
        setStyle("-fx-background-color: #f5f5f5");

        // Titre
        Label title = new Label("Espace Gestionnaire");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));

        // Boutons principaux
        Button addEventBtn = createActionButton("➕ Ajouter un Événement", "#4CAF50");
        addEventBtn.setOnAction(e -> showAddEventDialog());

        Button homeBtn = createActionButton("LOGOUT", "#9E9E9E");
        homeBtn.setOnAction(e -> {
            DatabaseHelper.initDatabase();

            // Création de l'écran de sélection
            LoginScreen loginScreen = new LoginScreen(primaryStage);

            primaryStage.setScene(loginScreen.getScene());
            primaryStage.setTitle("Connexion - Système de Réservation");
            primaryStage.show();
        });

        // Layout principal
        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));

        getChildren().addAll(title, addEventBtn, homeBtn, mainContent);
        refreshEvents();
    }

    private void refreshEvents() {
        this.events = eventService.getAllEvents();

        if (getChildren().size() > 4) {
            getChildren().remove(4, getChildren().size());
        }

        if (events.isEmpty()) {
            Label noEventsLabel = new Label("Aucun événement disponible");
            noEventsLabel.setStyle("-fx-font-size: 16; -fx-padding: 20;");
            getChildren().add(noEventsLabel);
            return;
        }

        VBox eventsContainer = new VBox(15);
        eventsContainer.setPadding(new Insets(20));
        eventsContainer.setStyle("-fx-background-color: #ffffff; -fx-border-radius: 10; -fx-padding: 20;");

        for (Event event : events) {
            eventsContainer.getChildren().add(createEventCard(event));
        }

        ScrollPane scrollPane = new ScrollPane(eventsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f5f5f5; -fx-border-color: #f5f5f5;");

        getChildren().add(scrollPane);
    }

    private VBox createEventCard(Event event) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: white; -fx-border-color: #E0E0E0; " +
                "-fx-border-radius: 8; -fx-background-radius: 8; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 5, 0, 0)");

        Label nameLabel = new Label(event.getName());
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(20);
        detailsGrid.setVgap(10);
        detailsGrid.add(new Label("📍 Lieu:"), 0, 0);
        detailsGrid.add(new Label(event.getLocation()), 1, 0);
        detailsGrid.add(new Label("🎭 Catégorie:"), 0, 1);
        detailsGrid.add(new Label(event.getCategory()), 1, 1);
        detailsGrid.add(new Label("🗓️ Date:"), 0, 2);
        detailsGrid.add(new Label(fmt.format(event.getDate())), 1, 2);

        VBox ticketsBox = new VBox(5);
        ticketsBox.setPadding(new Insets(10, 0, 0, 0));
        ticketsBox.getChildren().add(new Label("🎟️ Billets disponibles:"));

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

        card.getChildren().addAll(nameLabel, detailsGrid, ticketsBox);
        return card;
    }

    private void showAddEventDialog() {
        Stage dialog = new Stage();
        VBox root = new VBox(15);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #ffffff;");

        Label title = new Label("Nouvel Événement");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        TextField nameField = new TextField();
        nameField.setPromptText("Nom de l'événement");

        TextField locationField = new TextField();
        locationField.setPromptText("Lieu");

        TextField categoryField = new TextField();
        categoryField.setPromptText("Catégorie");

        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Date de l'événement");

        TextField stdTicketField = new TextField();
        stdTicketField.setPromptText("Quantité Standard");

        TextField stdPriceField = new TextField();
        stdPriceField.setPromptText("Prix Standard (DT)");
        stdPriceField.setText("20");

        TextField vipTicketField = new TextField();
        vipTicketField.setPromptText("Quantité VIP");

        TextField vipPriceField = new TextField();
        vipPriceField.setPromptText("Prix VIP (DT)");
        vipPriceField.setText("50");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");

        Button saveBtn = new Button("Enregistrer");
        saveBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        Button cancelBtn = new Button("Annuler");
        cancelBtn.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        cancelBtn.setOnAction(e -> dialog.close());

        HBox buttonsBox = new HBox(15, cancelBtn, saveBtn);
        buttonsBox.setAlignment(Pos.CENTER_RIGHT);

        saveBtn.setOnAction(e -> {
            try {
                Event newEvent = eventService.createEvent(
                        nameField.getText(),
                        locationField.getText(),
                        categoryField.getText(),
                        Date.from(datePicker.getValue().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant())
                );

                eventService.addTicketTypeToEvent(newEvent.getId(), "Standard",
                        Integer.parseInt(stdTicketField.getText()),
                        Double.parseDouble(stdPriceField.getText()));

                eventService.addTicketTypeToEvent(newEvent.getId(), "VIP",
                        Integer.parseInt(vipTicketField.getText()),
                        Double.parseDouble(vipPriceField.getText()));

                refreshEvents();
                dialog.close();
            } catch (Exception ex) {
                errorLabel.setText("Erreur: " + ex.getMessage());
            }
        });

        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(15);

        formGrid.addRow(0, new Label("Nom:"), nameField);
        formGrid.addRow(1, new Label("Lieu:"), locationField);
        formGrid.addRow(2, new Label("Catégorie:"), categoryField);
        formGrid.addRow(3, new Label("Date:"), datePicker);
        formGrid.addRow(4, new Label("Standard Qté:"), stdTicketField);
        formGrid.addRow(5, new Label("Standard Prix:"), stdPriceField);
        formGrid.addRow(6, new Label("VIP Qté:"), vipTicketField);
        formGrid.addRow(7, new Label("VIP Prix:"), vipPriceField);

        root.getChildren().addAll(title, formGrid, errorLabel, buttonsBox);

        Scene scene = new Scene(root, 450, 450);
        dialog.setScene(scene);
        dialog.setTitle("Ajouter un événement");
        dialog.show();
    }

    private Button createActionButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 5;");
        btn.setMinWidth(200);
        return btn;
    }

    public Scene createManagerScene() {
        return new Scene(this, 800, 600);
    }

    private void showAllReservations() {
        Stage reservationsStage = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        Label title = new Label("Toutes les Réservations");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        List<Reservation> allReservations = reservationService.getAllReservations();

        if (allReservations.isEmpty()) {
            root.getChildren().add(new Label("Aucune réservation enregistrée"));
        } else {
            for (Reservation res : allReservations) {
                VBox resBox = createReservationBox(res);
                root.getChildren().add(resBox);
            }
        }

        Scene scene = new Scene(root, 600, 500);
        reservationsStage.setScene(scene);
        reservationsStage.setTitle("Liste des Réservations");
        reservationsStage.show();
    }

    private VBox createReservationBox(Reservation res) {
        VBox box = new VBox(5);
        box.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-padding: 10;");

        box.getChildren().addAll(
                new Label("Événement: " + res.getEvent().getName()),
                new Label("Client: " + res.getClientName()),
                new Label("Type: " + res.getTicketType()),
                new Label("Quantité: " + res.getQuantity()),
                new Label("Prix total: " + res.getTotalPrice() + " DT")
        );
        return box;
    }
}