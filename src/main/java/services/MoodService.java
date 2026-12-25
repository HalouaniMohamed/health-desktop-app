package services;

import entities.Mood;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import tools.Sql;

/**
 * A mood is private health data: every request asks for the moods of one user.
 *
 * @author LENOVO
 */
public class MoodService {

    public void ajouterMood(Mood m) {
        m.setId(Sql.insert("INSERT INTO mood (user_id, mood, description) VALUES (?, ?, ?)",
                m.getUser_id(), m.getMood(), m.getDescription()));
    }

    public List<Mood> afficherMood(int userId) {
        return Sql.query("SELECT * FROM mood WHERE user_id = ? ORDER BY id", MoodService::toMood, userId);
    }

    public void modifierMood(Mood m) {
        Sql.update("UPDATE mood SET mood = ?, description = ? WHERE id = ? AND user_id = ?",
                m.getMood(), m.getDescription(), m.getId(), m.getUser_id());
    }

    public void supprimerMood(Mood m) {
        Sql.update("DELETE FROM mood WHERE id = ? AND user_id = ?", m.getId(), m.getUser_id());
    }

    static Mood toMood(ResultSet row) throws SQLException {
        Mood m = new Mood(row.getInt("user_id"), row.getString("mood"), row.getString("description"));
        m.setId(row.getInt("mood.id"));
        return m;
    }
}
