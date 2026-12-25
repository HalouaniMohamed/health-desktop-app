package services;

import entities.Cabinet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tools.Sql;

/**
 * @author Mongi
 */
public class CabinetService {

    public List<Cabinet> getAllCabinets() {
        return Sql.query("SELECT * FROM cabinet ORDER BY nom", row -> {
            Cabinet cabinet = new Cabinet();
            cabinet.setId(row.getInt("id"));
            cabinet.setNom(row.getString("nom"));
            cabinet.setAdresse(row.getString("adresse"));
            return cabinet;
        });
    }

    /**
     * The number of appointments of each practice, with one request for all.
     */
    public Map<String, Integer> countRendezVousByCabinet() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Sql.query("SELECT c.nom, COUNT(rv.id) FROM cabinet c LEFT JOIN rendez_vous rv ON rv.cabinet_id = c.id"
                + " GROUP BY c.id, c.nom ORDER BY c.nom",
                row -> counts.merge(row.getString(1), row.getInt(2), Integer::sum));
        return counts;
    }
}
