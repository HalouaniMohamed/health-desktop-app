package services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Role;
import entities.User;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import tools.DataAccessException;
import tools.Sql;

class UserServiceTest extends DatabaseTest {

    private final UserService users = new UserService();

    private static User newUser(String email) {
        return new User(email, "Sfax", "Nour", Role.PATIENT, LocalDate.of(2001, 2, 3));
    }

    @Test
    void aNewUserCanLogIn() {
        users.add(newUser("nour@example.com"), "a-good-password");

        User found = users.authenticate("nour@example.com", "a-good-password").orElseThrow();

        assertEquals("Nour", found.getFull_name());
        assertEquals(Role.PATIENT, found.getRole());
        assertEquals(LocalDate.of(2001, 2, 3), found.getDate_naissance());
    }

    @Test
    void aWrongPasswordOrEmailIsRefused() {
        assertTrue(users.authenticate("patient@example.com", "wrong").isEmpty());
        assertTrue(users.authenticate("nobody@example.com", "demo-password").isEmpty());
    }

    @Test
    void thePasswordIsHashedWithADifferentSaltForEachUser() {
        users.add(newUser("a@example.com"), "same-password");
        users.add(newUser("b@example.com"), "same-password");

        String a = storedPassword("a@example.com");
        String b = storedPassword("b@example.com");

        assertTrue(a.startsWith("$2a$12$"));
        assertNotEquals(a, b);
    }

    /**
     * The first version erased the password here, and the user could not log in
     * any more.
     */
    @Test
    void editingTheProfileKeepsThePassword() {
        User user = users.findById(PATIENT).orElseThrow();
        user.setAddress("Sousse");

        users.update(user);

        assertEquals("Sousse", users.authenticate("patient@example.com", "demo-password").orElseThrow().getAddress());
    }

    @Test
    void changingThePasswordReplacesTheOldOne() {
        users.changePassword("patient@example.com", "new-password");

        assertTrue(users.authenticate("patient@example.com", "demo-password").isEmpty());
        assertTrue(users.authenticate("patient@example.com", "new-password").isPresent());
    }

    @Test
    void aNameWithSqlInsideIsOnlyText() {
        User user = newUser("sql@example.com");
        user.setFull_name("x'); DROP TABLE user; --");

        users.add(user, "a-good-password");

        assertEquals("x'); DROP TABLE user; --", users.findById(user.getId()).orElseThrow().getFull_name());
    }

    @Test
    void twoAccountsCannotHaveTheSameEmail() {
        assertTrue(users.emailExists("patient@example.com"));
        assertFalse(users.emailTakenByAnother("patient@example.com", PATIENT));
        assertThrows(DataAccessException.class, () -> users.add(newUser("patient@example.com"), "a-good-password"));
    }

    private static String storedPassword(String email) {
        return Sql.queryOne("SELECT password FROM user WHERE email = ?", row -> row.getString(1), email).orElseThrow();
    }
}
