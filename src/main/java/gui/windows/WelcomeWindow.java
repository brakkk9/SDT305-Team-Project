package gui.windows;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import network.Client;

public class WelcomeWindow {

    public static Scene getScene(Stage stage, Client client) {
        Button loginButton  = new Button("Log In");
        Button signUpButton = new Button("Sign Up");

        // Change scene based on the pressed button
        loginButton .setOnAction(e -> stage.setScene(AuthWindow.getScene(stage, client, AuthWindow.Mode.LOGIN)));
        signUpButton.setOnAction(e -> stage.setScene(AuthWindow.getScene(stage, client, AuthWindow.Mode.SIGNUP)));

        HBox root = new HBox(20, loginButton, signUpButton);
        root.setAlignment(Pos.CENTER);

        return new Scene(root, 400, 200);
    }
}