package db.repos;

import db.Database;
import db.data_models.User;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/*
    Only class that talks to the database for user-related operations
 */
public class UserRepository {

    private final Connection connection;
    private final Database database;

    public UserRepository() throws SQLException, IOException {
        this.database   = Database.getInstance();
        this.connection = database.getConnection();
    }

    // -----------------
    // ---- Queries ----
    // -----------------

    public User getUser(String username) throws IOException, SQLException {
        PreparedStatement statement = connection.prepareStatement(database.loadQuery("get_user.sql"));  // Load get_user query
        statement.setString(1, username);  // Insert a username

        ResultSet rs = statement.executeQuery();
        // Moves the first row - if it returns false - there's no matching user
        if (rs.next()) {
            // Otherwise pull the data
            return new User(
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getInt("elo")
            );
        }

        return null;
    }

    public void addUser(String username, String password) throws IOException, SQLException {
        PreparedStatement statement = connection.prepareStatement(database.loadQuery("add_user.sql"));  // Load add_user query
        statement.setString(1, username);  // Insert a username
        statement.setString(2, password);  // Insert a password
        statement.executeUpdate();  // Write to DB
    }
}
