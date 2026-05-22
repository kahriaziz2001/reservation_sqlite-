import database.DatabaseHelper;
import javafx.application.Application;
import javafx.stage.Stage;
import java.util.List;
import Model.Event;
import service.EventService;
import service.ReservationService;


public class MainApp extends Application {
    private EventService eventService;
    private ReservationService reservationService;

    @Override
    public void start(Stage primaryStage) {
        // Initialisation des services
        this.eventService = new EventService();
        this.reservationService = new ReservationService(eventService);

        DatabaseHelper.initDatabase();

        // Création de l'écran de sélection
        LoginScreen loginScreen = new LoginScreen(primaryStage);

        primaryStage.setScene(loginScreen.getScene());
        primaryStage.setTitle("Connexion - Système de Réservation");
        primaryStage.show();
    }

    public List<Event> loadSampleEvents() {
        // Utilise l'eventService déjà initialisé
        if (eventService == null) {
            eventService = new EventService();
        }

        return eventService.getAllEvents();
    }

    public static void main(String[] args) {
        launch(args);
    }
}