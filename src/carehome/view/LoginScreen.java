package carehome.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import carehome.data.DataManager;
import carehome.model.User;


public class LoginScreen {
    private Stage stage;
    private DataManager dataManager;

    public LoginScreen(Stage stage) {
        this.stage = stage;
        this.dataManager = DataManager.getInstance();
    }

    public void show() {
        stage.setTitle("Care Home Management - Login");

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));
        layout.setStyle("-fx-background-color: #f0f0f0;");

        Label title = new Label("Care Home Management System");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label subtitle = new Label("Please login to continue");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(300);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(300);

        Button loginButton = new Button("Login");
        loginButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px;");
        loginButton.setPrefWidth(300);

        Label infoLabel = new Label("Default logins:\nmanager/pass123\ndoctor/pass123\nnurse/pass123");
        infoLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #888;");

        loginButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            User user = dataManager.authenticateUser(username, password);
            if (user != null) {
                openDashboard(user);
            } else {
                showAlert("Login Failed", "Invalid username or password");
            }
        });

        layout.getChildren().addAll(title, subtitle, usernameField, passwordField, loginButton, infoLabel);

        Scene scene = new Scene(layout, 500, 400);
        stage.setScene(scene);
        stage.show();
    }

    private void openDashboard(User user) {
        switch (user.getRole()) {
            case MANAGER:
                new ManagerDashboard(stage, user).show();
                break;
            case DOCTOR:
                new DoctorDashboard(stage, user).show();
                break;
            case NURSE:
                new NurseDashboard(stage, user).show();
                break;
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
