package services;

import entities.Medecin;
import entities.RendezVous;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import tools.Sql;

/**
 * @author Mongi
 */
public class RendezVousService {

    public void ajouter(RendezVous rv) {
        rv.setId(Sql.insert("INSERT INTO rendez_vous (nom, prenom, cause, description, date_rv, medecin_id, cabinet_id)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)",
                rv.getNom(), rv.getPrenom(), rv.getCause(), rv.getDescription(), rv.getDate_rv(),
                rv.getIdMedecin(), rv.getIdCabinet()));
    }

    public void modifier(RendezVous rv) {
        Sql.update("UPDATE rendez_vous SET nom = ?, prenom = ?, cause = ?, description = ?, date_rv = ? WHERE id = ?",
                rv.getNom(), rv.getPrenom(), rv.getCause(), rv.getDescription(), rv.getDate_rv(), rv.getId());
    }

    public void supprimer(int id) {
        Sql.update("DELETE FROM rendez_vous WHERE id = ?", id);
    }

    public List<RendezVous> getListeRendezVous() {
        return Sql.query("SELECT * FROM rendez_vous ORDER BY date_rv", RendezVousService::toRendezVous);
    }

    public List<Medecin> getListeMedecins() {
        return Sql.query("SELECT * FROM medecin ORDER BY nom", row -> {
            Medecin medecin = new Medecin();
            medecin.setId(row.getInt("id"));
            medecin.setNom(row.getString("nom"));
            medecin.setPrenom(row.getString("prenom"));
            medecin.setAdresse(row.getString("adresse"));
            medecin.setNum_telephone(row.getInt("num_telephone"));
            return medecin;
        });
    }

    private static RendezVous toRendezVous(ResultSet row) throws SQLException {
        RendezVous rv = new RendezVous(row.getString("nom"), row.getString("prenom"), row.getString("cause"),
                row.getString("description"), row.getObject("date_rv", LocalDate.class),
                row.getInt("medecin_id"), row.getInt("cabinet_id"));
        rv.setId(row.getInt("id"));
        return rv;
    }
}
