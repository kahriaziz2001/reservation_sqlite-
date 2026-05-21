import javafx.application.Application;
import javafx.stage.Stage;
import java.util.List;
import Model.Event;
import service.EventService;
import service.ReservationService;
import java.util.Date;
import java.util.Calendar;

public class MainApp extends Application {
    private EventService eventService;
    private ReservationService reservationService;

    @Override
    public void start(Stage primaryStage) {
        // Initialisation des services
        this.eventService = new EventService();
        this.reservationService = new ReservationService(eventService);
        eventService.loadSampleData();

        // Création de l'écran de sélection
        SelectionScreen selectionScreen = new SelectionScreen(
                primaryStage,
                eventService,
                reservationService
        );

        primaryStage.setScene(selectionScreen.getScene());
        primaryStage.setTitle("Système de Réservation");
        primaryStage.show();
    }

    public List<Event> loadSampleEvents() {
        // Utilise l'eventService déjà initialisé
        if (eventService == null) {
            eventService = new EventService();
        }

        // Événement 1 - Concert
        Event e1 = eventService.createEvent("Concert de Musique Andalouse", "Tunis", "Concert", new Date());
        eventService.addTicketTypeToEvent(e1.getId(), "Standard", 200, 15.0);
        eventService.addTicketTypeToEvent(e1.getId(), "VIP", 30, 40.0);

        // Événement 2 - Théâtre
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 3);
        Event e2 = eventService.createEvent("Pièce de Théâtre: Carthage", "Sousse", "Théâtre", cal.getTime());
        eventService.addTicketTypeToEvent(e2.getId(), "Standard", 150, 10.0);
        eventService.addTicketTypeToEvent(e2.getId(), "VIP", 20, 30.0);

        return eventService.getAllEvents();
    }

    public static void main(String[] args) {
        launch(args);
    }
}