package application.controller;

import application.SceneNavigator;
import application.data.AuthException;
import application.data.AuthServiceProvider;
import application.data.User;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label statusLabel;

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Enter your username and password.");
            return;
        }

        // Run the database call off the UI thread so the window doesn't freeze
        // (matters a lot more once this goes over the network).
        Task<User> task = new Task<>() {
            @Override
            protected User call() throws Exception {
                return AuthServiceProvider.get().login(username, password);
            }
        };

        task.setOnSucceeded(e -> {
            loginButton.setDisable(false);
            User user = task.getValue();
            showSuccess("Welcome, " + user.username() + " (" + user.type() + ")");
            passwordField.clear();
            // TODO: navigate to the next screen, e.g.
            // SceneNavigator.switchTo(loginButton, user.type() == UserType.STAFF ? "StaffHome.fxml" : "StudentHome.fxml");
        });

        task.setOnFailed(e -> {
            loginButton.setDisable(false);
            showError(messageFor(task.getException()));
        });

        loginButton.setDisable(true);
        statusLabel.setText("Signing in...");
        statusLabel.setTextFill(Color.GRAY);

        Thread t = new Thread(task, "login-task");
        t.setDaemon(true);
        t.start();
    }

    @FXML
    private void goToRegister(ActionEvent event) {
        SceneNavigator.switchTo(loginButton, "Register.fxml");
    }

    private String messageFor(Throwable ex) {
        if (ex instanceof AuthException) {
            return ex.getMessage();
        }
        ex.printStackTrace();
        return "Something went wrong: " + ex.getMessage();
    }

    private void showError(String msg) {
        statusLabel.setTextFill(Color.FIREBRICK);
        statusLabel.setText(msg);
    }

    private void showSuccess(String msg) {
        statusLabel.setTextFill(Color.SEAGREEN);
        statusLabel.setText(msg);
    }
}
