import Model.Event;
import Model.Reservation;
import service.EventService;
import service.ReservationService;
import java.text.SimpleDateFormat;
import java.util.*;


public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public static void main(String[] args) {

        EventService eventService = new EventService();
        List<Event> events = loadSampleEvents();
        for (Event event : events) {
            // Ajouter chaque événement au service
            eventService.createEvent(event.getName(), event.getLocation(),
                    event.getCategory(), event.getDate());
            // Ajouter les tickets si nécessaire
            event.getTickets().forEach((type, qty) -> {
                eventService.addTicketTypeToEvent(event.getId(), type, qty,
                        type.equals("VIP") ? 50.0 : 20.0);
            });
        }
        ReservationService service = new ReservationService(eventService);


        while (true) {
            System.out.println("\n=== MENU DES ÉVÉNEMENTS ===");
            for (Event e : events) {
                System.out.printf("%d) %s | Lieu : %s | Catégorie : %s | Date : %s%n",
                        e.getId(), e.getName(), e.getLocation(), e.getCategory(), fmt.format(e.getDate()));
            }
            System.out.println("0) Quitter");
            System.out.print("Sélectionnez un événement (numéro) : ");
            int choice = Integer.parseInt(sc.nextLine().trim());
            if (choice == 0) {
                System.out.println("Au revoir !");
                break;
            }
            Optional<Event> opt = events.stream().filter(e -> e.getId() == choice).findFirst();
            if (opt.isEmpty()) {
                System.out.println("Choix invalide, réessayez.");
                continue;
            }
            handleReservation(opt.get(), service);
        }
    }

    private static List<Event> loadSampleEvents() {
        List<Event> list = new ArrayList<>();
        Map<String, Integer> t1 = new HashMap<>();
        t1.put("Standard", 100);
        t1.put("VIP", 10);
        list.add(new Event(1, "Cinéma Paradiso", "Tunis", "Cinéma", new Date(), t1));

        Map<String, Integer> t2 = new HashMap<>();
        t2.put("Standard", 80);
        t2.put("VIP", 5);
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 1);
        list.add(new Event(2, "Théâtre Romantique", "Sfax", "Théâtre", cal.getTime(), t2));

        return list;
    }

    private static void handleReservation(Event event, ReservationService service) {
        System.out.println("\n--- Détails de l'événement ---");
        System.out.printf("Nom : %s%nLieu : %s%nCatégorie : %s%nDate : %s%n",
                event.getName(), event.getLocation(), event.getCategory(), fmt.format(event.getDate()));

        Map<String, Integer> tickets = event.getTickets();
        System.out.println("Billets disponibles :");
        System.out.printf("- Standard : %d billets (20€ chacun)%n", tickets.getOrDefault("Standard", 0));
        System.out.printf("- VIP      : %d billets (50€ chacun)%n", tickets.getOrDefault("VIP", 0));

        System.out.print("Quantité Standard : ");
        int stdQty = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Quantité VIP      : ");
        int vipQty = Integer.parseInt(sc.nextLine().trim());

        double total = stdQty * 20 + vipQty * 50;

        if (stdQty == 0 && vipQty == 0) {
            System.out.println("Aucun billet sélectionné, retour au menu.");
            return;
        }

        System.out.printf("Montant total à payer : %.2f€%n", total);
        System.out.println("1) Continuer vers le paiement");
        System.out.println("2) Retour à la liste des événements");
        System.out.print("Votre choix : ");
        int nextStep = Integer.parseInt(sc.nextLine().trim());

        if (nextStep == 2) {
            System.out.println("Retour au menu principal...");
            return;
        }

        // Étape de paiement
        System.out.println("\n--- Informations de paiement ---");
        System.out.print("Nom du titulaire : ");
        String cardHolder = sc.nextLine().trim();
        System.out.print("Numéro de carte  : ");
        String cardNumber = sc.nextLine().trim();

        try {
            Reservation resStd = null, resVip = null;
            if (stdQty > 0) {
                Optional<Reservation> stdRes = service.bookTicket(event, "Standard", stdQty, cardHolder, cardNumber);
                if (stdRes.isPresent()) {
                    resStd = stdRes.get();
                }            }
            if (vipQty > 0) {
                Optional<Reservation> stdRes = service.bookTicket(event, "VIP", stdQty, cardHolder, cardNumber);
                if (stdRes.isPresent()) {
                    resStd = stdRes.get();
                }            }

            System.out.println("\n✅ PAIEMENT RÉUSSI !");
            if (resStd != null) System.out.printf("Standard : %d × 20DT = %.2f€%n",
                    resStd.getQuantity(), resStd.getTotalPrice());
            if (resVip != null) System.out.printf("VIP      : %d × 50DT = %.2f€%n",
                    resVip.getQuantity(), resVip.getTotalPrice());
            System.out.printf("Total payé : %.2fDT%n", total);
            System.out.println("Merci pour votre achat, " + cardHolder + " !");
        } catch (IllegalArgumentException ex) {
            System.err.println("❌ Erreur de réservation : " + ex.getMessage());
        }
    }
}
