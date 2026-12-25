package entities;

import java.time.LocalDate;

/**
 * A person who can log in. The password is not here on purpose: only UserService touches it.
 *
 * @author rayen
 */
public class User {

    private int id;
    private String email;
    private String address;
    private String full_name;
    private String img_user;
    private Role role;
    private LocalDate date_naissance;

    public User() {
    }

    public User(String email, String address, String full_name, Role role, LocalDate date_naissance) {
        this.email = email;
        this.address = address;
        this.full_name = full_name;
        this.role = role;
        this.date_naissance = date_naissance;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getFull_name() {
        return full_name;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public String getImg_user() {
        return img_user;
    }

    public void setImg_user(String img_user) {
        this.img_user = img_user;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public LocalDate getDate_naissance() {
        return date_naissance;
    }

    public void setDate_naissance(LocalDate date_naissance) {
        this.date_naissance = date_naissance;
    }

    @Override
    public String toString() {
        return full_name + " <" + email + ">, " + role;
    }
}
