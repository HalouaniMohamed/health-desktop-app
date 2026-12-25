package services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Evenements;
import entities.Reservation;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import tools.BusinessException;

class ReservationServiceTest extends DatabaseTest {

    private static final String EMAIL = "patient@example.com";

    private final EvenementsService events = new EvenementsService();
    private final ReservationService reservations = new ReservationService();

    /** The demo event with 7 free places, and 3 places already booked by EMAIL. */
    private Evenements event() {
        return events.afficher().get(1);
    }

    @Test
    void bookingTakesThePlaces() {
        Reservation reservation = reservations.reserver(event(), "a@example.com", 5);

        assertEquals(2, event().getNbr_de_places());
        assertEquals(reservation.getId(), reservations.afficherParEmail("a@example.com").get(0).getId());
    }

    @Test
    void bookingTooManyPlacesChangesNothing() {
        assertThrows(BusinessException.class, () -> reservations.reserver(event(), "a@example.com", 8));

        assertEquals(7, event().getNbr_de_places());
        assertTrue(reservations.afficherParEmail("a@example.com").isEmpty());
    }

    @Test
    void changingThePlacesCountsTheOldOnesAsFree() {
        Reservation reservation = reservations.afficherParEmail(EMAIL).get(0);

        reservations.changePlaces(reservation, 10);

        assertEquals(0, event().getNbr_de_places());
        assertThrows(BusinessException.class, () -> reservations.changePlaces(reservation, 11));
        assertEquals(0, event().getNbr_de_places());
        assertEquals(10, reservations.afficherParEmail(EMAIL).get(0).getNombre_de_place_areserver());
    }

    @Test
    void cancellingGivesThePlacesBackOnlyOnce() {
        Reservation reservation = reservations.afficherParEmail(EMAIL).get(0);

        reservations.annuler(reservation);

        assertEquals(10, event().getNbr_de_places());
        assertThrows(BusinessException.class, () -> reservations.annuler(reservation));
        assertEquals(10, event().getNbr_de_places());
    }

    @Test
    void editingAnEventDoesNotChangeItsFreePlaces() {
        Evenements oldCopy = event();
        reservations.reserver(event(), "a@example.com", 2);

        oldCopy.setNom_evenement("L'atelier d'écriture");
        events.modifier(oldCopy);

        assertEquals("L'atelier d'écriture", event().getNom_evenement());
        assertEquals(5, event().getNbr_de_places());
    }

    /**
     * Twenty people want one place at the same moment, and there are only 7.
     */
    @Test
    void theLastPlacesCannotBeSoldTwice() throws Exception {
        Evenements event = event();
        ExecutorService people = Executors.newFixedThreadPool(5);
        List<Future<Boolean>> answers = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            String email = "person" + i + "@example.com";
            answers.add(people.submit(() -> {
                try {
                    reservations.reserver(event, email, 1);
                    return true;
                } catch (BusinessException noPlace) {
                    return false;
                }
            }));
        }
        int accepted = 0;
        for (Future<Boolean> answer : answers) {
            accepted += answer.get() ? 1 : 0;
        }
        people.shutdown();

        assertEquals(7, accepted);
        assertEquals(0, event().getNbr_de_places());
    }
}
