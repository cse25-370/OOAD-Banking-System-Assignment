package banking.service;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;

import java.io.IOException;

/** Loads another FXML view in the current application window. */
public final class ViewNavigator {
    private ViewNavigator() {}
    public static void show(Node source, String fxml, String title) {
        try {
            Parent root = FXMLLoader.load(ViewNavigator.class.getResource("/banking/view/" + fxml));
            Stage stage = (Stage) source.getScene().getWindow();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (IOException | NullPointerException ex) {
            throw new IllegalStateException("Could not load screen: " + fxml, ex);
        }
    }
}
