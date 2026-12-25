package services;

import entities.Commentaire;
import entities.Post;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import tools.Sql;

/**
 * @author asus
 */
public class PostService {

    private final CommentaireService commentaireService = new CommentaireService();

    public void ajouter(Post p) {
        p.setId(Sql.insert("INSERT INTO post (id_user, nom_utilisateur, description, publication) VALUES (?, ?, ?, ?)",
                p.getId_user(), p.getNom_utilisateur(), p.getDescription(), p.getPublication()));
    }

    public void modifier(Post p) {
        Sql.update("UPDATE post SET description = ?, publication = ? WHERE id = ?",
                p.getDescription(), p.getPublication(), p.getId());
    }

    /**
     * The comments of the post go with it (ON DELETE CASCADE).
     */
    public void supprimer(Post p) {
        Sql.update("DELETE FROM post WHERE id = ?", p.getId());
    }

    public List<Post> afficher() {
        return withComments(Sql.query("SELECT * FROM post ORDER BY id", PostService::toPost));
    }

    public List<Post> afficherPostParId(int userId) {
        return withComments(Sql.query("SELECT * FROM post WHERE id_user = ? ORDER BY id", PostService::toPost, userId));
    }

    public boolean exists(int id) {
        return Sql.count("SELECT COUNT(*) FROM post WHERE id = ?", id) > 0;
    }

    // MySQL adds the 1 itself, so two clicks at the same time both count.

    public void like(Post p) {
        Sql.update("UPDATE post SET likes = likes + 1 WHERE id = ?", p.getId());
    }

    public void dislike(Post p) {
        Sql.update("UPDATE post SET dislike = dislike + 1 WHERE id = ?", p.getId());
    }

    private List<Post> withComments(List<Post> posts) {
        Map<Integer, List<Commentaire>> comments = commentaireService.afficher().stream()
                .collect(Collectors.groupingBy(Commentaire::getCommentaires_id));
        posts.forEach(p -> p.setCommentaires(comments.getOrDefault(p.getId(), List.of())));
        return posts;
    }

    private static Post toPost(ResultSet row) throws SQLException {
        Post p = new Post(row.getInt("id_user"), row.getString("nom_utilisateur"),
                row.getString("description"), row.getString("publication"));
        p.setId(row.getInt("id"));
        p.setLikes(row.getInt("likes"));
        p.setDislike(row.getInt("dislike"));
        return p;
    }
}
