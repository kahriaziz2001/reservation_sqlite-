package Model;

import java.text.SimpleDateFormat;
import java.util.Date;


public class Reservation {
    private static int nextId = 1;

    private int id;
    private Event event;
    private String ticketType;
    private int quantity;
    private double totalPrice;
    private String clientName;
    private String reservationDate;

    public Reservation(int id, Event event, String ticketType, int quantity,
                       String clientName) {
        this.id = id;
        this.event = event;
        this.ticketType = ticketType;
        this.quantity = quantity;
        this.totalPrice = event.getPriceForType(ticketType) * quantity;
        this.clientName = clientName;
        this.reservationDate = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
    }

    // Getters
    public int getId() { return id; }
    public Event getEvent() { return event; }
    public String getTicketType() { return ticketType; }
    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
    public String getClientName() { return clientName; }
    public String getReservationDate() { return reservationDate; }
}