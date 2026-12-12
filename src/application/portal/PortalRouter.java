package application.portal;

import application.SceneNavigator;
import application.data.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

/**
 * The ONLY way into the student and staff pages.
 *
 * The page a user gets is decided by the role stored in the database
 * (users.user_type), not by anything the user can click. There is no screen
 * that shows both pages, and each page also refuses to build for the wrong role.
 */
public final class PortalRouter {

    private static final double LOGIN_WIDTH = 420;
    private static final double LOGIN_HEIGHT = 520;
    private static final double PORTAL_WIDTH = 850;
    private static final double PORTAL_HEIGHT = 650;

    private PortalRouter() { }

    /** Send a freshly logged-in user to the landing page for their role. */
    public static void open(Node anyNodeOnScreen, User user) {

        Parent page = switch (user.type()) {
            case STUDENT -> StudentPortal.create(user);
            case STAFF -> StaffPortal.create(user);
        };

        Stage stage = (Stage) anyNodeOnScreen.getScene().getWindow();
        stage.setScene(new Scene(page, PORTAL_WIDTH, PORTAL_HEIGHT));
        stage.setTitle("Smart Campus Help Desk - " + user.type());
        stage.centerOnScreen();
    }

    /** Throw the user back to the login screen. */
    public static void logout(Node anyNodeOnScreen) {

        Stage stage = (Stage) anyNodeOnScreen.getScene().getWindow();
        stage.setScene(new Scene(SceneNavigator.load("Login.fxml"), LOGIN_WIDTH, LOGIN_HEIGHT));
        stage.setTitle("Project 2");
        stage.centerOnScreen();
    }

    /** Top bar shared by both pages: who is signed in, plus a log out button. */
    static HBox header(User user) {

        Label signedIn = new Label(
                "Signed in as " + user.username() + " (" + user.type() + ")"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutButton = new Button("Log out");
        logoutButton.setOnAction(event -> logout(logoutButton));

        HBox bar = new HBox(10, signedIn, spacer, logoutButton);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 20, 10, 20));
        bar.setStyle(
                "-fx-background-color: #f2f2f2;"
                        + "-fx-border-color: #d0d0d0;"
                        + "-fx-border-width: 0 0 1 0;"
        );

        return bar;
    }
}
