package entities;

import java.util.ArrayList;
import java.util.List;

/**
 * @author asus
 */
public class Post {

    private int id;
    private int id_user;
    private String nom_utilisateur;
    private String description;
    private String publication;
    private int likes;
    private int dislike;
    private List<Commentaire> commentaires = new ArrayList<>();

    public Post() {
    }

    public Post(int id_user, String nom_utilisateur, String description, String publication) {
        this.id_user = id_user;
        this.nom_utilisateur = nom_utilisateur;
        this.description = description;
        this.publication = publication;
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

    public String getNom_utilisateur() {
        return nom_utilisateur;
    }

    public void setNom_utilisateur(String nom_utilisateur) {
        this.nom_utilisateur = nom_utilisateur;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPublication() {
        return publication;
    }

    public void setPublication(String publication) {
        this.publication = publication;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public int getDislike() {
        return dislike;
    }

    public void setDislike(int dislike) {
        this.dislike = dislike;
    }

    public List<Commentaire> getCommentaires() {
        return commentaires;
    }

    public void setCommentaires(List<Commentaire> commentaires) {
        this.commentaires = commentaires;
    }

    @Override
    public String toString() {
        return "Post " + id + " : " + description + "\n" + publication + "\nPubliée par : " + nom_utilisateur
                + "\n" + likes + " like, " + dislike + " dislike, " + commentaires.size() + " commentaire(s)";
    }
}
