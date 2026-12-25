package entities;

import java.time.LocalDate;

/**
 * @author Mongi
 */
public class RendezVous {

    private int id;
    private String nom;
    private String prenom;
    private String cause;
    private String description;
    private LocalDate date_rv;
    private int idMedecin;
    private int idCabinet;

    public RendezVous() {
    }

    public RendezVous(String nom, String prenom, String cause, String description, LocalDate date_rv, int idMedecin, int idCabinet) {
        this.nom = nom;
        this.prenom = prenom;
        this.cause = cause;
        this.description = description;
        this.date_rv = date_rv;
        this.idMedecin = idMedecin;
        this.idCabinet = idCabinet;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getCause() {
        return cause;
    }

    public void setCause(String cause) {
        this.cause = cause;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDate_rv() {
        return date_rv;
    }

    public void setDate_rv(LocalDate date_rv) {
        this.date_rv = date_rv;
    }

    public int getIdMedecin() {
        return idMedecin;
    }

    public void setIdMedecin(int idMedecin) {
        this.idMedecin = idMedecin;
    }

    public int getIdCabinet() {
        return idCabinet;
    }

    public void setIdCabinet(int idCabinet) {
        this.idCabinet = idCabinet;
    }
}
