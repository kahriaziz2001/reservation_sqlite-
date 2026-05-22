import Model.Event;
import Model.Reservation;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.text.SimpleDateFormat;
import java.util.List;
import service.EventService;
import service.ReservationService;

public class EventListView extends VBox {
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy");
    private Stage primaryStage;
    private final ReservationService reservationService;
    private final EventService eventService;
    private List<Event> events;
    private final String clientName;

    public EventListView(List<Event> events, Stage primaryStage,
                         ReservationService reservationService, String clientName) {
        this.primaryStage = primaryStage;
        this.reservationService = reservationService;
        this.eventService = new EventService();
        this.clientName = clientName;
        this.events = events;
        initializeUI(events);
    }

    private void initializeUI(List<Event> events) {
        setSpacing(14);
        setPadding(new Insets(24));
        setStyle("-fx-background-color: #EEEDFE;");

        // ── Header ────────────────────────────────────────
        HBox header = new HBox(0);
        header.setAlignment(Pos.CENTER_LEFT);

        Button backBtn = createOutlineButton("← Back", "#534AB7", "#EEEDFE", "#CECBF6");
        backBtn.setOnAction(e -> {
            ClientHomeScreen clientHome = new ClientHomeScreen(
                    primaryStage, eventService, reservationService, clientName);
            primaryStage.setScene(clientHome.getScene());
        });

        Label title = new Label("Available events");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #26215C;");
        HBox.setHgrow(title, Priority.ALWAYS);
        title.setAlignment(Pos.CENTER);

        Button historyBtn = createOutlineButton("🎟 My bookings", "#085041", "#E1F5EE", "#9FE1CB");
        historyBtn.setOnAction(e -> showReservationHistory());

        header.getChildren().addAll(backBtn, title, historyBtn);
        getChildren().add(header);

        // ── Event cards ───────────────────────────────────
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-border-color: transparent;");

        VBox cardsBox = new VBox(14);
        cardsBox.setStyle("-fx-background-color: transparent;");

        for (Event event : events) {
            cardsBox.getChildren().add(createEventCard(event));
        }

        scrollPane.setContent(cardsBox);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        getChildren().add(scrollPane);
    }

    private VBox createEventCard(Event event) {
        VBox card = new VBox(0);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #CECBF6;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 12;"
        );

        // ── Card header (purple bar) ───────────────────────
        HBox cardHeader = new HBox(10);
        cardHeader.setAlignment(Pos.CENTER_LEFT);
        cardHeader.setPadding(new Insets(14, 18, 14, 18));
        cardHeader.setStyle(
                "-fx-background-color: #534AB7;" +
                        "-fx-background-radius: 12 12 0 0;"
        );

        Label nameLabel = new Label(event.getName());
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        Label catBadge = new Label(event.getCategory());
        catBadge.setStyle(
                "-fx-background-color: rgba(255,255,255,0.2);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 3 10;" +
                        "-fx-background-radius: 20;"
        );

        cardHeader.getChildren().addAll(nameLabel, catBadge);

        // ── Card body ─────────────────────────────────────
        VBox cardBody = new VBox(12);
        cardBody.setPadding(new Insets(14, 18, 16, 18));

        // Meta row (location + date)
        HBox meta = new HBox(20);
        meta.setAlignment(Pos.CENTER_LEFT);
        meta.getChildren().addAll(
                createMetaItem("📍", event.getLocation()),
                createMetaItem("📅", fmt.format(event.getDate()))
        );

        // Ticket pills row
        HBox ticketsRow = new HBox(10);
        event.getTickets().forEach((type, qty) -> {
            if (qty >= 0) {
                ticketsRow.getChildren().add(createTicketPill(event, type, qty));
            }
        });

