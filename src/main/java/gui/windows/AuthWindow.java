package gui.windows;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import network.Client;
import network.enums.Command;
import network.enums.ServerResponse;

public class AuthWindow {

    public enum Mode { LOGIN, SIGNUP }

    public static Scene getScene(Stage stage, Client client, Mode mode) {
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Label messageLabel = new Label();

        Button acceptButton = new Button(mode == Mode.LOGIN ? "Log In" : "Sign Up");
        Button backButton   = new Button("Back");

        backButton.setOnAction(e -> stage.setScene(WelcomeWindow.getScene(stage, client)));

        acceptButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            // If username or password was not provided
            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please fill in all fields.");
                return;
            }

            // We need a background thread, since readResponse() blocks
            new Thread(() -> {
                try {
                    // Send the command with username and password to the server and wait for the response
                    Command command = mode == Mode.LOGIN ? Command.LOG_IN : Command.SIGN_UP;
                    client.sendCommand(command, username, password);
                    ServerResponse response = client.readResponse();

                    // Once we receive a response, hand it to Platform.runLater() to update the UI on JavaFX thread
                    Platform.runLater(() -> {
                        switch (response) {
                            case LOG_IN_OK, SIGN_UP_OK -> stage.setScene(WelcomeWindow.getScene(stage, client));
                            case USERNAME_TAKEN        -> messageLabel.setText("Username already taken");
                            case USER_NOT_FOUND        -> messageLabel.setText("User not found");
                            case WRONG_PASSWORD        -> messageLabel.setText("Incorrect password");
                            case ALREADY_LOGGED_IN     -> messageLabel.setText("This account is already logged in.");
                            case PASSWORD_TOO_SHORT    -> messageLabel.setText("Password must be at least 8 characters");
                        }
                    });
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }).start();
        });

        VBox root = new VBox(10, usernameField, passwordField, messageLabel, acceptButton, backButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        return new Scene(root, 300, 220);
    }
}