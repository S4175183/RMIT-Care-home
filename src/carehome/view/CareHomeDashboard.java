package carehome.view;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.Optional;

public class CareHomeDashboard extends Application {

    // Variables for residents and beds
    ArrayList<Resident> residentList = new ArrayList<>();
    int[] bedOccupied = new int[21]; // 0-20, using 1-20 for beds
    TextArea residentInfo;
    Button[] bedButtons = new Button[21];
    int residentCounter = 1;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Care Home Management System");

        // Top title bar
        Label title = new Label("Care Home Dashboard");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        HBox topBar = new HBox(title);
        topBar.setAlignment(Pos.CENTER);
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-background-color: #2c3e50;");

        // Left side buttons
        VBox leftPanel = new VBox(10);
        leftPanel.setPadding(new Insets(10));
        leftPanel.setStyle("-fx-background-color: white;");

        Button addResidentBtn = new Button("Add Resident");
        Button assignBedBtn = new Button("Assign Bed");
        Button viewBedsBtn = new Button("View Beds");
        Button dischargeBtn = new Button("Discharge Resident");

        // Make buttons look nice
        addResidentBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px;");
        assignBedBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px;");
        viewBedsBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px;");
        dischargeBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px;");

        addResidentBtn.setMaxWidth(Double.MAX_VALUE);
        assignBedBtn.setMaxWidth(Double.MAX_VALUE);
        viewBedsBtn.setMaxWidth(Double.MAX_VALUE);
        dischargeBtn.setMaxWidth(Double.MAX_VALUE);

        leftPanel.getChildren().addAll(addResidentBtn, assignBedBtn, viewBedsBtn, dischargeBtn);
        leftPanel.setPrefWidth(150);

        // Middle part - bed grid
        GridPane bedGrid = new GridPane();
        bedGrid.setPadding(new Insets(10));
        bedGrid.setHgap(10);
        bedGrid.setVgap(10);
        bedGrid.setAlignment(Pos.CENTER);

