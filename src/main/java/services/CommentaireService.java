package services;

import entities.Commentaire;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import tools.Sql;

/**
 * @author asus
 */
public class CommentaireService {

    public void ajouter(Commentaire c) {
        c.setId(Sql.insert("INSERT INTO commentaire (id_user, commentaires_id, reponse) VALUES (?, ?, ?)",
                c.getId_user(), c.getCommentaires_id(), c.getReponse()));
    }

    public void modifier(Commentaire c) {
        Sql.update("UPDATE commentaire SET reponse = ? WHERE id = ?", c.getReponse(), c.getId());
    }

    public void supprimer(Commentaire c) {
        Sql.update("DELETE FROM commentaire WHERE id = ?", c.getId());
    }

    public List<Commentaire> afficher() {
        return Sql.query("SELECT * FROM commentaire ORDER BY id", CommentaireService::toCommentaire);
    }

    public List<Commentaire> afficherCommentaireParId(int userId) {
        return Sql.query("SELECT * FROM commentaire WHERE id_user = ? ORDER BY id",
                CommentaireService::toCommentaire, userId);
    }

    private static Commentaire toCommentaire(ResultSet row) throws SQLException {
        Commentaire c = new Commentaire(row.getInt("id_user"), row.getInt("commentaires_id"), row.getString("reponse"));
        c.setId(row.getInt("id"));
        return c;
    }
}
