
package banking;

import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class OpenAccountView {

    private final AccountController controller;

    public OpenAccountView(AccountController controller, int customerId) {
        this.controller = controller;
    }

    public void display(Stage stage) {

        Label heading = new Label("OPEN A NEW ACCOUNT");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        heading.setTextFill(Color.WHITE);

        Label subtitle = new Label("Choose the account that suits you");
        subtitle.setTextFill(Color.web("#DCE6F1"));

        VBox header = new VBox(8, heading, subtitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(35));
        header.setStyle("-fx-background-color: #142D4E;");

        Label instruction = new Label("Account details");
        instruction.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        instruction.setTextFill(Color.web("#142D4E"));

        ComboBox<String> accountType = new ComboBox<>();
        accountType.getItems().addAll(
            "Savings Account",
            "Cheque Account",
            "Investment Account"
        );
        accountType.setPromptText("Select account type");
        accountType.setMaxWidth(Double.MAX_VALUE);
        accountType.setPrefHeight(46);

        TextField branchField = new TextField();
        branchField.setPromptText("Branch");

        TextField accountNumberField = new TextField();
        accountNumberField.setPromptText("Account number");

        TextField depositField = new TextField();
        depositField.setPromptText("Opening deposit (BWP)");

        for (TextField field : new TextField[]{
                branchField, accountNumberField, depositField}) {
            field.setPrefHeight(46);
            field.setStyle(
                "-fx-background-radius: 6;" +
                "-fx-border-radius: 6;" +
                "-fx-border-color: #D5DCE5;"
            );
        }

        Label depositHint = new Label(
            "Investment accounts require a minimum opening deposit of BWP 500."
        );
        depositHint.setWrapText(true);
        depositHint.setTextFill(Color.GRAY);
        depositHint.setVisible(false);
        depositHint.setManaged(false);

        Label employerLabel = new Label("Employment details");
        employerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        CheckBox employedCheckBox =
            new CheckBox("I am currently employed");

        TextField employerNameField = new TextField();
        employerNameField.setPromptText("Employer name");
        employerNameField.setPrefHeight(46);

        TextField employerAddressField = new TextField();
        employerAddressField.setPromptText("Employer address");
        employerAddressField.setPrefHeight(46);

        VBox employmentFields = new VBox(
            12,
            employerLabel,
            employedCheckBox,
            employerNameField,
            employerAddressField
        );

        employmentFields.setVisible(false);
        employmentFields.setManaged(false);

        accountType.setOnAction(event -> {

            boolean isCheque =
                "Cheque Account".equals(accountType.getValue());

            boolean isInvestment =
                "Investment Account".equals(accountType.getValue());

            employmentFields.setVisible(isCheque);
            employmentFields.setManaged(isCheque);

            depositHint.setVisible(isInvestment);
            depositHint.setManaged(isInvestment);
        });

        Label messageLabel = new Label();
        messageLabel.setWrapText(true);

        Button openButton = new Button("OPEN ACCOUNT");
        openButton.setMaxWidth(Double.MAX_VALUE);
        openButton.setPrefHeight(48);
        openButton.setStyle(
            "-fx-background-color: #142D4E;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        );

        Button backButton = new Button("Back to Dashboard");
        backButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #142D4E;" +
            "-fx-underline: true;" +
            "-fx-cursor: hand;"
        );

        openButton.setOnAction(event -> {

            try {

                String type = accountType.getValue();
                String branch = branchField.getText().trim();
                String number = accountNumberField.getText().trim();
                String depositText = depositField.getText().trim();

                if (type == null || branch.isEmpty()
                        || number.isEmpty() || depositText.isEmpty()) {
                    throw new IllegalArgumentException(
                        "Please complete all required fields."
                    );
                }

                double deposit = Double.parseDouble(depositText);

                if (!Double.isFinite(deposit) || deposit <= 0) {
                    throw new IllegalArgumentException(
                        "Enter a valid opening deposit greater than zero."
                    );
                }

                Account account;

                switch (type) {

                    case "Savings Account":
                        account = new SavingsAccount(
                            branch, number, deposit
                        );
                        break;

                    case "Cheque Account":

                        if (!employedCheckBox.isSelected()) {
                            throw new IllegalArgumentException(
                                "You must be employed to open a cheque account."
                            );
                        }

                        account = new ChequeAccount(
                            branch,
                            number,
                            deposit,
                            true,
                            employerNameField.getText().trim(),
                            employerAddressField.getText().trim()
                        );
                        break;

                    case "Investment Account":
                        account = new InvestementAccount(
                            branch, number, deposit
                        );
                        break;

                    default:
                        throw new IllegalArgumentException(
                            "Please select a valid account type."
                        );
                }

                controller.openAccount(account);

                messageLabel.setText(
                    "Account opened successfully!"
                );
                messageLabel.setTextFill(Color.GREEN);

                accountType.setValue(null);
                branchField.clear();
                accountNumberField.clear();
                depositField.clear();
                employerNameField.clear();
                employerAddressField.clear();
                employedCheckBox.setSelected(false);

                employmentFields.setVisible(false);
                employmentFields.setManaged(false);

                depositHint.setVisible(false);
                depositHint.setManaged(false);

            } catch (NumberFormatException e) {

                messageLabel.setText(
                    "Please enter a valid opening deposit."
                );
                messageLabel.setTextFill(Color.RED);

            } catch (Exception e) {

                messageLabel.setText(
                    e.getMessage() == null
                        ? "Account opening failed."
                        : e.getMessage()
                );
                messageLabel.setTextFill(Color.RED);
            }
        });

        backButton.setOnAction(event -> {

            List<Account> accounts =
                controller.loadCustomerAccounts();

            Account selected =
                accounts.isEmpty() ? null : accounts.get(0);

            new AccountView(controller, selected)
                .displayAccounts(stage);
        });

        VBox form = new VBox(
            15,
            instruction,
            accountType,
            branchField,
            accountNumberField,
            depositField,
            depositHint,
            employmentFields,
            openButton,
            messageLabel,
            backButton
        );

        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(30));
        form.setMaxWidth(480);

        VBox formWrapper = new VBox(form);
        formWrapper.setAlignment(Pos.TOP_CENTER);

        VBox layout = new VBox(header, formWrapper);
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setStyle("-fx-background-color: #F4F6F9;");

        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
            "-fx-background: #F4F6F9;" +
            "-fx-background-color: #F4F6F9;"
        );

        Scene scene = new Scene(scrollPane, 1000, 700);

        stage.setScene(scene);
        stage.setTitle("Banking System | Open Account");
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.setResizable(true);
        stage.setMaximized(true);
        stage.show();
    }
}
