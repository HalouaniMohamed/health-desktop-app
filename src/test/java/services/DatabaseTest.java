package services;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeEach;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.utility.MountableFile;
import tools.Database;

/**
 * Starts one real MySQL in Docker for all the tests, with the real schema. Each
 * test starts again from the demo data.
 */
public abstract class DatabaseTest {

    protected static final int PATIENT = 3;

    private static final String[] TABLES = {"journal_mood", "mood", "commentaire", "post", "commande_item", "commande",
        "shopping_cart_item", "product", "category", "reservation", "evenements", "rendez_vous", "cabinet", "medecin",
        "user"};

    static {
        MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.4")
                .withDatabaseName("pidevfinal1")
                .withCopyFileToContainer(MountableFile.forHostPath("db/schema.sql"),
                        "/docker-entrypoint-initdb.d/schema.sql");
        mysql.start();
        System.setProperty("DB_URL", mysql.getJdbcUrl() + "?allowMultiQueries=true");
        System.setProperty("DB_USER", mysql.getUsername());
        System.setProperty("DB_PASSWORD", mysql.getPassword());
    }

    @BeforeEach
    void loadDemoData() throws Exception {
        try (Connection connection = Database.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("SET FOREIGN_KEY_CHECKS = 0");
            for (String table : TABLES) {
                statement.execute("TRUNCATE TABLE " + table);
            }
            statement.execute("SET FOREIGN_KEY_CHECKS = 1");
            statement.execute(Files.readString(Path.of("db/demo-data.sql")));
        }
    }
}
