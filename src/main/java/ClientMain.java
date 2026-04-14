import gui.App;
import javafx.application.Application;
import network.Client;

/*
    Client entry point
    Creates a new client, connects to the given(now 23 for telnet) port at a given hostname(now localhost)
    Launches JavaFX main application
 */

public class ClientMain {
    public static void main(String[] args) throws Exception {
        Client client = new Client();
        client.connect("localhost", 23);

        App.client = client;
        Application.launch(App.class, args);
    }
}
