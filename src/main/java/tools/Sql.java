package tools;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Runs SQL requests, like a very small JdbcTemplate of Spring.
 * <p>
 * The values always go through the "?" of a PreparedStatement, never inside the
 * text of the request. So a user cannot inject SQL with a form.
 */
public final class Sql {

    private Sql() {
    }

    @FunctionalInterface
    public interface RowMapper<T> {

        T map(ResultSet row) throws SQLException;
    }

    public static <T> List<T> query(String sql, RowMapper<T> mapper, Object... values) {
        try (Connection connection = Database.getConnection()) {
            return query(connection, sql, mapper, values);
        } catch (SQLException ex) {
            throw new DataAccessException(ex);
        }
    }

    public static <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... values) {
        return query(sql, mapper, values).stream().findFirst();
    }

    public static int count(String sql, Object... values) {
        return query(sql, row -> row.getInt(1), values).get(0);
    }

    /**
     * Returns the number of rows that changed.
     */
    public static int update(String sql, Object... values) {
        try (Connection connection = Database.getConnection()) {
            return update(connection, sql, values);
        } catch (SQLException ex) {
            throw new DataAccessException(ex);
        }
    }

    /**
     * Returns the id that MySQL gave to the new row.
     */
    public static int insert(String sql, Object... values) {
        try (Connection connection = Database.getConnection()) {
            return insert(connection, sql, values);
        } catch (SQLException ex) {
            throw new DataAccessException(ex);
        }
    }

    // The same requests on a given connection, to use inside Database.inTransaction

    public static <T> List<T> query(Connection connection, String sql, RowMapper<T> mapper, Object... values)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            fill(statement, values);
            try (ResultSet rows = statement.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rows.next()) {
                    result.add(mapper.map(rows));
                }
                return result;
            }
        }
    }

    public static int update(Connection connection, String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            fill(statement, values);
            return statement.executeUpdate();
        }
    }

    public static int insert(Connection connection, String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(statement, values);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static void fill(PreparedStatement statement, Object... values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
    }
}
