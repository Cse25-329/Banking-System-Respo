
package banking;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.List;

public class LoginView extends Application {

    private CustomerDAO customerDAO;

    @Override
    public void start(Stage stage) {

        customerDAO = new CustomerDAO();

        Label heading = new Label("BANKING SYSTEM");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        heading.setTextFill(Color.WHITE);

        Label subtitle = new Label("SECURE CUSTOMER LOGIN");
        subtitle.setTextFill(Color.web("#DCE6F1"));

        VBox header = new VBox(8, heading, subtitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(45));
        header.setStyle("-fx-background-color: #142D4E;");

        Label welcome = new Label("Welcome Back");
        welcome.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        welcome.setTextFill(Color.web("#142D4E"));

        Label instruction = new Label(
            "Sign in to access your banking account."
        );
        instruction.setTextFill(Color.GRAY);

        Label usernameLabel = new Label("Username");
        usernameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setPrefHeight(48);

        Label passwordLabel = new Label("Password");
        passwordLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(48);

        for (TextField field :
                new TextField[]{usernameField, passwordField}) {
            field.setStyle(
                "-fx-background-radius: 6;" +
                "-fx-border-radius: 6;" +
                "-fx-border-color: #D5DCE5;"
            );
        }

        Button loginButton = new Button("SIGN IN");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(48);
        loginButton.setStyle(
            "-fx-background-color: #142D4E;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        );

        Label registerText = new Label("Don't have an account?");

        Button registerButton = new Button("Create New Account");
        registerButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #142D4E;" +
            "-fx-underline: true;" +
            "-fx-cursor: hand;"
        );

        Label messageLabel = new Label();
        messageLabel.setWrapText(true);

        loginButton.setOnAction(event -> {

            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setText(
                    "Please enter your username and password."
                );
                messageLabel.setTextFill(Color.RED);
                return;
            }

            try {

                boolean valid = customerDAO.loginCustomer(
                    username, password
                );

                if (!valid) {
                    messageLabel.setText(
                        "Invalid username or password."
                    );
                    messageLabel.setTextFill(Color.RED);
                    return;
                }

                Customer customer =
                    customerDAO.getCustomer(username);

                if (customer == null) {
                    messageLabel.setText(
                        "Could not retrieve customer details."
                    );
                    messageLabel.setTextFill(Color.RED);
                    return;
                }

                int customerId =
                    customerDAO.getCustomerId(username);

                if (customerId == -1) {
                    messageLabel.setText(
                        "Customer record could not be found."
                    );
                    messageLabel.setTextFill(Color.RED);
                    return;
                }

                AccountController controller =
                    new AccountController(customer, customerId);

                List<Account> accounts =
                    controller.loadCustomerAccounts();

                Account selectedAccount =
                    accounts.isEmpty() ? null : accounts.get(0);

                AccountView accountView =
                    new AccountView(controller, selectedAccount);

                accountView.displayAccounts(stage);

            } catch (Exception e) {

                messageLabel.setText(
                    "Unable to log in. Please try again."
                );
                messageLabel.setTextFill(Color.RED);
                e.printStackTrace();
            }
        });

        registerButton.setOnAction(event -> {
            new RegisterView().start(stage);
        });

        VBox form = new VBox(
            14,
            welcome,
            instruction,
            usernameLabel,
            usernameField,
            passwordLabel,
            passwordField,
            loginButton,
            registerText,
            registerButton,
            messageLabel
        );

        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(35));
        form.setMaxWidth(420);

        VBox layout = new VBox(header, form);
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setStyle("-fx-background-color: #F4F6F9;");

        Scene scene = new Scene(layout, 1000, 700);

        stage.setTitle("Banking System | Customer Login");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.setResizable(true);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
