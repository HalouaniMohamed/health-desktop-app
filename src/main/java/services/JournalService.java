package services;

import entities.JournalMood;
import java.util.List;
import tools.Sql;

/**
 * @author LENOVO
 */
public class JournalService {

    public void ajouterJournal(JournalMood j) {
        j.setId(Sql.insert("INSERT INTO journal_mood (id_user, moods_id) VALUES (?, ?)",
                j.getId_user(), j.getMood().getId()));
    }

    public List<JournalMood> afficherJournal(int userId) {
        return Sql.query("SELECT * FROM journal_mood j JOIN mood ON j.moods_id = mood.id WHERE j.id_user = ?"
                + " ORDER BY j.id", row -> {
            JournalMood j = new JournalMood(row.getInt("id_user"), MoodService.toMood(row));
            j.setId(row.getInt("j.id"));
            return j;
        }, userId);
    }

    public void supprimerJournal(JournalMood j) {
        Sql.update("DELETE FROM journal_mood WHERE id = ? AND id_user = ?", j.getId(), j.getId_user());
    }
}