        // Reserve button
        Button reserveBtn = new Button("Reserve tickets");
        reserveBtn.setMaxWidth(Double.MAX_VALUE);
        reserveBtn.setStyle(
                "-fx-background-color: #534AB7;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 11 0;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );
        reserveBtn.setCursor(Cursor.HAND);
        reserveBtn.setOnMouseEntered(e -> reserveBtn.setStyle(
                "-fx-background-color: #3C3489; -fx-text-fill: white; -fx-font-size: 14px;" +
                        "-fx-font-weight: bold; -fx-padding: 11 0; -fx-background-radius: 8; -fx-cursor: hand;"
        ));
        reserveBtn.setOnMouseExited(e -> reserveBtn.setStyle(
                "-fx-background-color: #534AB7; -fx-text-fill: white; -fx-font-size: 14px;" +
                        "-fx-font-weight: bold; -fx-padding: 11 0; -fx-background-radius: 8; -fx-cursor: hand;"
        ));
        reserveBtn.setOnAction(e -> showReservationDialog(event));

        cardBody.getChildren().addAll(meta, ticketsRow, reserveBtn);
        card.getChildren().addAll(cardHeader, cardBody);
        return card;
    }

    private HBox createMetaItem(String icon, String text) {
        HBox box = new HBox(6);
        box.setAlignment(Pos.CENTER_LEFT);
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 13px;");
        Label textLabel = new Label(text);
        textLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #5F5E5A;");
        box.getChildren().addAll(iconLabel, textLabel);
        return box;
    }

    private VBox createTicketPill(Event event, String type, int qty) {
        VBox pill = new VBox(3);
        pill.setPadding(new Insets(10, 14, 10, 14));
        HBox.setHgrow(pill, Priority.ALWAYS);

        boolean isVip = type.equalsIgnoreCase("VIP");
        String bg     = isVip ? "#FAEEDA" : "#EEEDFE";
        String border = isVip ? "#FAC775" : "#CECBF6";
        String typeColor  = isVip ? "#854F0B" : "#534AB7";
        String priceColor = isVip ? "#633806" : "#3C3489";
        String qtyColor   = isVip ? "#BA7517" : "#7F77DD";

        pill.setStyle(
                "-fx-background-color: " + bg + ";" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );

        Label typeLabel = new Label(type.toUpperCase());
        typeLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + typeColor + ";");

