package services;

import entities.Evenements;
import entities.Reservation;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import tools.BusinessException;
import tools.Database;
import tools.Sql;

/**
 * Books places for events.
 * <p>
 * A reservation changes two tables: the reservation, and the free places of the
 * event. Both changes are in one transaction. The request that takes the places
 * also checks that they are free, so two people cannot take the last one.
 *
 * @author ASUS
 */
public class ReservationService {

    private static final String SELECT
            = "SELECT * FROM reservation r JOIN evenements ON r.evenements_id = evenements.id";

    public Reservation reserver(Evenements event, String email, int places) {
        if (places < 1) {
            throw new BusinessException("Choisissez au moins une place.");
        }
        return Database.inTransaction(connection -> {
            takePlaces(connection, event.getId(), places);
            Reservation reservation = new Reservation(places, email, event);
            reservation.setId(Sql.insert(connection,
                    "INSERT INTO reservation (nombre_de_place_areserver, email, evenements_id) VALUES (?, ?, ?)",
                    places, email, event.getId()));
            return reservation;
        });
    }

    public void changePlaces(Reservation reservation, int newPlaces) {
        if (newPlaces < 1) {
            throw new BusinessException("Choisissez au moins une place.");
        }
        Database.inTransaction(connection -> {
            giveBackPlaces(connection, reservation.getId());
            takePlaces(connection, reservation.getE().getId(), newPlaces);
            return Sql.update(connection, "UPDATE reservation SET nombre_de_place_areserver = ? WHERE id = ?",
                    newPlaces, reservation.getId());
        });
    }

    public void annuler(Reservation reservation) {
        Database.inTransaction(connection -> {
            giveBackPlaces(connection, reservation.getId());
            return Sql.update(connection, "DELETE FROM reservation WHERE id = ?", reservation.getId());
        });
    }

    public List<Reservation> afficher() {
        return Sql.query(SELECT + " ORDER BY r.id", ReservationService::toReservation);
    }

    public List<Reservation> afficherParEmail(String email) {
        return Sql.query(SELECT + " WHERE r.email = ? ORDER BY r.id", ReservationService::toReservation, email);
    }

    public List<Reservation> afficherParEvenement(int eventId) {
        return Sql.query(SELECT + " WHERE evenements.id = ? ORDER BY r.id", ReservationService::toReservation, eventId);
    }

    private static void takePlaces(Connection connection, int eventId, int places) throws SQLException {
        int changed = Sql.update(connection,
                "UPDATE evenements SET nbr_de_places = nbr_de_places - ? WHERE id = ? AND nbr_de_places >= ?",
                places, eventId, places);
        if (changed == 0) {
            throw new BusinessException("Il n'y a plus assez de places pour cet événement.");
        }
    }

    /**
     * Reads the number of places in the table, not on the screen, which can be old.
     */
    private static void giveBackPlaces(Connection connection, int reservationId) throws SQLException {
        int changed = Sql.update(connection,
                "UPDATE evenements e JOIN reservation r ON r.evenements_id = e.id"
                + " SET e.nbr_de_places = e.nbr_de_places + r.nombre_de_place_areserver WHERE r.id = ?",
                reservationId);
        if (changed == 0) {
            throw new BusinessException("Cette réservation n'existe plus.");
        }
    }

    private static Reservation toReservation(ResultSet row) throws SQLException {
        Reservation reservation = new Reservation(row.getInt("nombre_de_place_areserver"),
                row.getString("email"), EvenementsService.toEvenement(row));
        reservation.setId(row.getInt("r.id"));
        return reservation;
    }
}
