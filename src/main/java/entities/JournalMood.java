package entities;

/**
 * One line of the journal of a user: the mood that they chose.
 *
 * @author LENOVO
 */
public class JournalMood {

    private int id;
    private int id_user;
    private Mood mood;

    public JournalMood() {
    }

    public JournalMood(int id_user, Mood mood) {
        this.id_user = id_user;
        this.mood = mood;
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

    public Mood getMood() {
        return mood;
    }

    public void setMood(Mood mood) {
        this.mood = mood;
    }

    @Override
    public String toString() {
        return "N° " + id + "   |   " + mood;
    }
}