        Label priceLabel = new Label(String.format("%.2f DT", event.getPriceForType(type)));
        priceLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + priceColor + ";");

        Label qtyLabel = new Label(qty + " available");
        qtyLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " + qtyColor + ";");

        pill.getChildren().addAll(typeLabel, priceLabel, qtyLabel);
        return pill;
    }

    private void showReservationDialog(Event event) {
        Stage dialog = new Stage();
        VBox root = new VBox(16);
        root.setPadding(new Insets(28));
        root.setStyle("-fx-background-color: #EEEDFE;");

        Label title = new Label("Reserve — " + event.getName());
        title.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #26215C;");

        // Standard spinner
        VBox stdBox = createSpinnerBox("Standard",
                event.getTickets().getOrDefault("Standard", 0),
                event.getPriceForType("Standard"), "#EEEDFE", "#CECBF6", "#534AB7");
        Spinner<Integer> stdSpinner = (Spinner<Integer>) stdBox.getChildren().get(1);

        // VIP spinner
        VBox vipBox = createSpinnerBox("VIP",
                event.getTickets().getOrDefault("VIP", 0),
                event.getPriceForType("VIP"), "#FAEEDA", "#FAC775", "#854F0B");
        Spinner<Integer> vipSpinner = (Spinner<Integer>) vipBox.getChildren().get(1);

        // Total label
        Label totalLabel = new Label("Total: 0.00 DT");
        totalLabel.setStyle(
                "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #534AB7;" +
                        "-fx-background-color: white; -fx-padding: 12 16;" +
                        "-fx-border-color: #CECBF6; -fx-border-width: 1;" +
                        "-fx-border-radius: 8; -fx-background-radius: 8;"
        );

        // Live total update
        stdSpinner.valueProperty().addListener((obs, o, n) -> updateTotal(
                event, stdSpinner, vipSpinner, totalLabel));
        vipSpinner.valueProperty().addListener((obs, o, n) -> updateTotal(
                event, stdSpinner, vipSpinner, totalLabel));

        Button payBtn = new Button("Proceed to payment");
        payBtn.setMaxWidth(Double.MAX_VALUE);
        payBtn.setStyle(
                "-fx-background-color: #534AB7; -fx-text-fill: white;" +
                        "-fx-font-size: 14px; -fx-font-weight: bold;" +
                        "-fx-padding: 12 0; -fx-background-radius: 8; -fx-cursor: hand;"
        );
        payBtn.setOnAction(e -> {
            dialog.close();
            showPaymentDialog(event, stdSpinner.getValue(), vipSpinner.getValue());
        });

        root.getChildren().addAll(title, stdBox, vipBox, totalLabel, payBtn);
        dialog.setScene(new Scene(root, 400, 360));
        dialog.setTitle("Reserve tickets");
        dialog.show();
    }

    private VBox createSpinnerBox(String type, int max, double price,
                                  String bg, String border, String color) {
        VBox box = new VBox(6);
        box.setPadding(new Insets(12, 14, 12, 14));
        box.setStyle(
                "-fx-background-color: " + bg + ";" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;"
        );

        Label label = new Label(type + " — " + String.format("%.2f DT", price)
                + " · " + max + " available");
        label.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        Spinner<Integer> spinner = new Spinner<>(0, max, 0);
        spinner.setMaxWidth(Double.MAX_VALUE);

        box.getChildren().addAll(label, spinner);
        return box;
    }

    private void updateTotal(Event event, Spinner<Integer> std,
                             Spinner<Integer> vip, Label totalLabel) {
        double total = std.getValue() * event.getPriceForType("Standard")
                + vip.getValue() * event.getPriceForType("VIP");
        totalLabel.setText(String.format("Total: %.2f DT", total));
    }

    private void showPaymentDialog(Event event, int stdQty, int vipQty) {
        Stage paymentStage = new Stage();
        VBox root = new VBox(14);
        root.setPadding(new Insets(28));
        root.setStyle("-fx-background-color: #EEEDFE;");

        Label title = new Label("Confirm payment");
        title.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #26215C;");

        Label clientLabel = new Label("Booking as: " + clientName);
        clientLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #7F77DD;");

        // Payment fields
        TextField cardField    = createStyledField("Card number");
        TextField expiryField  = createStyledField("Expiry (MM/YY)");
        PasswordField cvvField = new PasswordField();
        cvvField.setPromptText("CVV");
        cvvField.setStyle(fieldStyle());

        // Order summary card
        VBox summary = new VBox(6);
        summary.setPadding(new Insets(14));
        summary.setStyle(
                "-fx-background-color: white; -fx-border-color: #CECBF6;" +
                        "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;"
        );

        double stdPrice = event.getPriceForType("Standard");
        double vipPrice = event.getPriceForType("VIP");
        double grandTotal = stdQty * stdPrice + vipQty * vipPrice;

        if (stdQty > 0) {
            summary.getChildren().add(summaryRow(
                    "Standard × " + stdQty,
                    String.format("%.2f DT", stdQty * stdPrice)));
        }
        if (vipQty > 0) {
            summary.getChildren().add(summaryRow(
                    "VIP × " + vipQty,
                    String.format("%.2f DT", vipQty * vipPrice)));
        }

        // Divider
        Region divider = new Region();
        divider.setStyle("-fx-background-color: #CECBF6; -fx-pref-height: 1;");
        summary.getChildren().add(divider);

        HBox totalRow = summaryRow("Total", String.format("%.2f DT", grandTotal));
        ((Label) totalRow.getChildren().get(0))
                .setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #26215C;");
        ((Label) totalRow.getChildren().get(1))
                .setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #534AB7;");
        summary.getChildren().add(totalRow);

        Button confirmBtn = new Button("Confirm payment");
        confirmBtn.setMaxWidth(Double.MAX_VALUE);
        confirmBtn.setStyle(
                "-fx-background-color: #534AB7; -fx-text-fill: white;" +
                        "-fx-font-size: 14px; -fx-font-weight: bold;" +
                        "-fx-padding: 12 0; -fx-background-radius: 8; -fx-cursor: hand;"
        );
        confirmBtn.setOnAction(e -> {
            if (stdQty > 0)
                reservationService.bookTicket(event, "Standard", stdQty, clientName, cardField.getText());
            if (vipQty > 0)
                reservationService.bookTicket(event, "VIP", vipQty, clientName, cardField.getText());
            paymentStage.close();
            showConfirmation(event, stdQty, vipQty, grandTotal);
        });

        root.getChildren().addAll(
                title, clientLabel,
                cardField, expiryField, cvvField,
                summary, confirmBtn
        );

        paymentStage.setScene(new Scene(root, 420, 480));
        paymentStage.setTitle("Payment");
        paymentStage.show();
    }

    private HBox summaryRow(String left, String right) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        Label l = new Label(left);
        l.setStyle("-fx-font-size: 13px; -fx-text-fill: #5F5E5A;");
        HBox.setHgrow(l, Priority.ALWAYS);
        Label r = new Label(right);
        r.setStyle("-fx-font-size: 13px; -fx-text-fill: #534AB7; -fx-font-weight: bold;");
        row.getChildren().addAll(l, r);
        return row;
    }

    private void showConfirmation(Event event, int stdQty, int vipQty, double total) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Booking confirmed");
        alert.setHeaderText("Thank you for your booking!");

        VBox content = new VBox(6);
        content.getChildren().addAll(
                new Label("Event: " + event.getName()),
                new Label("Location: " + event.getLocation()),
                new Label("Date: " + fmt.format(event.getDate()))
        );
        if (stdQty > 0) content.getChildren().add(new Label("Standard: " + stdQty + " ticket(s)"));
        if (vipQty > 0) content.getChildren().add(new Label("VIP: " + vipQty + " ticket(s)"));
        content.getChildren().add(new Label(String.format("Total paid: %.2f DT", total)));

        alert.getDialogPane().setContent(content);
        alert.showAndWait();

        // Refresh event list from DB
        List<Event> updated = eventService.getAllEvents();
        EventListView fresh = new EventListView(
                updated, primaryStage, reservationService, clientName);
        primaryStage.setScene(fresh.createScene());
    }

    private void showReservationHistory() {
        Stage historyStage = new Stage();
        VBox root = new VBox(12);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #EEEDFE;");

        Label title = new Label("My reservations");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #26215C;");
        root.getChildren().add(title);

        List<Reservation> list = reservationService.getClientReservations(clientName);

        if (list.isEmpty()) {
            Label empty = new Label("No reservations yet.");
            empty.setStyle("-fx-text-fill: #888780; -fx-font-size: 14px;");
            root.getChildren().add(empty);
        } else {
            for (Reservation res : list) {
                VBox card = new VBox(6);
                card.setPadding(new Insets(14));
                card.setStyle(
                        "-fx-background-color: white; -fx-border-color: #CECBF6;" +
                                "-fx-border-width: 1; -fx-border-radius: 10; -fx-background-radius: 10;"
                );
                Label name = new Label(res.getEvent().getName());
                name.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #26215C;");

                Label typeBadge = new Label(res.getTicketType());
                typeBadge.setStyle(
                        "-fx-background-color: #EEEDFE; -fx-text-fill: #534AB7;" +
                                "-fx-border-color: #CECBF6; -fx-border-width: 1;" +
                                "-fx-border-radius: 20; -fx-background-radius: 20;" +
                                "-fx-padding: 2 10; -fx-font-size: 11px; -fx-font-weight: bold;"
                );
                Label qty   = new Label("Qty: " + res.getQuantity());
                qty.setStyle("-fx-font-size: 13px; -fx-text-fill: #5F5E5A;");
                Label price = new Label(String.format("%.2f DT", res.getTotalPrice()));
                price.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #534AB7;");
                Label date  = new Label(res.getReservationDate());
                date.setStyle("-fx-font-size: 11px; -fx-text-fill: #888780;");

                card.getChildren().addAll(name, typeBadge, qty, price, date);
                root.getChildren().add(card);
            }
        }

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #EEEDFE; -fx-border-color: transparent;");
        historyStage.setScene(new Scene(scroll, 460, 500));
        historyStage.setTitle("My Reservations");
        historyStage.show();
    }

    // ── Helpers ───────────────────────────────────────────
    private Button createOutlineButton(String text, String color, String bg, String border) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-background-color: " + bg + ";" +
                        "-fx-text-fill: " + color + ";" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;" +
                        "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 8 14; -fx-cursor: hand;"
        );
        return btn;
    }

    private TextField createStyledField(String placeholder) {
        TextField f = new TextField();
        f.setPromptText(placeholder);
        f.setStyle(fieldStyle());
        return f;
    }

    private String fieldStyle() {
        return "-fx-background-color: white; -fx-border-color: #CECBF6;" +
                "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;" +
                "-fx-padding: 10 14; -fx-font-size: 14px; -fx-text-fill: #26215C;";
    }

    public Scene createScene() {
        return new Scene(this, 800, 600);
    }
}