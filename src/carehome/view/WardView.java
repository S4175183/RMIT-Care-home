package carehome.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import carehome.data.DataManager;
import carehome.model.*;
import java.util.HashMap;
import java.util.Map;

public class WardView {
    private Stage stage;
    private User currentUser;
    private DataManager dataManager;
    private Map<Integer, Button> bedButtons = new HashMap<>();
    private TextArea detailsArea;

    public WardView(Stage stage, User user) {
        this.stage = stage;
        this.currentUser = user;
        this.dataManager = DataManager.getInstance();
    }

    public void show() {
        stage.setTitle("Ward Layout - " + currentUser.getRole());

        BorderPane layout = new BorderPane();

        // Top bar
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-background-color: #2c3e50;");
        Label title = new Label("Ward Layout");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        Button backBtn = new Button("Back to Dashboard");
        backBtn.setOnAction(e -> goBack());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topBar.getChildren().addAll(title, spacer, backBtn);

        // Center - two wards with 6 rooms each
        HBox wardsContainer = new HBox(20);
        wardsContainer.setPadding(new Insets(15));
        wardsContainer.setAlignment(Pos.CENTER);

        VBox ward1 = buildWard(1, 1);
        VBox ward2 = buildWard(2, 20); // offset base for ward2 numbering

        wardsContainer.getChildren().addAll(ward1, ward2);

        updateBedColors();

        // Right panel - details
        VBox rightPanel = new VBox(10);
        rightPanel.setPadding(new Insets(12));
        rightPanel.setPrefWidth(230);
        rightPanel.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 0 1;");

        Label detailsTitle = new Label("Bed Details");
        detailsTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        detailsArea = new TextArea();
        detailsArea.setPromptText("Click on a bed to view details...");
        detailsArea.setEditable(false);
        detailsArea.setWrapText(true);
        detailsArea.setPrefHeight(350);

        // Legend
        VBox legend = new VBox(5);
        legend.setPadding(new Insets(10, 0, 0, 0));
        Label legendTitle = new Label("Legend:");
        legendTitle.setStyle("-fx-font-weight: bold;");

        HBox maleBox = new HBox(5);
        Label maleColor = new Label("   ");
        maleColor.setStyle("-fx-background-color: #add8e6; -fx-border-color: #4169e1;");
        maleBox.getChildren().addAll(maleColor, new Label("Male"));

        HBox femaleBox = new HBox(5);
        Label femaleColor = new Label("   ");
        femaleColor.setStyle("-fx-background-color: #ffb6c1; -fx-border-color: #e74c3c;");
        femaleBox.getChildren().addAll(femaleColor, new Label("Female"));

        HBox availableBox = new HBox(5);
        Label availableColor = new Label("   ");
        availableColor.setStyle("-fx-background-color: #e8e8e8; -fx-border-color: #bdbdbd;");
        availableBox.getChildren().addAll(availableColor, new Label("Available"));

        legend.getChildren().addAll(legendTitle, maleBox, femaleBox, availableBox);

        rightPanel.getChildren().addAll(detailsTitle, detailsArea, legend);

        layout.setTop(topBar);
        layout.setCenter(wardsContainer);
        layout.setRight(rightPanel);

        Scene scene = new Scene(layout, 1100, 650);
        stage.setScene(scene);
        stage.show();
    }

    private Button createBedButton(int bedNumber) {
        Button btn = new Button("Bed " + bedNumber);
        btn.setMinSize(80, 60);
        btn.setStyle("-fx-background-color: #e8e8e8; -fx-border-color: #bdbdbd; -fx-border-width: 2; " +
                "-fx-border-radius: 5; -fx-background-radius: 5; -fx-font-weight: bold;");
        if (isIsolation(bedNumber)) {
            btn.setStyle("-fx-background-color: #e8e8e8; -fx-border-color: #8e44ad; -fx-border-width: 3; " +
                    "-fx-border-radius: 5; -fx-background-radius: 5; -fx-font-weight: bold;");
            btn.setTooltip(new Tooltip("Isolation Bed"));
        }

        btn.setOnAction(e -> {
            showBedDetails(bedNumber);
            if (currentUser.getRole() == User.UserRole.MANAGER && !dataManager.isBedOccupied(bedNumber)) {
                promptAssignResidentToBed(bedNumber);
            } else if (currentUser.getRole() == User.UserRole.NURSE && dataManager.isBedOccupied(bedNumber)) {
                promptMoveResident(bedNumber);
            }
        });

        return btn;
    }

