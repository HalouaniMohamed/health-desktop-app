package entities;

/**
 * What a user is allowed to do. The database stores "ROLE_" and the name.
 */
public enum Role {
    ADMIN("Administrateur"),
    MEDECIN("Médecin"),
    PATIENT("Patient");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String dbValue() {
        return "ROLE_" + name();
    }

    public static Role fromDb(String value) {
        return valueOf(value.replace("ROLE_", ""));
    }

    @Override
    public String toString() {
        return label;
    }
}
