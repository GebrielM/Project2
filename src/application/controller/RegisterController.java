package application.controller;

import java.util.regex.Pattern;

import application.SceneNavigator;
import application.data.AuthException;
import application.data.AuthServiceProvider;
import application.data.User;
import application.data.UserType;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;

public class RegisterController {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int MIN_PASSWORD_LENGTH = 6;

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmField;
    @FXML private ComboBox<UserType> typeBox;
    @FXML private Button registerButton;
    @FXML private Label statusLabel;

    /** Called automatically by FXMLLoader after the @FXML fields are injected. */
    @FXML
    private void initialize() {
        typeBox.getItems().setAll(UserType.values());
        typeBox.getSelectionModel().select(UserType.STUDENT);
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirm = confirmField.getText();
        UserType type = typeBox.getValue();

        String problem = validate(username, email, password, confirm, type);
        if (problem != null) {
            showError(problem);
            return;
        }

        Task<User> task = new Task<>() {
            @Override
            protected User call() throws Exception {
                return AuthServiceProvider.get().register(username, email, password, type);
            }
        };

        task.setOnSucceeded(e -> {
            registerButton.setDisable(false);
            showSuccess("Account created for " + task.getValue().username() + ". You can log in now.");
            clearForm();
        });

        task.setOnFailed(e -> {
            registerButton.setDisable(false);
            Throwable ex = task.getException();
            if (ex instanceof AuthException) {
                showError(ex.getMessage());
            } else {
                ex.printStackTrace();
                showError("Something went wrong: " + ex.getMessage());
            }
        });

        registerButton.setDisable(true);
        statusLabel.setTextFill(Color.GRAY);
        statusLabel.setText("Creating account...");

        Thread t = new Thread(task, "register-task");
        t.setDaemon(true);
        t.start();
    }

    @FXML
    private void goToLogin(ActionEvent event) {
        SceneNavigator.switchTo(registerButton, "Login.fxml");
    }

    /** @return an error message, or null if everything is valid */
    private String validate(String username, String email, String password, String confirm, UserType type) {
        if (username.isEmpty()) return "Username is required.";
        if (username.length() > 100) return "Username must be 100 characters or fewer.";
        if (email.isEmpty()) return "Email is required.";
        if (email.length() > 100 || !EMAIL.matcher(email).matches()) return "Enter a valid email address.";
        if (password.length() < MIN_PASSWORD_LENGTH)
            return "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.";
        if (!password.equals(confirm)) return "Passwords don't match.";
        if (type == null) return "Choose an account type.";
        return null;
    }

    private void clearForm() {
        usernameField.clear();
        emailField.clear();
        passwordField.clear();
        confirmField.clear();
        typeBox.getSelectionModel().select(UserType.STUDENT);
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
