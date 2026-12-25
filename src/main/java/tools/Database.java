package tools;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Gives connections to the MySQL database.
 * <p>
 * The connections come from a pool. Each method takes one, uses it and gives it
 * back with try-with-resources. If MySQL restarts, the pool opens new ones.
 *
 * @author ALPHA
 */
public final class Database {

    private static HikariDataSource pool;

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return pool().getConnection();
    }

    /**
     * Runs several SQL statements as one unit: all of them are saved, or none.
     */
    public static <T> T inTransaction(SqlWork<T> work) {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                T result = work.run(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DataAccessException(ex);
        }
    }

    public static synchronized void close() {
        if (pool != null) {
            pool.close();
            pool = null;
        }
    }

    private static synchronized HikariDataSource pool() {
        if (pool == null) {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(Config.get("DB_URL", "jdbc:mysql://localhost:3306/pidevfinal1"));
            config.setUsername(Config.get("DB_USER", "health"));
            config.setPassword(Config.get("DB_PASSWORD", ""));
            config.setMaximumPoolSize(5);
            config.setConnectionTimeout(5000);
            pool = new HikariDataSource(config);
        }
        return pool;
    }

    @FunctionalInterface
    public interface SqlWork<T> {

        T run(Connection connection) throws SQLException;
    }
}
