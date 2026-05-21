import Model.Event;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.util.List;
import service.EventService;
import service.ReservationService;

public class SelectionScreen {
    private final Stage primaryStage;
    private final EventService eventService;
    private final ReservationService reservationService;

    public SelectionScreen(Stage primaryStage, EventService eventService, ReservationService reservationService) {
        this.primaryStage = primaryStage;
        this.eventService = eventService;
        this.reservationService = reservationService;
    }

    public Scene getScene() {
        VBox root = new VBox(30);
        root.setStyle("-fx-alignment: center; -fx-padding: 50; -fx-background-color: #f0f0f0");

        Text title = new Text("Bienvenue dans le système de réservation");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        title.setStyle("-fx-fill: #333333");

        Button clientBtn = createSelectionButton("CLIENT", "#4CAF50");
        clientBtn.setOnAction(e -> showClientHome());

        Button managerBtn = createSelectionButton("GESTIONNAIRE", "#2196F3");
        managerBtn.setOnAction(e -> showManagerView());

        root.getChildren().addAll(title, clientBtn, managerBtn);
        return new Scene(root, 800, 600);
    }

    private Button createSelectionButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                "-fx-font-size: 18px; -fx-font-weight: bold; -fx-padding: 20 40;");
        btn.setMinWidth(250);
        return btn;
    }

    private void showClientHome() {
        ClientHomeScreen clientHome = new ClientHomeScreen(primaryStage, eventService, reservationService);
        primaryStage.setScene(clientHome.getScene());
    }

    private void showClientView() {
        List<Event> events = eventService.getAllEvents();
        EventListView eventListView = new EventListView(events, primaryStage, reservationService);
        primaryStage.setScene(eventListView.createScene());
    }

    private void showManagerView() {
        ManagerView managerView = new ManagerView(primaryStage, eventService, reservationService);
        primaryStage.setScene(managerView.createManagerScene());
    }
}