package tools;

/**
 * Tells the caller that the database refused or failed. Before, the services
 * only printed the error, and the screen said "success".
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(Throwable cause) {
        super("Erreur de base de données : " + cause.getMessage(), cause);
    }
}