        // Create 20 beds in 4x5 grid
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 5; col++) {
                int bedNum = (row * 5) + (col + 1);
                Button bed = new Button("Bed " + bedNum);
                bed.setMinSize(80, 40);
                bed.setStyle("-fx-background-color: lightgrey; -fx-border-color: black;");
                bedButtons[bedNum] = bed;

                // Click on bed to see info
                int finalBedNum = bedNum;
                bed.setOnAction(e -> showBedInfo(finalBedNum));

                bedGrid.add(bed, col, row);
            }
        }

        // Right side - resident details
        VBox rightPanel = new VBox(10);
        rightPanel.setPadding(new Insets(10));
        rightPanel.setStyle("-fx-background-color: white;");
        Label residentTitle = new Label("Resident Details");
        residentTitle.setStyle("-fx-font-weight: bold;");
        residentInfo = new TextArea();
        residentInfo.setPromptText("Select a bed or resident...");
        residentInfo.setPrefHeight(200);
        residentInfo.setEditable(false);
        rightPanel.getChildren().addAll(residentTitle, residentInfo);
        rightPanel.setPrefWidth(200);

        // Button actions
        addResidentBtn.setOnAction(e -> addResident());
        assignBedBtn.setOnAction(e -> assignBed());
        viewBedsBtn.setOnAction(e -> viewAllBeds());
        dischargeBtn.setOnAction(e -> dischargeResident());

        // Put everything together
        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setLeft(leftPanel);
        root.setCenter(bedGrid);
        root.setRight(rightPanel);

        Scene scene = new Scene(root, 900, 500);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Method to add new resident
    private void addResident() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Resident");
        dialog.setHeaderText("Enter resident details");

        ButtonType addButton = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        TextField ageField = new TextField();
        TextField medicalField = new TextField();
        TextField contactField = new TextField();

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Age:"), 0, 1);
        grid.add(ageField, 1, 1);
        grid.add(new Label("Medical Info:"), 0, 2);
        grid.add(medicalField, 1, 2);
        grid.add(new Label("Contact:"), 0, 3);
        grid.add(contactField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == addButton) {
            String name = nameField.getText();
            String age = ageField.getText();
            String medical = medicalField.getText();
            String contact = contactField.getText();

            if (!name.isEmpty() && !age.isEmpty()) {
                Resident newResident = new Resident(residentCounter, name, age, medical, contact);
                residentList.add(newResident);
                residentCounter++;

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Resident added successfully!");
                alert.showAndWait();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setContentText("Please fill in all required fields!");
                alert.showAndWait();
            }
        }
    }

    // Method to assign bed to resident
    private void assignBed() {
        if (residentList.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Residents");
            alert.setContentText("Please add residents first!");
            alert.showAndWait();
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Assign Bed");
        dialog.setHeaderText("Select resident and bed");

        ButtonType assignButton = new ButtonType("Assign", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(assignButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<String> residentBox = new ComboBox<>();
        ComboBox<Integer> bedBox = new ComboBox<>();

        // Add unassigned residents
        for (Resident r : residentList) {
            if (r.bedNumber == 0) {
                residentBox.getItems().add(r.name + " (ID: " + r.id + ")");
            }
        }

        // Add available beds
        for (int i = 1; i <= 20; i++) {
            if (bedOccupied[i] == 0) {
                bedBox.getItems().add(i);
            }
        }

        grid.add(new Label("Resident:"), 0, 0);
        grid.add(residentBox, 1, 0);
        grid.add(new Label("Bed:"), 0, 1);
        grid.add(bedBox, 1, 1);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == assignButton) {
            String selectedResident = residentBox.getValue();
            Integer selectedBed = bedBox.getValue();

            if (selectedResident != null && selectedBed != null) {
                // Get resident ID from selection
                int residentId = Integer.parseInt(selectedResident.split("ID: ")[1].replace(")", ""));

                // Find and update resident
                for (Resident r : residentList) {
                    if (r.id == residentId) {
                        r.bedNumber = selectedBed;
                        bedOccupied[selectedBed] = residentId;
                        break;
                    }
                }

                // Update bed button color
                bedButtons[selectedBed].setStyle("-fx-background-color: #ffcccb; -fx-border-color: black;");

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setContentText("Bed assigned successfully!");
                alert.showAndWait();
            }
        }
    }

    // Method to view all beds
    private void viewAllBeds() {
        String bedStatus = "BED STATUS:\n\n";
        int occupied = 0;

        for (int i = 1; i <= 20; i++) {
            bedStatus += "Bed " + i + ": ";
            if (bedOccupied[i] != 0) {
                // Find resident name
                for (Resident r : residentList) {
                    if (r.id == bedOccupied[i]) {
                        bedStatus += "OCCUPIED - " + r.name + "\n";
                        occupied++;
                        break;
                    }
                }
            } else {
                bedStatus += "AVAILABLE\n";
            }
        }

        bedStatus += "\nTotal Beds: 20\n";
        bedStatus += "Occupied: " + occupied + "\n";
        bedStatus += "Available: " + (20 - occupied);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Bed Status");
        alert.setHeaderText("Current Bed Occupancy");
        alert.setContentText(bedStatus);
        alert.showAndWait();
    }

    // Method to discharge resident
    private void dischargeResident() {
        if (residentList.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Residents");
            alert.setContentText("No residents to discharge!");
            alert.showAndWait();
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Discharge Resident");
        dialog.setHeaderText("Select bed to discharge from");

        ButtonType dischargeButton = new ButtonType("Discharge", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(dischargeButton, ButtonType.CANCEL);

        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));

        ComboBox<String> bedBox = new ComboBox<>();

        // Add occupied beds
        for (int i = 1; i <= 20; i++) {
            if (bedOccupied[i] != 0) {
                for (Resident r : residentList) {
                    if (r.id == bedOccupied[i]) {
                        bedBox.getItems().add("Bed " + i + " - " + r.name);
                        break;
                    }
                }
            }
        }

        vbox.getChildren().addAll(new Label("Select bed:"), bedBox);
        dialog.getDialogPane().setContent(vbox);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == dischargeButton) {
            String selected = bedBox.getValue();

            if (selected != null) {
                int bedNum = Integer.parseInt(selected.split(" ")[1]);

                // Find and update resident
                for (Resident r : residentList) {
                    if (r.bedNumber == bedNum) {
                        r.bedNumber = 0;
                        break;
                    }
                }

                bedOccupied[bedNum] = 0;
                bedButtons[bedNum].setStyle("-fx-background-color: lightgrey; -fx-border-color: black;");

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setContentText("Resident discharged successfully!");
                alert.showAndWait();
            }
        }
    }

    // Show bed information when clicked
    private void showBedInfo(int bedNum) {
        if (bedOccupied[bedNum] == 0) {
            residentInfo.setText("Bed " + bedNum + "\n\nStatus: AVAILABLE\n\nNo resident assigned.");
        } else {
            for (Resident r : residentList) {
                if (r.id == bedOccupied[bedNum]) {
                    residentInfo.setText(
                            "Bed " + bedNum + "\n\n" +
                                    "Status: OCCUPIED\n\n" +
                                    "Resident: " + r.name + "\n" +
                                    "Age: " + r.age + "\n" +
                                    "Medical: " + r.medicalInfo + "\n" +
                                    "Contact: " + r.contact
                    );
                    break;
                }
            }
        }
    }

    // Resident class
    class Resident {
        int id;
        String name;
        String age;
        String medicalInfo;
        String contact;
        int bedNumber;

        Resident(int id, String name, String age, String medicalInfo, String contact) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.medicalInfo = medicalInfo;
            this.contact = contact;
            this.bedNumber = 0; // 0 means not assigned
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}