package carehome.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import carehome.data.DataManager;
import carehome.model.User;
import carehome.model.Resident;
import carehome.model.Staff;
import carehome.dao.UserDAO;
import carehome.dao.ShiftDAO;
import carehome.util.DatabaseSetup;
import java.util.List;

public class ManagerDashboard {
    private Stage stage;
    private User currentUser;
    private DataManager dataManager;

    public ManagerDashboard(Stage stage, User user) {
        this.stage = stage;
        this.currentUser = user;
        this.dataManager = DataManager.getInstance();
    }

    public void show() {
        stage.setTitle("Manager Dashboard");

        BorderPane layout = new BorderPane();

        // Top bar
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-background-color: #2c3e50;");
        Label title = new Label("Manager Dashboard - " + currentUser.getUsername());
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
        Button addResidentBtn = createDashboardButton("Add Resident");
        Button dischargeBtn = createDashboardButton("Discharge Resident");
        Button changeBedBtn = createDashboardButton("Change Bed");
        Button addStaffBtn = createDashboardButton("Add Staff");
        Button modifyStaffBtn = createDashboardButton("Modify Staff");
        Button assignShiftBtn = createDashboardButton("Shift Management");
        Button viewLogsBtn = createDashboardButton("View System Logs");

        viewWardsBtn.setOnAction(e -> openWardView());
        addResidentBtn.setOnAction(e -> addResident());
        dischargeBtn.setOnAction(e -> dischargeResident());
        addStaffBtn.setOnAction(e -> addStaff());
        modifyStaffBtn.setOnAction(e -> modifyStaff());
        assignShiftBtn.setOnAction(e -> openShiftManagement());
        changeBedBtn.setOnAction(e -> changeBed());
        viewLogsBtn.setOnAction(e -> viewLogs());

        centerBox.getChildren().addAll(viewWardsBtn, addResidentBtn, dischargeBtn, changeBedBtn,
                addStaffBtn, modifyStaffBtn, assignShiftBtn, viewLogsBtn);

        layout.setTop(topBar);
        layout.setCenter(centerBox);

        Scene scene = new Scene(layout, 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    private Button createDashboardButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 16px;");
        btn.setPrefWidth(300);
        btn.setPrefHeight(50);
        return btn;
    }

    private void openWardView() {
        new WardView(stage, currentUser).show();
    }

    private void addResident() {
        // Dialog to add resident
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Resident");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        TextField ageField = new TextField();
        ComboBox<String> genderBox = new ComboBox<>();
        genderBox.getItems().addAll("Male", "Female");
        TextField medicalField = new TextField();
        TextField contactField = new TextField();
        CheckBox isolationBox = new CheckBox("Isolation bed required");

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Age:"), 0, 1);
        grid.add(ageField, 1, 1);
        grid.add(new Label("Gender:"), 0, 2);
        grid.add(genderBox, 1, 2);
        grid.add(new Label("Medical Info:"), 0, 3);
        grid.add(medicalField, 1, 3);
        grid.add(new Label("Emergency Contact:"), 0, 4);
        grid.add(contactField, 1, 4);
        grid.add(isolationBox, 1, 5);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    if (nameField.getText() == null || nameField.getText().isBlank() || 
                        ageField.getText() == null || ageField.getText().isBlank() || 
                        genderBox.getValue() == null) {
                        showAlert("Error", "Please fill all required fields (Name, Age, Gender)!");
                        return;
                    }
                    Resident resident = new Resident(0, nameField.getText(),
                            Integer.parseInt(ageField.getText()),
                            genderBox.getValue(),
                            medicalField.getText() == null ? "" : medicalField.getText(),
                            contactField.getText() == null ? "" : contactField.getText());
                    resident.setIsolation(isolationBox.isSelected());
                    
                    // Use the centralized method that handles both isolation and regular beds
                    dataManager.addResidentAndAutoAssign(resident, currentUser);
                    showInfo("Success", "Resident added and auto-assigned to a suitable bed!");
                } catch (NumberFormatException e) {
                    showAlert("Error", "Age must be a valid number!");
                } catch (carehome.exception.BedCapacityException e) {
                    showAlert("Bed Capacity Error", e.getMessage());
                } catch (Exception e) {
                    showAlert("Error", "Failed to add resident: " + e.getMessage());
                }
            }
        });
    }

    private void dischargeResident() {
        // Show list of residents to discharge
        List<Resident> residents = dataManager.getActiveResidents();
        if (residents.isEmpty()) {
            showAlert("No Residents", "No active residents to discharge.");
            return;
        }

        ChoiceDialog<Resident> dialog = new ChoiceDialog<>(residents.get(0), residents);
        dialog.setTitle("Discharge Resident");
        dialog.setHeaderText("Select resident to discharge");

        dialog.showAndWait().ifPresent(resident -> {
            dataManager.dischargeResident(resident.getId(), currentUser.getUserId());
            showInfo("Success", "Resident discharged successfully!");
        });
    }

    private void addStaff() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Staff");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField firstNameField = new TextField();
        TextField lastNameField = new TextField();
        ComboBox<String> genderBox = new ComboBox<>();
        genderBox.getItems().addAll("Male", "Female");
        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("MANAGER", "DOCTOR", "NURSE");
        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();

        grid.add(new Label("First Name:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Last Name:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Gender:"), 0, 2);
        grid.add(genderBox, 1, 2);
        grid.add(new Label("Role:"), 0, 3);
        grid.add(roleBox, 1, 3);
        grid.add(new Label("Username:"), 0, 4);
        grid.add(usernameField, 1, 4);
        grid.add(new Label("Password:"), 0, 5);
        grid.add(passwordField, 1, 5);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                DatabaseSetup.createTables();
                String username = usernameField.getText();
                UserDAO.upsertUserByUsername(username, passwordField.getText(), roleBox.getValue(), firstNameField.getText(), lastNameField.getText(), genderBox.getValue());
                dataManager.logAction(currentUser.getUserId(), "Created staff account: " + username + " (Role: " + roleBox.getValue() + ")");
                showInfo("Success", "Staff account created successfully!");
            }
        });
    }

    private void modifyStaff() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modify Staff Password");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<User> userBox = new ComboBox<>();
        var users = UserDAO.listByRole("ALL");
        userBox.getItems().addAll(users);
        userBox.setConverter(new javafx.util.StringConverter<User>() {
            @Override public String toString(User u) { return u == null ? "" : u.getUsername() + " (" + u.getRole() + ")"; }
            @Override public User fromString(String s) { return null; }
        });

        PasswordField newPassword = new PasswordField();

        grid.add(new Label("Select Staff:"), 0, 0);
        grid.add(userBox, 1, 0);
        grid.add(new Label("New Password:"), 0, 1);
        grid.add(newPassword, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.OK && userBox.getValue() != null && !newPassword.getText().isBlank()) {
                User selectedUser = userBox.getValue();
                UserDAO.updatePassword(selectedUser.getUserId(), newPassword.getText());
                dataManager.logAction(currentUser.getUserId(), "Changed password for user: " + selectedUser.getUsername());
                showInfo("Success", "Password updated!");
            }
        });
    }

    private void assignShift() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Assign Shifts");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<User> staffBox = new ComboBox<>();
        // default show all; will filter when role is selected
        var allUsers = UserDAO.listByRole("ALL");
        staffBox.getItems().addAll(allUsers);
        staffBox.setConverter(new javafx.util.StringConverter<User>() {
            @Override public String toString(User u) { return u == null ? "" : u.getUsername(); }
            @Override public User fromString(String s) { return null; }
        });

        ComboBox<String> dayBox = new ComboBox<>();
        dayBox.getItems().addAll("MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY");
        ComboBox<String> roleBox = new ComboBox<>(); roleBox.getItems().addAll("MANAGER","DOCTOR","NURSE");
        ComboBox<String> shiftTypeBox = new ComboBox<>(); shiftTypeBox.getItems().addAll("MANAGER_SHIFT","DOCTOR_SHIFT","MORNING_NURSE","AFTERNOON_NURSE");

        grid.add(new Label("Staff:"), 0, 0);
        grid.add(staffBox, 1, 0);
        grid.add(new Label("Day:"), 0, 1);
        grid.add(dayBox, 1, 1);
        grid.add(new Label("Role:"), 0, 2);
        grid.add(roleBox, 1, 2);
        grid.add(new Label("Shift Type:"), 0, 3);
        grid.add(shiftTypeBox, 1, 3);

        // Filter staff options by role choice
        roleBox.setOnAction(e -> {
            String r = roleBox.getValue();
            staffBox.getItems().clear();
            staffBox.getItems().addAll(UserDAO.listByRole(r));
        });

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.OK && staffBox.getValue() != null && dayBox.getValue() != null && roleBox.getValue() != null && shiftTypeBox.getValue() != null) {
                String role = roleBox.getValue();
                String type = shiftTypeBox.getValue();
                java.time.DayOfWeek day = java.time.DayOfWeek.valueOf(dayBox.getValue());
                int userId = staffBox.getValue().getUserId();

                java.time.LocalTime start;
                java.time.LocalTime end;
                long hours;
                if ("MANAGER".equals(role) && "MANAGER_SHIFT".equals(type)) {
                    start = java.time.LocalTime.of(9,0);
                    end = start.plusHours(8);
                    hours = 8;
                } else if ("DOCTOR".equals(role) && "DOCTOR_SHIFT".equals(type)) {
                    start = java.time.LocalTime.of(9,0);
                    end = start.plusHours(1);
                    hours = 1;
                } else if ("NURSE".equals(role) && "MORNING_NURSE".equals(type)) {
                    start = java.time.LocalTime.of(8,0);
                    end = start.plusHours(8);
                    hours = 8;
                } else if ("NURSE".equals(role) && "AFTERNOON_NURSE".equals(type)) {
                    start = java.time.LocalTime.of(14,0);
                    end = start.plusHours(8);
                    hours = 8;
                } else {
                    showAlert("Invalid", "Shift type is not allowed for selected role.");
                    return;
                }

                if (!ShiftDAO.isCompliant(userId, day, start, end)) {
                    // Custom message based on role
                    if ("DOCTOR".equals(role)) {
                        showAlert("Compliance Error", "Daily work hours exceeded (max 2 doctor rounds per day)");
                    } else {
                        showAlert("Compliance Error", "Daily work hours exceeded (max 8 hours per day)");
                    }
                    return;
                }
                ShiftDAO.insertShift(userId, role, day, type, start, end);
                dataManager.logAction(currentUser.getUserId(), "Assigned " + type + " to userId=" + userId + " on " + day);
                showInfo("Success", "Shift assigned!");
            }
        });
    }

    private void openShiftManagement() {
        // Build a simple table-like view per the screenshot
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Shift Management");

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        GridPane header = new GridPane();
        header.setHgap(10);
        header.add(new Label("Staff"), 0, 0);
        header.add(new Label("Day of Week"), 1, 0);
        header.add(new Label("Shift Type"), 2, 0);

        VBox rows = new VBox(4);
        for (var row : ShiftDAO.listAssignmentRows()) {
            GridPane r = new GridPane();
            r.setHgap(10);
            r.add(new Label(row[0]), 0, 0);
            r.add(new Label(row[1]), 1, 0);
            r.add(new Label(row[2]), 2, 0);
            rows.getChildren().add(r);
        }

        // Assignment controls (same as Assign Shift flow)
        HBox controls = new HBox(10);
        ComboBox<User> staffBox = new ComboBox<>(); staffBox.setPrefWidth(350);
        staffBox.getItems().addAll(UserDAO.listByRole("ALL"));
        staffBox.setConverter(new javafx.util.StringConverter<User>() {
            @Override public String toString(User u) { return u == null ? "Select Staff" : (u.getUserId() + " - " + u.getUsername()); }
            @Override public User fromString(String s) { return null; }
        });
        ComboBox<String> dayBox = new ComboBox<>(); dayBox.getItems().addAll("MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY");
        ComboBox<String> typeBox = new ComboBox<>(); typeBox.getItems().addAll("MANAGER_SHIFT","DOCTOR_SHIFT","MORNING_NURSE","AFTERNOON_NURSE");
        Button assignBtn = new Button("Assign");
        assignBtn.setOnAction(e -> {
            User u = staffBox.getValue(); String day = dayBox.getValue(); String type = typeBox.getValue();
            if (u == null || day == null || type == null) return;
            String role = u.getRole().name();
            java.time.LocalTime start; java.time.LocalTime end; long hours;
            
            if ("MANAGER".equals(role) && "MANAGER_SHIFT".equals(type)) {
                start = java.time.LocalTime.of(9,0); end = start.plusHours(8); hours = 8;
            } else if ("DOCTOR".equals(role) && "DOCTOR_SHIFT".equals(type)) {
                start = java.time.LocalTime.of(9,0); end = start.plusHours(1); hours = 1;
            } else if ("NURSE".equals(role) && "MORNING_NURSE".equals(type)) {
                start = java.time.LocalTime.of(8,0); end = start.plusHours(8); hours = 8;
            } else if ("NURSE".equals(role) && "AFTERNOON_NURSE".equals(type)) {
                start = java.time.LocalTime.of(14,0); end = start.plusHours(8); hours = 8;
            } else {
                showAlert("Invalid", "Shift type not allowed for selected role");
                return;
            }
            
            java.time.DayOfWeek d = java.time.DayOfWeek.valueOf(day);
            if (!ShiftDAO.isCompliant(u.getUserId(), d, start, end)) {
                // Custom message based on role
                if ("DOCTOR".equals(role)) {
                    showAlert("Compliance Error", "Daily work hours exceeded (max 2 doctor rounds per day)");
                } else {
                    showAlert("Compliance Error", "Daily work hours exceeded (max 8 hours per day)");
                }
                return;
            }
            ShiftDAO.insertShift(u.getUserId(), role, d, type, start, end);
            dataManager.logAction(currentUser.getUserId(), "Assigned " + type + " to userId=" + u.getUserId() + " on " + d);
            // refresh simple table
            openShiftManagement();
            dialog.close();
        });
        controls.getChildren().addAll(new Label("Assign New Shift:"), staffBox, dayBox, typeBox, assignBtn);

        root.getChildren().addAll(header, rows, controls);
        dialog.getDialogPane().setContent(root);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);
        dialog.showAndWait();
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

    private void viewLogs() {
        TextArea logsArea = new TextArea();
        logsArea.setEditable(false);
        String logsText = String.join("\n", dataManager.getSystemLogs());
        logsArea.setText(logsText);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("System Logs");
        alert.getDialogPane().setContent(logsArea);
        alert.showAndWait();
    }

    private void logout() {
        new LoginScreen(stage).show();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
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