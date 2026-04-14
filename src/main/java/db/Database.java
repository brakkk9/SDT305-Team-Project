package db;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

/*
    Singleton that owns SQLite connection for the entire application
 */
public class Database {

    private static Database   instance;
    private final  Connection connection;

    private Database() throws SQLException, IOException {
        connection = DriverManager.getConnection("jdbc:sqlite:chess.db");
        initialize();
    }

    public static Database getInstance() throws SQLException, IOException {
        if (instance == null) {
            instance = new Database();
        }

        return instance;
    }

    // Repositories can run queries via connection
    public Connection getConnection() {
        return connection;
    }

    // Read schema.sql and execute it. Creates the tables if they don't exist yet
    private void initialize() throws IOException, SQLException {
        String sql = new String(Objects.requireNonNull(getClass().getResourceAsStream("/schema.sql")).readAllBytes());
        connection.createStatement().execute(sql);
    }

    // Reads .sql file from queries folder and returns it's contents as a string. Helpful, so we don't write inline queries in Java
    public String loadQuery(String filename) throws IOException {
        return new String(Objects.requireNonNull(getClass().getResourceAsStream("/queries/" + filename)).readAllBytes());
    }
}
