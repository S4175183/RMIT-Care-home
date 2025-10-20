package carehome.app;

import javafx.application.Application;
import javafx.stage.Stage;
import carehome.view.LoginScreen;
import carehome.data.DataManager;
import carehome.util.DatabaseSetup;
import carehome.dao.UserDAO;

public class CareHomeApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Ensure DB schema and default users exist on every launch
        DatabaseSetup.createTables();
        UserDAO.upsertUserByUsername("manager", "pass123", "MANAGER", "System", "Manager", "");
        UserDAO.upsertUserByUsername("doctor", "pass123", "DOCTOR", "System", "Doctor", "");
        UserDAO.upsertUserByUsername("nurse", "pass123", "NURSE", "System", "Nurse", "");

        LoginScreen loginScreen = new LoginScreen(primaryStage);
        loginScreen.show();

        // Data automatically persists to database - no need to save on exit
        primaryStage.setOnCloseRequest(e -> {
            System.out.println("Application closed. All data saved to database.");
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}