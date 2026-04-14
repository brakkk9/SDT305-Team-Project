package gui;

import gui.windows.WelcomeWindow;
import javafx.application.Application;
import javafx.stage.Stage;
import network.Client;

public class App extends Application {

    public static Client client;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Chess");
        stage.setScene(WelcomeWindow.getScene(stage, client));
        stage.show();
    }
}