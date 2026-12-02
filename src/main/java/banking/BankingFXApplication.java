
package banking;

import banking.database.DatabaseManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class BankingFXApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // Initialize the database before opening the application.
        DatabaseManager.initialize();

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/banking/view/login.fxml")
        );

        stage.setTitle("Banking System - Login");
        stage.setScene(new Scene(loader.load(), 650, 600));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
