package db.data_models;

public class User {

    private final String username;
    private final String password;
    private final int elo;

    public User(String username, String password, int elo) {
        this.username = username;
        this.password = password;
        this.elo = elo;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public int    getElo()      { return elo; }
}