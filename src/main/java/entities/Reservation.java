package entities;

/**
 * @author ASUS
 */
public class Reservation {

    private int id;
    private int nombre_de_place_areserver;
    private String email;
    private Evenements e;

    public Reservation() {
    }

    public Reservation(int nombre_de_place_areserver, String email, Evenements e) {
        this.nombre_de_place_areserver = nombre_de_place_areserver;
        this.email = email;
        this.e = e;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getNombre_de_place_areserver() {
        return nombre_de_place_areserver;
    }

    public void setNombre_de_place_areserver(int nombre_de_place_areserver) {
        this.nombre_de_place_areserver = nombre_de_place_areserver;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Evenements getE() {
        return e;
    }

    public void setE(Evenements e) {
        this.e = e;
    }

    public String getEnom() {
        return e.getNom_evenement();
    }
}
