package service;

import Model.Event;
import Model.Reservation;
import database.DatabaseHelper;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;

public class ReservationService {

    private final EventService eventService;
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public ReservationService(EventService eventService) {
        this.eventService = eventService;
    }

    public Optional<Reservation> bookTicket(Event event, String type, int quantity,
                                             String clientName, String cardNumber) {
        // Décrémente dans la DB
        if (!eventService.decrementTicket(event.getId(), type, quantity)) {
            return Optional.empty();
        }

        double price = event.getPriceForType(type);
        double totalPrice = price * quantity;
        String reservationDate = fmt.format(new Date());

        String sql = "INSERT INTO reservations (event_id, ticket_type, quantity, total_price, client_name, reservation_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, event.getId());
            ps.setString(2, type);
            ps.setInt(3, quantity);
            ps.setDouble(4, totalPrice);
            ps.setString(5, clientName);
            ps.setString(6, reservationDate);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int newId = keys.getInt(1);
                Reservation reservation = new Reservation(newId, event, type, quantity, clientName);
                return Optional.of(reservation);
            }
        } catch (SQLException e) {
            System.err.println("Erreur bookTicket: " + e.getMessage());
        }
        return Optional.empty();
    }

    public boolean cancelReservation(int reservationId) {
        String sql = "DELETE FROM reservations WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur cancelReservation: " + e.getMessage());
        }
        return false;
    }

    public List<Reservation> getClientReservations(String clientName) {
        List<Reservation> result = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE LOWER(client_name) = LOWER(?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clientName);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                buildReservation(rs).ifPresent(result::add);
            }
        } catch (SQLException e) {
            System.err.println("Erreur getClientReservations: " + e.getMessage());
        }
        return result;
    }

    public List<Reservation> getAllReservations() {
        List<Reservation> result = new ArrayList<>();
        String sql = "SELECT * FROM reservations";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                buildReservation(rs).ifPresent(result::add);
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAllReservations: " + e.getMessage());
        }
        return result;
    }

    private Optional<Reservation> buildReservation(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int eventId = rs.getInt("event_id");
        Optional<Event> eventOpt = eventService.getEventById(eventId);
        if (eventOpt.isEmpty()) return Optional.empty();

        Event event = eventOpt.get();
        String type = rs.getString("ticket_type");
        int qty = rs.getInt("quantity");
        String clientName = rs.getString("client_name");

        return Optional.of(new Reservation(id, event, type, qty, clientName));
    }

    // Total revenue from all reservations
    public double getTotalRevenue() {
        String sql = "SELECT SUM(total_price) FROM reservations";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Erreur getTotalRevenue: " + e.getMessage());
        }
        return 0.0;
    }

    // Revenue grouped by event name
    public Map<String, Double> getRevenuePerEvent() {
        Map<String, Double> result = new LinkedHashMap<>();

        String sql = """
        SELECT e.name, SUM(r.total_price) as revenue
        FROM reservations r
        JOIN events e ON r.event_id = e.id
        GROUP BY e.name
        ORDER BY revenue DESC
    """;

        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                result.put(rs.getString("name"), rs.getDouble("revenue"));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getRevenuePerEvent: " + e.getMessage());
        }
        return result;
    }
}
