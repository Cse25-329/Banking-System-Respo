
package banking;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class RegisterView {

    private final CustomerDAO customerDAO = new CustomerDAO();

    public void start(Stage stage) {

        Label brand = new Label("BANKING SYSTEM");
        brand.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        brand.setTextFill(Color.WHITE);

        Label subtitle = new Label("CUSTOMER REGISTRATION");
        subtitle.setTextFill(Color.web("#DCE6F1"));

        VBox header = new VBox(8, brand, subtitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(28));
        header.setStyle("-fx-background-color: #142D4E;");

        Label heading = new Label("Create your account");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 21));
        heading.setTextFill(Color.web("#142D4E"));

        Label instruction = new Label(
            "Please enter your details below."
        );
        instruction.setTextFill(Color.GRAY);

        TextField firstnameField = new TextField();
        firstnameField.setPromptText("First name");

        TextField surnameField = new TextField();
        surnameField.setPromptText("Surname");

        ComboBox<String> genderField = new ComboBox<>();
        genderField.getItems().addAll("Male", "Female", "Other");
        genderField.setPromptText("Select gender");
        genderField.setMaxWidth(Double.MAX_VALUE);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Choose username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Create password");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm password");

        for (TextField field : new TextField[]{
                firstnameField, surnameField, usernameField,
                passwordField, confirmPasswordField}) {
            field.setPrefHeight(42);
            field.setStyle(
                "-fx-background-radius: 6;" +
                "-fx-border-radius: 6;" +
                "-fx-border-color: #D5DCE5;"
            );
        }

        genderField.setPrefHeight(42);

        Button registerButton = new Button("CREATE ACCOUNT");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setPrefHeight(45);
        registerButton.setStyle(
            "-fx-background-color: #142D4E;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        );

        Button backButton = new Button("Back to Login");
        backButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #142D4E;" +
            "-fx-underline: true;"
        );

        Label messageLabel = new Label();
        messageLabel.setWrapText(true);

        registerButton.setOnAction(event -> {

            String firstname = firstnameField.getText().trim();
            String surname = surnameField.getText().trim();
            String gender = genderField.getValue();
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (firstname.isEmpty() || surname.isEmpty()
                    || gender == null || username.isEmpty()
                    || password.isEmpty() || confirmPassword.isEmpty()) {
                messageLabel.setText("Please complete all fields.");
                messageLabel.setTextFill(Color.RED);
                return;
            }

            if (!password.equals(confirmPassword)) {
                messageLabel.setText("Passwords do not match.");
                messageLabel.setTextFill(Color.RED);
                return;
            }

            if (password.length() < 6) {
                messageLabel.setText(
                    "Password must contain at least 6 characters."
                );
                messageLabel.setTextFill(Color.RED);
                return;
            }

            try {
                Customer customer = new Customer(
                    firstname, surname, gender, username, password
                );

                boolean registered =
                    customerDAO.registerCustomer(customer, password);

                if (registered) {
                    messageLabel.setText(
                        "Registration successful! You can now log in."
                    );
                    messageLabel.setTextFill(Color.GREEN);

                    firstnameField.clear();
                    surnameField.clear();
                    genderField.setValue(null);
                    usernameField.clear();
                    passwordField.clear();
                    confirmPasswordField.clear();

                } else {
                    messageLabel.setText(
                        "Registration failed. Username may already exist."
                    );
                    messageLabel.setTextFill(Color.RED);
                }

            } catch (Exception e) {
                messageLabel.setText(
                    "Registration could not be completed. Please try again."
                );
                messageLabel.setTextFill(Color.RED);
            }
        });

        backButton.setOnAction(event -> {
            new LoginView().start(stage);
        });

        VBox form = new VBox(
            12,
            heading,
            instruction,
            firstnameField,
            surnameField,
            genderField,
            usernameField,
            passwordField,
            confirmPasswordField,
            registerButton,
            messageLabel,
            backButton
        );

        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(30));
        form.setMaxWidth(390);

        VBox mainLayout = new VBox(header, form);
        mainLayout.setAlignment(Pos.TOP_CENTER);
        mainLayout.setStyle("-fx-background-color: #F4F6F9;");

        Scene scene = new Scene(mainLayout, 500, 680);

        stage.setTitle("Banking System | Registration");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}
