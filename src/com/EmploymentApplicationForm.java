package com;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

public class EmploymentApplicationForm extends Application {

    //database connection
    private static final String url = "jdbc:mysql://localhost:3306/finalexam";
    private static final String username = "root";
    private static final String password = "School2025";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Employment Application");

        //my logo
        Image logoImg = new Image("file:assets/MMlogo.png");
        ImageView logoView = new ImageView(logoImg);
        logoView.setFitWidth(100);
        logoView.setPreserveRatio(true);

        Label titleLabel = new Label("Employment Application");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        //top section (logo + title)
        HBox topBox = new HBox(10, logoView, titleLabel);
        topBox.setPadding(new Insets(10));
        topBox.setSpacing(20);

        //personal info Section
        Label personalInfoLabel = new Label("Personal Information");
        personalInfoLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField fullnameField = new TextField();
        TextField addressField = new TextField();
        TextField contactField = new TextField();
        TextField emailField = new TextField();

        ComboBox<String> educationBox = new ComboBox<>();
        educationBox.getItems().addAll("Masters", "Bachelors", "College Diploma");
        educationBox.setPromptText("Select Highest Education");

        CheckBox maleCheck = new CheckBox("Male");
        CheckBox femaleCheck = new CheckBox("Female");
        CheckBox otherCheck = new CheckBox("Other");
        HBox genderBox = new HBox(10, maleCheck, femaleCheck, otherCheck);

        GridPane personalGrid = new GridPane();
        personalGrid.setVgap(5);
        personalGrid.setHgap(10);
        personalGrid.add(new Label("Full Name:"), 0, 0);
        personalGrid.add(fullnameField, 1, 0);
        personalGrid.add(new Label("Current Address:"), 0, 1);
        personalGrid.add(addressField, 1, 1);
        personalGrid.add(new Label("Contact Number:"), 0, 2);
        personalGrid.add(contactField, 1, 2);
        personalGrid.add(new Label("Email Address:"), 0, 3);
        personalGrid.add(emailField, 1, 3);
        personalGrid.add(new Label("Highest Education:"), 0, 4);
        personalGrid.add(educationBox, 1, 4);
        personalGrid.add(new Label("Gender:"), 0, 5);
        personalGrid.add(genderBox, 1, 5);

        VBox personalSection = new VBox(10, personalInfoLabel, personalGrid);
        personalSection.setPadding(new Insets(10, 0, 10, 0));

        //employment eligibility section
        Label employmentInfoLabel = new Label("Employment Eligibility");
        employmentInfoLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        DatePicker dateAvailable = new DatePicker();

        TextField positionField = new TextField();
        TextField salaryField = new TextField();

        //work authorization
        CheckBox workYes = new CheckBox("Yes");
        CheckBox workNo = new CheckBox("No");
        HBox workAuthBox = new HBox(10, workYes, workNo);

        //relatives working
        CheckBox relativesYes = new CheckBox("Yes");
        CheckBox relativesNo = new CheckBox("No");
        HBox relativesBox = new HBox(10, relativesYes, relativesNo);

        TextArea relativesDetailsArea = new TextArea();
        relativesDetailsArea.setPromptText("Please explain further");
        relativesDetailsArea.setPrefRowCount(3);
        relativesDetailsArea.setDisable(true);

        //show or hide relativesDetailsArea when Yes/no checked
        relativesYes.setOnAction(e -> {
            if (relativesYes.isSelected()) {
                relativesDetailsArea.setDisable(false);
            }
        });
        relativesNo.setOnAction(e -> {
            if (relativesNo.isSelected()) {
                relativesDetailsArea.setDisable(true);
            }
        });

        //validation Labels
        Label validationLabel = new Label();
        validationLabel.setStyle("-fx-text-fill: red;");

