package carehome.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import carehome.data.DataManager;
import carehome.model.*;
import java.util.List;

public class DoctorDashboard {
    private final Stage stage;
    private final User currentUser;
    private final DataManager dataManager;

    public DoctorDashboard(Stage stage, User user) {
        this.stage = stage;
        this.currentUser = user;
        this.dataManager = DataManager.getInstance();
    }

    public void show() {
        stage.setTitle("Doctor Dashboard");

        BorderPane layout = new BorderPane();

        // Top bar
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-background-color: #27ae60;");
        Label title = new Label("Doctor Dashboard - Dr. " + currentUser.getUsername());
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        Button logoutBtn = new Button("Logout");
        logoutBtn.setOnAction(e -> logout());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topBar.getChildren().addAll(title, spacer, logoutBtn);

        // Center - buttons
        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(30));

        Button viewWardsBtn = createDashboardButton("View Wards");
        Button viewPatientsBtn = createDashboardButton("View Patients");
        Button createPrescriptionBtn = createDashboardButton("Create Prescription");
        Button viewPrescriptionsBtn = createDashboardButton("View Prescriptions");

        viewWardsBtn.setOnAction(e -> openWardView());
        viewPatientsBtn.setOnAction(e -> viewPatients());
        createPrescriptionBtn.setOnAction(e -> createPrescription());
        viewPrescriptionsBtn.setOnAction(e -> viewPrescriptions());

        centerBox.getChildren().addAll(viewWardsBtn, viewPatientsBtn,
                createPrescriptionBtn, viewPrescriptionsBtn);

        layout.setTop(topBar);
        layout.setCenter(centerBox);

        Scene scene = new Scene(layout, 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    private Button createDashboardButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 16px;");
        btn.setPrefWidth(300);
        btn.setPrefHeight(50);
        return btn;
    }

    private void openWardView() {
        new WardView(stage, currentUser).show();
    }

    private void viewPatients() {
        List<Resident> residents = dataManager.getActiveResidents();
        if (residents.isEmpty()) {
            showAlert("No Patients", "No active residents in the system.");
            return;
        }

        // Create list view
        ListView<String> listView = new ListView<>();
        for (Resident r : residents) {
            String info = r.getName() + " (Age: " + r.getAge() + ", Bed: " +
                    (r.getBedNumber() > 0 ? r.getBedNumber() : "Not assigned") + ")";
            listView.getItems().add(info);
        }

        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.getChildren().addAll(new Label("Active Patients:"), listView);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Patients List");
        alert.getDialogPane().setContent(vbox);
        alert.showAndWait();
    }

    private void createPrescription() {
        List<Resident> residents = dataManager.getActiveResidents();
        if (residents.isEmpty()) {
            showAlert("No Patients", "No active residents to prescribe medication.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create Prescription");
        dialog.setHeaderText("Enter prescription details");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<Resident> patientBox = new ComboBox<>();
        patientBox.getItems().addAll(residents);

        TextField medicationField = new TextField();
        TextField dosageField = new TextField();
        TextField frequencyField = new TextField();
        TextArea instructionsArea = new TextArea();
        instructionsArea.setPrefRowCount(3);

        grid.add(new Label("Patient:"), 0, 0);
        grid.add(patientBox, 1, 0);
        grid.add(new Label("Medication:"), 0, 1);
        grid.add(medicationField, 1, 1);
        grid.add(new Label("Dosage:"), 0, 2);
        grid.add(dosageField, 1, 2);
        grid.add(new Label("Frequency:"), 0, 3);
        grid.add(frequencyField, 1, 3);
        grid.add(new Label("Instructions:"), 0, 4);
        grid.add(instructionsArea, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK && patientBox.getValue() != null) {
                Prescription prescription = new Prescription(
                        0,
                        patientBox.getValue().getId(),
                        currentUser.getUserId(),
                        medicationField.getText(),
                        dosageField.getText(),
                        frequencyField.getText(),
                        instructionsArea.getText()
                );
                try {
                    dataManager.addPrescription(prescription, currentUser);
                    showInfo("Success", "Prescription created successfully!");
                } catch (Exception ex) {
                    showAlert("Not Allowed", ex.getMessage());
                }
            }
        });
    }

    private void viewPrescriptions() {
        List<Resident> residents = dataManager.getActiveResidents();
        if (residents.isEmpty()) {
            showAlert("No Patients", "No patients in the system.");
            return;
        }

        ChoiceDialog<Resident> dialog = new ChoiceDialog<>(residents.get(0), residents);
        dialog.setTitle("View Prescriptions");
        dialog.setHeaderText("Select patient to view prescriptions");

        // Use Resident's toString() for display
        dialog.showAndWait().ifPresent(resident -> {
            List<Prescription> prescriptions = dataManager.getPrescriptionsByResident(resident.getId());

            if (prescriptions.isEmpty()) {
                showInfo("No Prescriptions", "No prescriptions found for " + resident.getName());
                return;
            }

            StringBuilder info = new StringBuilder();
            info.append("Prescriptions for ").append(resident.getName()).append(":\n\n");
            for (Prescription p : prescriptions) {
                info.append("Medication: ").append(p.getMedicationName()).append("\n");
                info.append("Dosage: ").append(p.getDosage()).append("\n");
                info.append("Frequency: ").append(p.getFrequency()).append("\n");
                info.append("Instructions: ").append(p.getInstructions()).append("\n");
                info.append("Created: ").append(p.getDateCreated()).append("\n");
                info.append("---\n\n");
            }

            TextArea textArea = new TextArea(info.toString());
            textArea.setEditable(false);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Prescriptions");
            alert.getDialogPane().setContent(textArea);
            alert.showAndWait();
        });
    }

    private void logout() {
        new LoginScreen(stage).show();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
