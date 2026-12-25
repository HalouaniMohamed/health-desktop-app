package services;

import entities.Evenements;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tools.Sql;

/**
 * @author ASUS
 */
public class EvenementsService {

    public void ajouter(Evenements e) {
        e.setId(Sql.insert("INSERT INTO evenements (nbr_de_places, nom_evenement, lieu_evenement,"
                + " description_evenement, type, image, date_evenement, heure) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                e.getNbr_de_places(), e.getNom_evenement(), e.getLieu_evenement(), e.getDescription_evenement(),
                e.getType(), e.getImage(), e.getDate_evenement(), e.getHeure()));
    }

    /**
     * Does not touch the free places: only ReservationService changes them.
     */
    public void modifier(Evenements e) {
        Sql.update("UPDATE evenements SET nom_evenement = ?, lieu_evenement = ?, description_evenement = ?, type = ?,"
                + " date_evenement = ?, heure = ?, updated_at = NOW() WHERE id = ?",
                e.getNom_evenement(), e.getLieu_evenement(), e.getDescription_evenement(), e.getType(),
                e.getDate_evenement(), e.getHeure(), e.getId());
    }

    /**
     * The reservations of the event go with it (ON DELETE CASCADE).
     */
    public void supprimer(int id) {
        Sql.update("DELETE FROM evenements WHERE id = ?", id);
    }

    public List<Evenements> afficher() {
        return Sql.query("SELECT * FROM evenements ORDER BY date_evenement, heure", EvenementsService::toEvenement);
    }

    /**
     * The number of booked places of each event, with one request for all.
     */
    public Map<String, Integer> countPlacesByEvent() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Sql.query("SELECT e.nom_evenement, COALESCE(SUM(r.nombre_de_place_areserver), 0) FROM evenements e"
                + " LEFT JOIN reservation r ON r.evenements_id = e.id GROUP BY e.id, e.nom_evenement ORDER BY e.id",
                row -> counts.merge(row.getString(1), row.getInt(2), Integer::sum));
        return counts;
    }

    static Evenements toEvenement(ResultSet row) throws SQLException {
        Evenements e = new Evenements(row.getInt("nbr_de_places"), row.getString("nom_evenement"),
                row.getString("lieu_evenement"), row.getString("description_evenement"), row.getString("type"),
                row.getString("image"), row.getObject("date_evenement", LocalDate.class),
                row.getObject("heure", LocalTime.class));
        e.setId(row.getInt("evenements.id"));
        return e;
    }
}
