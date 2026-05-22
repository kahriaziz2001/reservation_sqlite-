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
import service.EventService;
import service.ReservationService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class ManagerView extends VBox {
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy");
    private final Stage primaryStage;
    private final EventService eventService;
    private final ReservationService reservationService;

    public ManagerView(Stage primaryStage, EventService eventService,
                       ReservationService reservationService) {
        this.primaryStage = primaryStage;
        this.eventService = eventService;
        this.reservationService = reservationService;
        initializeUI();
    }

    private void initializeUI() {
        setSpacing(0);
        setPadding(new Insets(24));
        setStyle("-fx-background-color: #EEEDFE;");

        // ── Header ────────────────────────────────────────
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(header, new Insets(0, 0, 20, 0));

        VBox titleBlock = new VBox(2);
        Label title = new Label("Manager dashboard");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #26215C;");
        Label sub = new Label("Manage events and track revenue");
        sub.setStyle("-fx-font-size: 12px; -fx-text-fill: #7F77DD;");
        titleBlock.getChildren().addAll(title, sub);
        HBox.setHgrow(titleBlock, Priority.ALWAYS);

        Button addBtn = createHeaderButton("+ Add event", "#534AB7", "white", "#534AB7");
        addBtn.setOnAction(e -> showAddEventDialog());

        Button revenueBtn = createHeaderButton("Revenue", "#E1F5EE", "#085041", "#9FE1CB");
        revenueBtn.setOnAction(e -> showTotalRevenue());

        Button logoutBtn = createHeaderButton("Sign out", "#F1EFE8", "#444441", "#D3D1C7");
        logoutBtn.setOnAction(e -> {
            LoginScreen loginScreen = new LoginScreen(primaryStage);
            primaryStage.setScene(loginScreen.getScene());
        });

        header.getChildren().addAll(titleBlock, addBtn, revenueBtn, logoutBtn);
        getChildren().add(header);

        // ── Stats row ─────────────────────────────────────
        getChildren().add(buildStatsRow());
        VBox.setMargin(getChildren().get(1), new Insets(0, 0, 20, 0));

        // ── Events list ───────────────────────────────────
        refreshEvents();
    }

    private HBox buildStatsRow() {
        int totalEvents       = eventService.getAllEvents().size();
        int totalReservations = reservationService.getAllReservations().size();
        double totalRevenue   = reservationService.getTotalRevenue();

        HBox row = new HBox(12);
        row.getChildren().addAll(
                createStatCard("Total events",       String.valueOf(totalEvents)),
                createStatCard("Reservations",        String.valueOf(totalReservations)),
                createStatCard("Revenue",             String.format("%.0f DT", totalRevenue))
        );
        return row;
    }

    private VBox createStatCard(String label, String value) {
        VBox card = new VBox(4);
        card.setPadding(new Insets(14, 16, 14, 16));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #CECBF6;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );
        HBox.setHgrow(card, Priority.ALWAYS);

        Label l = new Label(label.toUpperCase());
        l.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #7F77DD;");

        Label v = new Label(value);
        v.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #26215C;");

        card.getChildren().addAll(l, v);
        return card;
    }

    private void refreshEvents() {
        // Remove everything after header (index 0) and stats (index 1)
        if (getChildren().size() > 2) {
            getChildren().remove(2, getChildren().size());
        }

        List<Event> events = eventService.getAllEvents();

        if (events.isEmpty()) {
            Label empty = new Label("No events yet. Click \"+ Add event\" to create one.");
            empty.setStyle("-fx-text-fill: #888780; -fx-font-size: 14px; -fx-padding: 20 0;");
            getChildren().add(empty);
            return;
        }

        VBox eventsBox = new VBox(12);
        ScrollPane scroll = new ScrollPane(eventsBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        for (Event event : events) {
            eventsBox.getChildren().add(createEventCard(event));
        }

        getChildren().add(scroll);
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

        // ── Card header ───────────────────────────────────
        HBox cardHeader = new HBox(10);
        cardHeader.setAlignment(Pos.CENTER_LEFT);
        cardHeader.setPadding(new Insets(14, 18, 14, 18));
        cardHeader.setStyle(
                "-fx-background-color: #534AB7;" +
                        "-fx-background-radius: 12 12 0 0;"
        );

        Label nameLabel = new Label(event.getName());
        nameLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: white;");
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        Label catBadge = new Label(event.getCategory());
        catBadge.setStyle(
                "-fx-background-color: rgba(255,255,255,0.2);" +
                        "-fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold;" +
                        "-fx-padding: 3 10; -fx-background-radius: 20;"
        );
        cardHeader.getChildren().addAll(nameLabel, catBadge);

        // ── Card body ─────────────────────────────────────
        VBox cardBody = new VBox(12);
        cardBody.setPadding(new Insets(14, 18, 16, 18));

        // Meta row
        HBox meta = new HBox(20);
        meta.setAlignment(Pos.CENTER_LEFT);
        meta.getChildren().addAll(
                createMetaItem("📍", event.getLocation()),
                createMetaItem("📅", fmt.format(event.getDate()))
        );

        // Ticket pills
        HBox ticketsRow = new HBox(10);
        event.getTickets().forEach((type, qty) ->
                ticketsRow.getChildren().add(createTicketPill(event, type, qty))
        );

        cardBody.getChildren().addAll(meta, ticketsRow);
        card.getChildren().addAll(cardHeader, cardBody);
        return card;
    }

    private HBox createMetaItem(String icon, String text) {
        HBox box = new HBox(6);
        box.setAlignment(Pos.CENTER_LEFT);
        Label i = new Label(icon);
        i.setStyle("-fx-font-size: 13px;");
        Label t = new Label(text);
        t.setStyle("-fx-font-size: 12px; -fx-text-fill: #5F5E5A;");
        box.getChildren().addAll(i, t);
        return box;
    }

    private VBox createTicketPill(Event event, String type, int qty) {
        VBox pill = new VBox(3);
        pill.setPadding(new Insets(10, 14, 10, 14));
        HBox.setHgrow(pill, Priority.ALWAYS);

        boolean isVip  = type.equalsIgnoreCase("VIP");
        String bg      = isVip ? "#FAEEDA" : "#EEEDFE";
        String border  = isVip ? "#FAC775" : "#CECBF6";
        String typeCol = isVip ? "#854F0B" : "#534AB7";
        String priceCol= isVip ? "#633806" : "#3C3489";
        String qtyCol  = isVip ? "#BA7517" : "#7F77DD";

        pill.setStyle(
                "-fx-background-color: " + bg + ";" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;"
        );

        Label typeLabel  = new Label(type.toUpperCase());
        typeLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + typeCol + ";");

        Label priceLabel = new Label(String.format("%.2f DT", event.getPriceForType(type)));
        priceLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + priceCol + ";");

        Label qtyLabel   = new Label(qty + " remaining");
        qtyLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " + qtyCol + ";");

        pill.getChildren().addAll(typeLabel, priceLabel, qtyLabel);
        return pill;
    }

    // ── Add event dialog ──────────────────────────────────
    private void showAddEventDialog() {
        Stage dialog = new Stage();
        VBox root = new VBox(14);
        root.setPadding(new Insets(28));
        root.setStyle("-fx-background-color: #EEEDFE;");

        Label title = new Label("New event");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #26215C;");

        TextField nameField     = createField("Event name");
        TextField locationField = createField("Location");
        TextField categoryField = createField("Category");
        DatePicker datePicker   = new DatePicker();
        datePicker.setPromptText("Event date");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setStyle(fieldStyle());

        // Ticket section
        Label ticketTitle = new Label("Tickets");
        ticketTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #534AB7;");

        GridPane ticketGrid = new GridPane();
        ticketGrid.setHgap(12);
        ticketGrid.setVgap(10);
        ticketGrid.setStyle(
                "-fx-background-color: white; -fx-border-color: #CECBF6;" +
                        "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;" +
                        "-fx-padding: 14;"
        );

        TextField stdQtyField   = createField("Qty");
        TextField stdPriceField = createField("Price (DT)");
        stdPriceField.setText("20");
        TextField vipQtyField   = createField("Qty");
        TextField vipPriceField = createField("Price (DT)");
        vipPriceField.setText("50");

        ticketGrid.add(new Label(""), 0, 0);
        ticketGrid.add(styledGridLabel("Quantity"), 1, 0);
        ticketGrid.add(styledGridLabel("Price"), 2, 0);

        ticketGrid.add(styledGridLabel("Standard"), 0, 1);
        ticketGrid.add(stdQtyField, 1, 1);
        ticketGrid.add(stdPriceField, 2, 1);

        ticketGrid.add(styledGridLabel("VIP"), 0, 2);
        ticketGrid.add(vipQtyField, 1, 2);
        ticketGrid.add(vipPriceField, 2, 2);

        GridPane.setHgrow(stdQtyField, Priority.ALWAYS);
        GridPane.setHgrow(vipQtyField, Priority.ALWAYS);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #E24B4A; -fx-font-size: 12px;");

        Button saveBtn = new Button("Save event");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setStyle(
                "-fx-background-color: #534AB7; -fx-text-fill: white;" +
                        "-fx-font-size: 14px; -fx-font-weight: bold;" +
                        "-fx-padding: 12 0; -fx-background-radius: 8; -fx-cursor: hand;"
        );

        saveBtn.setOnAction(e -> {
            try {
                if (nameField.getText().isEmpty() || datePicker.getValue() == null) {
                    errorLabel.setText("Name and date are required.");
                    return;
                }
                Event newEvent = eventService.createEvent(
                        nameField.getText(),
                        locationField.getText(),
                        categoryField.getText(),
                        Date.from(datePicker.getValue()
                                .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant())
                );
                eventService.addTicketTypeToEvent(newEvent.getId(), "Standard",
                        Integer.parseInt(stdQtyField.getText()),
                        Double.parseDouble(stdPriceField.getText()));
                eventService.addTicketTypeToEvent(newEvent.getId(), "VIP",
                        Integer.parseInt(vipQtyField.getText()),
                        Double.parseDouble(vipPriceField.getText()));

                refreshEvents();
                dialog.close();
            } catch (Exception ex) {
                errorLabel.setText("Error: " + ex.getMessage());
            }
        });

        root.getChildren().addAll(
                title, nameField, locationField, categoryField, datePicker,
                ticketTitle, ticketGrid, errorLabel, saveBtn
        );

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #EEEDFE; -fx-border-color: transparent;");
        dialog.setScene(new Scene(scroll, 440, 560));
        dialog.setTitle("Add event");
        dialog.show();
    }

    // ── Revenue dialog ────────────────────────────────────
    private void showTotalRevenue() {
        Stage stage = new Stage();
        VBox root = new VBox(14);
        root.setPadding(new Insets(28));
        root.setStyle("-fx-background-color: #EEEDFE;");

        Label title = new Label("Revenue overview");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #26215C;");

        double totalRevenue = reservationService.getTotalRevenue();

        // Big total card
        VBox totalCard = new VBox(4);
        totalCard.setPadding(new Insets(20));
        totalCard.setStyle(
                "-fx-background-color: #534AB7; -fx-background-radius: 12;" +
                        "-fx-border-radius: 12;"
        );
        Label totalLbl = new Label("TOTAL REVENUE");
        totalLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #CECBF6;");
        Label totalVal = new Label(String.format("%.2f DT", totalRevenue));
        totalVal.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: white;");
        totalCard.getChildren().addAll(totalLbl, totalVal);

        // Per event breakdown
        Label breakTitle = new Label("By event");
        breakTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #534AB7;");

        VBox breakdown = new VBox(8);
        Map<String, Double> perEvent = reservationService.getRevenuePerEvent();

        if (perEvent.isEmpty()) {
            breakdown.getChildren().add(new Label("No reservations yet."));
        } else {
            perEvent.forEach((eventName, revenue) -> {
                HBox row = new HBox(10);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(12, 16, 12, 16));
                row.setStyle(
                        "-fx-background-color: white; -fx-border-color: #CECBF6;" +
                                "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;"
                );

                Label nameLbl = new Label(eventName);
                nameLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #26215C; -fx-font-weight: bold;");
                HBox.setHgrow(nameLbl, Priority.ALWAYS);

                Label revLbl = new Label(String.format("%.2f DT", revenue));
                revLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #534AB7;");

                row.getChildren().addAll(nameLbl, revLbl);
                breakdown.getChildren().add(row);
            });
        }

        root.getChildren().addAll(title, totalCard, breakTitle, breakdown);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #EEEDFE; -fx-border-color: transparent;");
        stage.setScene(new Scene(scroll, 440, 480));
        stage.setTitle("Revenue");
        stage.show();
    }

    // ── Helpers ───────────────────────────────────────────
    private Button createHeaderButton(String text, String bg, String fg, String border) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-background-color: " + bg + ";" +
                        "-fx-text-fill: " + fg + ";" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;" +
                        "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 9 16; -fx-cursor: hand;"
        );
        btn.setCursor(Cursor.HAND);
        return btn;
    }

    private TextField createField(String placeholder) {
        TextField f = new TextField();
        f.setPromptText(placeholder);
        f.setMaxWidth(Double.MAX_VALUE);
        f.setStyle(fieldStyle());
        return f;
    }

    private String fieldStyle() {
        return "-fx-background-color: white; -fx-border-color: #CECBF6;" +
                "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;" +
                "-fx-padding: 10 14; -fx-font-size: 13px; -fx-text-fill: #26215C;";
    }

    private Label styledGridLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #534AB7;");
        return l;
    }

    public Scene createManagerScene() {
        return new Scene(this, 800, 600);
    }
}