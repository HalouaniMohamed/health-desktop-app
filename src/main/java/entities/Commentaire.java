package entities;

/**
 * An answer to a post. commentaires_id is the number of the post.
 *
 * @author asus
 */
public class Commentaire {

    private int id;
    private int id_user;
    private int commentaires_id;
    private String reponse;

    public Commentaire() {
    }

    public Commentaire(int id_user, int commentaires_id, String reponse) {
        this.id_user = id_user;
        this.commentaires_id = commentaires_id;
        this.reponse = reponse;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId_user() {
        return id_user;
    }

    public void setId_user(int id_user) {
        this.id_user = id_user;
    }

    public int getCommentaires_id() {
        return commentaires_id;
    }

    public void setCommentaires_id(int commentaires_id) {
        this.commentaires_id = commentaires_id;
    }

    public String getReponse() {
        return reponse;
    }

    public void setReponse(String reponse) {
        this.reponse = reponse;
    }

    @Override
    public String toString() {
        return reponse + " (réponse au post n° " + commentaires_id + ")";
    }
}