    private void updateBedColors() {
        for (int bedNum = 1; bedNum <= dataManager.getMaxBedNumber(); bedNum++) {
            Button btn = bedButtons.get(bedNum);
            if (dataManager.isBedOccupied(bedNum)) {
                Resident resident = dataManager.getResidentByBed(bedNum);
                if (resident != null) {
                    if ("Male".equals(resident.getGender())) {
                        btn.setStyle("-fx-background-color: #add8e6; -fx-border-color: #4169e1; " +
                                "-fx-border-width: 2; -fx-border-radius: 5; -fx-background-radius: 5; " +
                                "-fx-font-weight: bold; -fx-text-fill: #1e3a8a;");
                    } else {
                        btn.setStyle("-fx-background-color: #ffb6c1; -fx-border-color: #e74c3c; " +
                                "-fx-border-width: 2; -fx-border-radius: 5; -fx-background-radius: 5; " +
                                "-fx-font-weight: bold; -fx-text-fill: #c62828;");
                    }
                }
            } else if (btn != null) {
                String base = "-fx-background-color: #e8e8e8; -fx-border-width: 2; -fx-border-radius: 5; -fx-background-radius: 5; -fx-font-weight: bold;";
                if (isIsolation(bedNum)) {
                    btn.setStyle(base.replace("-fx-border-width: 2", "-fx-border-width: 3") + " -fx-border-color: #8e44ad;");
                } else {
                    btn.setStyle(base + " -fx-border-color: #bdbdbd;");
                }
            }
        }
    }

    private boolean isIsolation(int bedNumber) {
        // Ward1 Room1 Bed1 => global bed 1; Ward2 Room1 Bed1 => global bed 20
        return bedNumber == 1 || bedNumber == 20;
    }

    private VBox buildWard(int wardNumber, int startBedIndex) {
        // Rooms per ward: [1,2,4,4,4,4]
        int[] roomSizes = new int[]{1,2,4,4,4,4};
        VBox wardBox = new VBox(12);
        wardBox.setAlignment(Pos.TOP_CENTER);
        Label header = new Label("Ward " + wardNumber);
        header.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        GridPane roomsGrid = new GridPane();
        roomsGrid.setHgap(12);
        roomsGrid.setVgap(12);

        int bedCounter = startBedIndex;
        for (int r = 0; r < 6; r++) {
            int bedsInRoom = roomSizes[r];
            GridPane roomPane = new GridPane();
            roomPane.setHgap(6);
            roomPane.setVgap(6);
            roomPane.setStyle("-fx-padding: 8; -fx-border-color: #9e9e9e; -fx-border-radius: 4;");

            int cols = bedsInRoom == 1 ? 1 : 2;
            int rows = (int)Math.ceil(bedsInRoom / (double)cols);
            for (int i = 0; i < bedsInRoom; i++) {
                int row = i / cols;
                int col = i % cols;
                int bedNumber = bedCounter++;
                Button bedBtn = createBedButton(bedNumber);
                bedButtons.put(bedNumber, bedBtn);
                roomPane.add(bedBtn, col, row);
            }

            int gridRow = r / 2;
            int gridCol = r % 2;
            roomsGrid.add(roomPane, gridCol, gridRow);
        }

        wardBox.getChildren().addAll(header, roomsGrid);
        return wardBox;
    }

