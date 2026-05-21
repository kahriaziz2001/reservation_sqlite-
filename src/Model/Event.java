package Model;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class Event {
    private int id;
    private String name;
    private String location;
    private String category;
    private Date date;
    private Map<String, Integer> tickets;  // Type -> Quantité disponible
    private Map<String, Double> prices;    // Type -> Prix

    // Dans Event.java
    public Event(int id, String name, String location, String category, Date date, Map<String, Integer> tickets) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.category = category;
        this.date = date;
        this.tickets = new HashMap<>(tickets);  // Copie de la map
        this.prices = new HashMap<>();
        // Définir les prix par défaut
        this.prices.put("Standard", 20.0);
        this.prices.put("VIP", 50.0);
    }

    // Méthodes pour gérer les tickets
    public void addTicketType(String type, int quantity, double price) {
        this.tickets.put(type, quantity);
        this.prices.put(type, price);
    }

    public boolean bookTickets(String type, int quantity) {
        if (!tickets.containsKey(type) || tickets.get(type) < quantity) {
            return false;
        }
        tickets.put(type, tickets.get(type) - quantity);
        return true;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getCategory() { return category; }
    public Date getDate() { return date; }
    public Map<String, Integer> getTickets() { return new HashMap<>(tickets); }
    public double getPriceForType(String type) { return prices.getOrDefault(type, 0.0); }
}