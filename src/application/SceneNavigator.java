package application;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;

/**
 * Swaps the current window's content to another FXML view.
 */
public final class SceneNavigator {

    private SceneNavigator() { }

    public static Parent load(String fxmlName) {
        URL url = SceneNavigator.class.getResource("/application/view/" + fxmlName);
        if (url == null) {
            throw new IllegalStateException("FXML not found: " + fxmlName);
        }
        try {
            return FXMLLoader.load(url);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load " + fxmlName, e);
        }
    }

    /** Replace the scene that 'anyNodeOnScreen' belongs to with the given view. */
    public static void switchTo(Node anyNodeOnScreen, String fxmlName) {
        anyNodeOnScreen.getScene().setRoot(load(fxmlName));
    }
}
