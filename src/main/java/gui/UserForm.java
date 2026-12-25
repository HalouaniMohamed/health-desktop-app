package gui;

import entities.Role;
import java.time.LocalDate;
import tools.Validation;

/**
 * The checks that the pages "register", "add a user" and "update a user" share.
 *
 * @author rayen
 */
final class UserForm {

    private UserForm() {
    }

    /**
     * @return the message for the user, or null when everything is right
     */
    static String findError(String name, String email, String address, LocalDate birthDate, Role role) {
        if (Validation.isBlank(name)) {
            return "Le pseudo ne peut pas être vide.";
        }
        if (!Validation.isEmail(email)) {
            return "L'adresse email est invalide.";
        }
        if (Validation.isBlank(address)) {
            return "L'adresse ne peut pas être vide.";
        }
        if (birthDate == null || birthDate.isAfter(LocalDate.now())) {
            return "La date de naissance est invalide.";
        }
        if (role == null) {
            return "Choisissez un rôle.";
        }
        return null;
    }

    static String findPasswordError(String password) {
        return Validation.isLongEnoughPassword(password) ? null
                : "Le mot de passe doit contenir au moins " + Validation.MIN_PASSWORD_LENGTH + " caractères.";
    }
}
