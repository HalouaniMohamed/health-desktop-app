package entities;

/**
 * @author LENOVO
 */
public class Mood {

    private int id;
    private int user_id;
    private String mood;
    private String description;

    public Mood() {
    }

    public Mood(int user_id, String mood, String description) {
        this.user_id = user_id;
        this.mood = mood;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public String getMood() {
        return mood;
    }

    public void setMood(String mood) {
        this.mood = mood;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return mood + "   |   " + description;
    }
}
