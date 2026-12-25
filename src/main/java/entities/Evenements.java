package entities;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * nbr_de_places counts the places that are still free.
 *
 * @author ASUS
 */
public class Evenements {

    private int id;
    private int nbr_de_places;
    private String nom_evenement;
    private String lieu_evenement;
    private String description_evenement;
    private String type;
    private String image;
    private LocalDate date_evenement;
    private LocalTime heure;

    public Evenements() {
    }

    public Evenements(int nbr_de_places, String nom_evenement, String lieu_evenement, String description_evenement, String type, String image, LocalDate date_evenement, LocalTime heure) {
        this.nbr_de_places = nbr_de_places;
        this.nom_evenement = nom_evenement;
        this.lieu_evenement = lieu_evenement;
        this.description_evenement = description_evenement;
        this.type = type;
        this.image = image;
        this.date_evenement = date_evenement;
        this.heure = heure;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getNbr_de_places() {
        return nbr_de_places;
    }

    public void setNbr_de_places(int nbr_de_places) {
        this.nbr_de_places = nbr_de_places;
    }

    public String getNom_evenement() {
        return nom_evenement;
    }

    public void setNom_evenement(String nom_evenement) {
        this.nom_evenement = nom_evenement;
    }

    public String getLieu_evenement() {
        return lieu_evenement;
    }

    public void setLieu_evenement(String lieu_evenement) {
        this.lieu_evenement = lieu_evenement;
    }

    public String getDescription_evenement() {
        return description_evenement;
    }

    public void setDescription_evenement(String description_evenement) {
        this.description_evenement = description_evenement;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public LocalDate getDate_evenement() {
        return date_evenement;
    }

    public void setDate_evenement(LocalDate date_evenement) {
        this.date_evenement = date_evenement;
    }

    public LocalTime getHeure() {
        return heure;
    }

    public void setHeure(LocalTime heure) {
        this.heure = heure;
    }

    @Override
    public String toString() {
        return nom_evenement + " (" + date_evenement + ")";
    }
}
