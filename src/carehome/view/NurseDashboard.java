package carehome.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import carehome.data.DataManager;
import carehome.model.*;
import java.util.ArrayList;
import java.util.List;

public class NurseDashboard {
    private final Stage stage;
    private final User currentUser;
    private final DataManager dataManager;

    public NurseDashboard(Stage stage, User user) {
        this.stage = stage;
        this.currentUser = user;
        this.dataManager = DataManager.getInstance();
    }

    public void show() {
        stage.setTitle("Nurse Dashboard");

        BorderPane layout = new BorderPane();

        // Top bar
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-background-color: #e74c3c;");
        Label title = new Label("Nurse Dashboard - " + currentUser.getUsername());
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        Button logoutBtn = new Button("Logout");
        logoutBtn.setOnAction(e -> logout());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topBar.getChildren().addAll(title, spacer, logoutBtn);

        // Center - main buttons
        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(30));

        Button viewWardsBtn = createDashboardButton("View Wards");
        Button viewPatientsBtn = createDashboardButton("View My Patients");
        Button viewPrescriptionsBtn = createDashboardButton("View Prescriptions");
        Button changeBedBtn = createDashboardButton("Change Bed");

        viewWardsBtn.setOnAction(e -> openWardView());
        viewPatientsBtn.setOnAction(e -> viewPatients());
        viewPrescriptionsBtn.setOnAction(e -> viewPrescriptions());
        changeBedBtn.setOnAction(e -> changeBed());

        centerBox.getChildren().addAll(viewWardsBtn, viewPatientsBtn, viewPrescriptionsBtn, changeBedBtn);

        layout.setTop(topBar);
        layout.setCenter(centerBox);

        Scene scene = new Scene(layout, 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    private Button createDashboardButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 16px;");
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

        ListView<String> listView = new ListView<>();
        for (Resident r : residents) {
            String info = r.getName() + " - Bed " +
                    (r.getBedNumber() > 0 ? r.getBedNumber() : "Not assigned") +
                    " (Age: " + r.getAge() + ", " + r.getGender() + ")";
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

    private void changeBed() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Change Bed");

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));

        var residents = dataManager.getActiveResidents();
        ComboBox<Resident> residentBox = new ComboBox<>();
        residentBox.getItems().addAll(residents);
        residentBox.setConverter(new javafx.util.StringConverter<Resident>() {
            @Override public String toString(Resident r) { return r == null ? "" : r.getName() + " (Bed " + (r.getBedNumber()>0?r.getBedNumber():"-") + ")"; }
            @Override public Resident fromString(String s) { return null; }
        });

        ComboBox<Integer> bedBox = new ComboBox<>();
        residentBox.setOnAction(e -> {
            bedBox.getItems().clear();
            Resident r = residentBox.getValue();
            if (r == null) return;
            for (int b = 1; b <= dataManager.getMaxBedNumber(); b++) {
                if (b == 1 || b == 20) continue; // skip isolation
                if (!dataManager.isBedOccupied(b)) {
                    // gender compatibility: room cannot mix genders
                    int[] range = roomRangeForBed(b);
                    boolean ok = true;
                    for (int x = range[0]; x <= range[1]; x++) {
                        var in = dataManager.getResidentByBed(x);
                        if (in != null && !in.getGender().equals(r.getGender())) { ok = false; break; }
                    }
                    if (ok) bedBox.getItems().add(b);
                }
            }
        });

        grid.add(new Label("Resident:"), 0, 0);
        grid.add(residentBox, 1, 0);
        grid.add(new Label("New Bed:"), 0, 1);
        grid.add(bedBox, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.OK && residentBox.getValue() != null && bedBox.getValue() != null) {
                dataManager.assignBed(residentBox.getValue().getId(), bedBox.getValue());
                dataManager.logAction(currentUser.getUserId(), "Changed bed of " + residentBox.getValue().getName() + " to " + bedBox.getValue());
                showInfo("Success", "Bed changed.");
            }
        });
    }

    // Maps bed -> room range used for gender compatibility
    private int[] roomRangeForBed(int bed) {
        int[][] ranges = new int[][]{{1,1},{2,3},{4,7},{8,11},{12,15},{16,19},{20,20},{21,22},{23,26},{27,30},{31,34},{35,38}};
        for (int[] r : ranges) { if (bed>=r[0] && bed<=r[1]) return r; }
        return new int[]{bed,bed};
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
