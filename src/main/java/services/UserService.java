package services;

import entities.Role;
import entities.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import tools.Sql;

/**
 * @author rayen
 */
public class UserService {

    public void add(User user, String password) {
        int id = Sql.insert("INSERT INTO user (email, password, adresse, user_name, roles, date_naiss, img_user)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)",
                user.getEmail(), PasswordHasher.hash(password), user.getAddress(), user.getFull_name(),
                user.getRole().dbValue(), user.getDate_naissance(), user.getImg_user());
        user.setId(id);
    }

    /**
     * Saves the profile. The password has its own method, so a change of address
     * can never erase it.
     */
    public void update(User user) {
        Sql.update("UPDATE user SET email = ?, adresse = ?, user_name = ?, roles = ?, date_naiss = ?, img_user = ?"
                + " WHERE id = ?",
                user.getEmail(), user.getAddress(), user.getFull_name(), user.getRole().dbValue(),
                user.getDate_naissance(), user.getImg_user(), user.getId());
    }

    public void changePassword(String email, String newPassword) {
        Sql.update("UPDATE user SET password = ? WHERE email = ?", PasswordHasher.hash(newPassword), email);
    }

    public void delete(User user) {
        Sql.update("DELETE FROM user WHERE id = ?", user.getId());
    }

    public List<User> findAll() {
        return Sql.query("SELECT * FROM user ORDER BY id", UserService::toUser);
    }

    public Optional<User> findById(int id) {
        return Sql.queryOne("SELECT * FROM user WHERE id = ?", UserService::toUser, id);
    }

    /**
     * Returns the user when the email and the password are right, and nothing in
     * the other cases. The screen does not say which of the two was wrong.
     */
    public Optional<User> authenticate(String email, String password) {
        return Sql.queryOne("SELECT password FROM user WHERE email = ?", row -> row.getString(1), email)
                .filter(hash -> PasswordHasher.matches(password, hash))
                .flatMap(hash -> Sql.queryOne("SELECT * FROM user WHERE email = ?", UserService::toUser, email));
    }

    public boolean emailExists(String email) {
        return Sql.count("SELECT COUNT(*) FROM user WHERE email = ?", email) > 0;
    }

    /**
     * True when another account already has this email.
     */
    public boolean emailTakenByAnother(String email, int userId) {
        return Sql.count("SELECT COUNT(*) FROM user WHERE email = ? AND id <> ?", email, userId) > 0;
    }

    private static User toUser(ResultSet row) throws SQLException {
        User user = new User(row.getString("email"), row.getString("adresse"), row.getString("user_name"),
                Role.fromDb(row.getString("roles")), row.getObject("date_naiss", LocalDate.class));
        user.setId(row.getInt("id"));
        user.setImg_user(row.getString("img_user"));
        return user;
    }
}