        // submit button
        Button submitBtn = new Button("Submit Application");
        submitBtn.setOnAction(e -> {
            // Clear previous validation messages
            validationLabel.setText("");

            boolean isValid = true;
            StringBuilder errors = new StringBuilder();

            //validate fullName
            String fullName = fullnameField.getText().trim();
            if (fullName.isEmpty() || fullName.length() > 50 || !fullName.matches("[a-zA-Z ]+")) {
                isValid = false;
                errors.append("Invalid Full Name. Only characters, max 50.\n");
            }

            // validate Address
            String address = addressField.getText().trim();
            if (address.isEmpty()) {
                isValid = false;
                errors.append("Address cannot be empty.\n");
            }

            // validate contact number
            String contact = contactField.getText().trim();
            if (!contact.matches("\\d{10}")) {
                isValid = false;
                errors.append("Contact number must be exactly 10 digits.\n");
            }

            //validate Email
            String email = emailField.getText().trim();
            if (email.isEmpty() || !email.matches("^(.+)@(.+)$")) {
                isValid = false;
                errors.append("Invalid email format.\n");
            }

            // validate education
            String education = educationBox.getValue();
            if (education == null || education.isEmpty()) {
                isValid = false;
                errors.append("Please select your highest education.\n");
            }

            // validate Gender
            if (!maleCheck.isSelected() && !femaleCheck.isSelected() && !otherCheck.isSelected()) {
                isValid = false;
                errors.append("Please select your gender.\n");
            }

            //validate available date
            LocalDate dateSelected = dateAvailable.getValue();
            if (dateSelected == null || dateSelected.isBefore(LocalDate.now())) {
                isValid = false;
                errors.append("Please select a valid available date.\n");
            }

            //V Position
            String position = positionField.getText().trim();
            if (position.isEmpty()) {
                isValid = false;
                errors.append("Desired Position cannot be empty.\n");
            }

            // V salary
            String salaryText = salaryField.getText().trim();
            if (!salaryText.matches("\\d{1,8}(\\.\\d{1,2})?")) {
                isValid = false;
                errors.append("Salary should be a number with up to 8 digits and 2 decimals.\n");
            }

            // V Work Auth
            if (!workYes.isSelected() && !workNo.isSelected()) {
                isValid = false;
                errors.append("Please specify if legally authorized to work.\n");
            }

            // Va Relative details if Yes
            String relativesInfo = relativesDetailsArea.getText().trim();
            if (relativesYes.isSelected() && relativesInfo.isEmpty()) {
                isValid = false;
                errors.append("Please explain relatives working at the company.\n");
            }

            if (!isValid) {
                validationLabel.setText(errors.toString());
                return;
            }

            // proceed to insert data into database
            try (Connection conn = DriverManager.getConnection(url, username, password)) {
                //insert into ApplicantTable
                String insertApplicant = "INSERT INTO applicantTable (fullName, address, contactNumber, email, education, gender) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertApplicant, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, fullName);
                    ps.setString(2, address);
                    ps.setString(3, contact);
                    ps.setString(4, email);
                    ps.setString(5, education);
                    String gender = "";
                    if (maleCheck.isSelected()) gender += "Male ";
                    if (femaleCheck.isSelected()) gender += "Female ";
                    if (otherCheck.isSelected()) gender += "Other";
                    ps.setString(6, gender.trim());
                    ps.executeUpdate();
                    // Get generated applicant ID
                    ResultSet rs = ps.getGeneratedKeys();
                    int applicantId = 0;
                    if (rs.next()) {
                        applicantId = rs.getInt(1);
                    }

                    // insert into EmploymentTable
                    String insertEmployment = "INSERT INTO employmentTable (applicantId, availableDate, desiredPosition, desiredSalary, legallyAuthorized, relativesWorking, relativesDetails) VALUES (?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ps2 = conn.prepareStatement(insertEmployment)) {
                        ps2.setInt(1, applicantId);
                        ps2.setDate(2, Date.valueOf(dateSelected));
                        ps2.setString(3, position);
                        ps2.setString(4, salaryText);
                        ps2.setBoolean(5, workYes.isSelected());
                        ps2.setBoolean(6, relativesYes.isSelected());
                        ps2.setString(7, relativesInfo);
                        ps2.executeUpdate();
                    }

                }
                alertSuccess();
                clearForm(fullnameField, addressField, contactField, emailField, educationBox, maleCheck, femaleCheck, otherCheck, dateAvailable, positionField, salaryField, workYes, workNo, relativesYes, relativesNo, relativesDetailsArea);
            } catch (SQLException ex) {
                ex.printStackTrace();
                validationLabel.setText("Error saving data. Please check database connection.");
            }
        });

        VBox formBox = new VBox(10,
                topBox,
                personalSection,
                new Separator(),
                new Label("Employment Eligibility"),
                new VBox(10,
                        new Label("Date available:"), dateAvailable,
                        new Label("Desired Position:"), positionField,
                        new Label("Desired Salary ($):"), salaryField,
                        new Label("Are you legally authorized to work in Canada?"), workAuthBox,
                        new Label("Do you have relatives working for our company?"), relativesBox,
                        new Label("Please explain further:"), relativesDetailsArea,
                        validationLabel,
                        submitBtn
                )
        );
        formBox.setPadding(new Insets(10));

        Scene scene = new Scene(formBox, 800, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void alertSuccess() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText("Application submitted successfully!");
        alert.showAndWait();
    }

    private void clearForm(TextField fullnameField, TextField addressField, TextField contactField, TextField emailField,
                           ComboBox<String> educationBox, CheckBox maleCheck, CheckBox femaleCheck, CheckBox otherCheck,
                           DatePicker dateAvailable, TextField positionField, TextField salaryField,
                           CheckBox workYes, CheckBox workNo, CheckBox relativesYes, CheckBox relativesNo,
                           TextArea relativesDetailsArea) {
                                                        fullnameField.clear();
                                                        addressField.clear();
                                                        contactField.clear();
                                                        emailField.clear();
                                                        educationBox.setValue(null);
                                                        maleCheck.setSelected(false);
                                                        femaleCheck.setSelected(false);
                                                        otherCheck.setSelected(false);
                                                        dateAvailable.setValue(null);
                                                        positionField.clear();
                                                        salaryField.clear();
                                                        workYes.setSelected(false);
                                                        workNo.setSelected(false);
                                                        relativesYes.setSelected(false);
                                                        relativesNo.setSelected(false);
                                                        relativesDetailsArea.clear();
                                                        relativesDetailsArea.setDisable(true);
    }
}