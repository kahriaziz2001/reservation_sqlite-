package service;

import Model.Event;
import database.DatabaseHelper;

import java.sql.*;
import java.util.*;
import java.util.Date;

public class EventService {

    public EventService() {
        DatabaseHelper.initDatabase();
    }

    // Créer un nouvel événement
    public Event createEvent(String name, String location, String category, Date date) {
        String sql = "INSERT INTO events (name, location, category, date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, location);
            ps.setString(3, category);
            ps.setLong(4, date.getTime());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int id = keys.getInt(1);
                // tickets par défaut à 0
                Map<String, Integer> defaultTickets = new HashMap<>();
                defaultTickets.put("Standard", 0);
                defaultTickets.put("VIP", 0);
                return new Event(id, name, location, category, date, defaultTickets);
            }
        } catch (SQLException e) {
            System.err.println("Erreur createEvent: " + e.getMessage());
        }
        return null;
    }

    // Ajouter un type de ticket à un événement
    public void addTicketTypeToEvent(int eventId, String type, int quantity, double price) {
        // Vérifie si ce type existe déjà pour cet événement
        String checkSql = "SELECT id FROM tickets WHERE event_id = ? AND type = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement check = conn.prepareStatement(checkSql)) {

            check.setInt(1, eventId);
            check.setString(2, type);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                // Mettre à jour
                String updateSql = "UPDATE tickets SET quantity = ?, price = ? WHERE event_id = ? AND type = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setInt(1, quantity);
                    ps.setDouble(2, price);
                    ps.setInt(3, eventId);
                    ps.setString(4, type);
                    ps.executeUpdate();
                }
            } else {
                // Insérer
                String insertSql = "INSERT INTO tickets (event_id, type, quantity, price) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setInt(1, eventId);
                    ps.setString(2, type);
                    ps.setInt(3, quantity);
                    ps.setDouble(4, price);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur addTicketType: " + e.getMessage());
        }

        // Mettre à jour l'objet Event en mémoire si besoin — non nécessaire ici car on relit depuis DB
    }

    // Trouver un événement par ID
    public Optional<Event> getEventById(int id) {
        return getAllEvents().stream().filter(e -> e.getId() == id).findFirst();
    }

    // Récupérer tous les événements depuis SQLite
    public List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events";

        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String location = rs.getString("location");
                String category = rs.getString("category");
                Date date = new Date(rs.getLong("date"));

                Map<String, Integer> tickets = getTicketsForEvent(conn, id);
                Map<String, Double> prices = getPricesForEvent(conn, id);

                Event event = new Event(id, name, location, category, date, tickets);
                // Injecter les prix réels depuis la DB
                prices.forEach((type, price) -> event.addTicketType(type, tickets.getOrDefault(type, 0), price));

                events.add(event);
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAllEvents: " + e.getMessage());
        }
        return events;
    }

    private Map<String, Integer> getTicketsForEvent(Connection conn, int eventId) throws SQLException {
        Map<String, Integer> tickets = new HashMap<>();
        String sql = "SELECT type, quantity FROM tickets WHERE event_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tickets.put(rs.getString("type"), rs.getInt("quantity"));
            }
        }
        return tickets;
    }

    private Map<String, Double> getPricesForEvent(Connection conn, int eventId) throws SQLException {
        Map<String, Double> prices = new HashMap<>();
        String sql = "SELECT type, price FROM tickets WHERE event_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                prices.put(rs.getString("type"), rs.getDouble("price"));
            }
        }
        return prices;
    }

    // Décrémente le ticket dans la DB après réservation
    public boolean decrementTicket(int eventId, String type, int qty) {
        String checkSql = "SELECT quantity FROM tickets WHERE event_id = ? AND type = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement check = conn.prepareStatement(checkSql)) {

            check.setInt(1, eventId);
            check.setString(2, type);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                int available = rs.getInt("quantity");
                if (available < qty) return false;

                String updateSql = "UPDATE tickets SET quantity = quantity - ? WHERE event_id = ? AND type = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setInt(1, qty);
                    ps.setInt(2, eventId);
                    ps.setString(3, type);
                    ps.executeUpdate();
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur decrementTicket: " + e.getMessage());
        }
        return false;
    }

    // Charger données exemple seulement si la DB est vide
    public void loadSampleData() {
        String countSql = "SELECT COUNT(*) FROM events";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {

            if (rs.next() && rs.getInt(1) > 0) return; // Déjà des données

        } catch (SQLException e) {
            System.err.println("Erreur check count: " + e.getMessage());
        }

        Event e1 = createEvent("Cinéma Paradiso", "Tunis", "Cinéma", new Date());
        if (e1 != null) {
            addTicketTypeToEvent(e1.getId(), "Standard", 100, 20.0);
            addTicketTypeToEvent(e1.getId(), "VIP", 10, 50.0);
        }

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 1);
        Event e2 = createEvent("Théâtre Romantique", "Sfax", "Théâtre", cal.getTime());
        if (e2 != null) {
            addTicketTypeToEvent(e2.getId(), "Standard", 80, 20.0);
            addTicketTypeToEvent(e2.getId(), "VIP", 5, 50.0);
        }
    }
}