    private void showBedDetails(int bedNumber) {
        if (!dataManager.isBedOccupied(bedNumber)) {
            detailsArea.setText("Bed " + bedNumber + "\n\n" +
                    "Status: AVAILABLE\n\n" +
                    "No resident assigned to this bed.");
            return;
        }

        Resident resident = dataManager.getResidentByBed(bedNumber);
        if (resident == null) return;

        StringBuilder details = new StringBuilder();
        details.append("Bed ").append(bedNumber).append("\n\n");
        details.append("Status: OCCUPIED\n\n");
        details.append("=== RESIDENT INFO ===\n");
        details.append("Name: ").append(resident.getName()).append("\n");
        details.append("Age: ").append(resident.getAge()).append("\n");
        details.append("Gender: ").append(resident.getGender()).append("\n");
        details.append("Admitted: ").append(resident.getAdmissionDate()).append("\n\n");

        // Show different info based on role
        switch (currentUser.getRole()) {
            case MANAGER:
                details.append("=== CONTACT INFO ===\n");
                details.append(resident.getEmergencyContact()).append("\n\n");
                details.append("=== MEDICAL INFO ===\n");
                details.append(resident.getMedicalInfo()).append("\n");
                break;

            case DOCTOR:
                details.append("=== MEDICAL INFO ===\n");
                details.append(resident.getMedicalInfo()).append("\n\n");

                details.append("=== PRESCRIPTIONS ===\n");
                var prescriptions = dataManager.getPrescriptionsByResident(resident.getId());
                if (prescriptions.isEmpty()) {
                    details.append("No prescriptions\n");
                } else {
                    for (var p : prescriptions) {
                        details.append("• ").append(p.getMedicationName())
                                .append(" - ").append(p.getDosage()).append("\n");
                    }
                }
                break;

            case NURSE:
                details.append("=== CARE NOTES ===\n");
                details.append(resident.getMedicalInfo()).append("\n\n");

                details.append("=== PENDING MEDICATIONS ===\n");
                var presc = dataManager.getPrescriptionsByResident(resident.getId());
                if (presc.isEmpty()) {
                    details.append("No medications\n");
                } else {
                    for (var p : presc) {
                        details.append("• ").append(p.getMedicationName())
                                .append(" - ").append(p.getFrequency()).append("\n");
                    }
                }
                break;
        }

        detailsArea.setText(details.toString());
    }

    private void promptAssignResidentToBed(int bedNumber) {
        var residents = dataManager.getActiveResidents();
        if (residents.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("No Residents");
            alert.setContentText("No active residents available to assign.");
            alert.showAndWait();
            return;
        }
        ChoiceDialog<Resident> dialog = new ChoiceDialog<>(residents.get(0), residents);
        dialog.setTitle("Assign Resident to Bed");
        dialog.setHeaderText("Select a resident to assign to bed " + bedNumber);
        dialog.showAndWait().ifPresent(resident -> {
            if (resident.getBedNumber() > 0) {
                Alert a = new Alert(Alert.AlertType.WARNING);
                a.setTitle("Already Assigned");
                a.setContentText("Resident is already assigned to bed " + resident.getBedNumber());
                a.showAndWait();
                return;
            }
            if (dataManager.isBedOccupied(bedNumber)) {
                Alert a = new Alert(Alert.AlertType.ERROR);
                a.setTitle("Bed Occupied");
                a.setContentText("Selected bed is occupied.");
                a.showAndWait();
                return;
            }
            dataManager.assignBed(resident.getId(), bedNumber);
            updateBedColors();
            showBedDetails(bedNumber);
        });
    }

    private void promptMoveResident(int fromBedNumber) {
        Resident resident = dataManager.getResidentByBed(fromBedNumber);
        if (resident == null) return;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Move Resident");
        dialog.setHeaderText("Move " + resident.getName() + " from bed " + fromBedNumber + " to:");

        ComboBox<Integer> bedBox = new ComboBox<>();
        for (int i = 1; i <= dataManager.getMaxBedNumber(); i++) {
            if (!dataManager.isBedOccupied(i)) bedBox.getItems().add(i);
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.add(new Label("New Bed:"), 0, 0);
        grid.add(bedBox, 1, 0);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.OK && bedBox.getValue() != null) {
                // vacate old and assign new
                dataManager.assignBed(resident.getId(), bedBox.getValue());
                updateBedColors();
                showBedDetails(bedBox.getValue());
            }
        });
    }

    private void goBack() {
        switch (currentUser.getRole()) {
            case MANAGER:
                new ManagerDashboard(stage, currentUser).show();
                break;
            case DOCTOR:
                new DoctorDashboard(stage, currentUser).show();
                break;
            case NURSE:
                new NurseDashboard(stage, currentUser).show();
                break;
        }
    }
}
