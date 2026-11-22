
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

public class AccountView {

    private AccountController controller;
    private Account account;

    private Label accountNumber;
    private Label accountType;
    private Label balanceLabel;
    private Label messageLabel;

    private ComboBox<Account> accountSelector;

    public AccountView(AccountController controller, Account account) {
        this.controller = controller;
        this.account = account;
    }

    public void displayAccounts(Stage stage) {

        Label heading = new Label("MY BANKING");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        heading.setTextFill(Color.WHITE);

        Label subtitle = new Label("Your finances, all in one place");
        subtitle.setTextFill(Color.web("#DCE6F1"));

        VBox header = new VBox(8, heading, subtitle);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(25));
        header.setStyle("-fx-background-color: #142D4E;");

        Label welcome = new Label("Account Dashboard");
        welcome.setFont(Font.font("Arial", FontWeight.BOLD, 21));
        welcome.setTextFill(Color.web("#142D4E"));

        Label selectorLabel = new Label("Choose your account");

        accountSelector = new ComboBox<>();
        accountSelector.setMaxWidth(Double.MAX_VALUE);
        accountSelector.setPrefHeight(40);

        accountSelector.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Account item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null :
                    item.getClass().getSimpleName() + " - "
                    + item.getAccountNumber());
            }
        });

        accountSelector.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Account item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Select account" :
                    item.getClass().getSimpleName() + " - "
                    + item.getAccountNumber());
            }
        });

        accountType = new Label();
        accountNumber = new Label();

        balanceLabel = new Label();
        balanceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        balanceLabel.setTextFill(Color.WHITE);

        Label balanceHeading = new Label("AVAILABLE BALANCE");
        balanceHeading.setTextFill(Color.web("#DCE6F1"));

        VBox balanceCard = new VBox(
            12, balanceHeading, balanceLabel, accountType, accountNumber
        );
        balanceCard.setPadding(new Insets(25));
        balanceCard.setStyle(
            "-fx-background-color: #142D4E;" +
            "-fx-background-radius: 12;"
        );

        Button openAccountButton = new Button("＋ Open New Account");
        Button depositButton = new Button("Deposit");
        Button withdrawButton = new Button("Withdraw");
        Button refreshButton = new Button("Refresh Balance");
        Button transactionsButton = new Button("Transaction History");
        Button logoutButton = new Button("Logout");

        stylePrimaryButton(openAccountButton);
        styleActionButton(depositButton);
        styleActionButton(withdrawButton);
        styleActionButton(refreshButton);
        styleActionButton(transactionsButton);
        styleLogoutButton(logoutButton);

        messageLabel = new Label();
        messageLabel.setWrapText(true);
        messageLabel.setTextFill(Color.web("#2563A6"));

        accountSelector.setOnAction(event -> {
            Account selected = accountSelector.getValue();

            if (selected != null) {
                account = selected;
                updateAccountDetails();
                messageLabel.setText("Account selected.");
            }
        });

        openAccountButton.setOnAction(event -> {
            OpenAccountView openAccountView =
                new OpenAccountView(controller, getCustomerId());
            openAccountView.display(stage);
        });

        depositButton.setOnAction(event -> {

            if (!checkSelectedAccount()) return;

            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Deposit");
            dialog.setHeaderText("Enter deposit amount (BWP)");
            dialog.setContentText("Amount:");

            dialog.showAndWait().ifPresent(value -> {
                try {
                    double amount = Double.parseDouble(value);
                    controller.deposit(account, amount);
                    updateAccountDetails();
                    messageLabel.setText("Deposit successful.");
                } catch (Exception e) {
                    messageLabel.setText(
                        "Deposit failed: " + e.getMessage()
                    );
                }
            });
        });

        withdrawButton.setOnAction(event -> {

            if (!checkSelectedAccount()) return;

            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Withdrawal");
            dialog.setHeaderText("Enter withdrawal amount (BWP)");
            dialog.setContentText("Amount:");

            dialog.showAndWait().ifPresent(value -> {
                try {
                    double amount = Double.parseDouble(value);
                    controller.withdraw(account, amount);
                    updateAccountDetails();
                    messageLabel.setText("Withdrawal successful.");
                } catch (Exception e) {
                    messageLabel.setText(
                        "Withdrawal failed: " + e.getMessage()
                    );
                }
            });
        });

        refreshButton.setOnAction(event -> {
            refreshAccounts();
            messageLabel.setText("Accounts refreshed.");
        });

        transactionsButton.setOnAction(event -> {

            if (!checkSelectedAccount()) return;

            try {
                StringBuilder history = new StringBuilder();

                for (Transaction transaction :
                        controller.viewTransactions(account)) {
                    history.append(
                        transaction.getTransactionDetails()
                    ).append("\n\n");
                }

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Transaction History");
                alert.setHeaderText(
                    "Transactions - " + account.getAccountNumber()
                );

                alert.setContentText(
                    history.length() == 0
                        ? "No transactions found."
                        : history.toString()
                );

                alert.getDialogPane().setPrefWidth(550);
                alert.showAndWait();

            } catch (Exception e) {
                messageLabel.setText(
                    "Could not load transaction history."
                );
            }
        });

        logoutButton.setOnAction(event -> {
            new LoginView().start(stage);
        });

        HBox transactionButtons = new HBox(
            10, depositButton, withdrawButton
        );
        transactionButtons.setAlignment(Pos.CENTER);
        depositButton.setMaxWidth(Double.MAX_VALUE);
        withdrawButton.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(depositButton, Priority.ALWAYS);
        HBox.setHgrow(withdrawButton, Priority.ALWAYS);

        VBox actions = new VBox(
            12,
            openAccountButton,
            transactionButtons,
            refreshButton,
            transactionsButton
        );

        actions.setAlignment(Pos.CENTER);
        openAccountButton.setMaxWidth(Double.MAX_VALUE);
        refreshButton.setMaxWidth(Double.MAX_VALUE);
        transactionsButton.setMaxWidth(Double.MAX_VALUE);

        VBox content = new VBox(
            18,
            welcome,
            selectorLabel,
            accountSelector,
            balanceCard,
            actions,
            messageLabel,
            logoutButton
        );

        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(25));
        content.setMaxWidth(520);

        VBox layout = new VBox(header, content);
        layout.setStyle("-fx-background-color: #F4F6F9;");

        Scene scene = new Scene(layout, 600, 750);

        stage.setScene(scene);
        stage.setTitle("Banking System | Dashboard");
        stage.setResizable(false);
        stage.show();

        refreshAccounts();
    }

    private void refreshAccounts() {

        List<Account> accounts = controller.loadCustomerAccounts();

        accountSelector.getItems().setAll(accounts);

        if (!accounts.isEmpty()) {
            accountSelector.getSelectionModel().selectFirst();
            account = accounts.get(0);
            updateAccountDetails();
        } else {
            account = null;
            accountSelector.setValue(null);
            accountType.setText("No accounts available.");
            accountNumber.setText("");
            balanceLabel.setText("BWP 0.00");
        }
    }

    private void updateAccountDetails() {

        if (account == null) return;

        accountType.setText(
            "Account Type: " + account.getClass().getSimpleName()
        );

        accountNumber.setText(
            "Account Number: " + account.getAccountNumber()
        );

        balanceLabel.setText(
            String.format("BWP %.2f", controller.viewBalance(account))
        );
    }

    private boolean checkSelectedAccount() {

        if (account == null) {
            messageLabel.setText("Please open or select an account first.");
            return false;
        }

        return true;
    }

    private int getCustomerId() {
        return controller.getCustomerId();
    }

    private void stylePrimaryButton(Button button) {
        button.setPrefHeight(45);
        button.setStyle(
            "-fx-background-color: #142D4E;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );
    }

    private void styleActionButton(Button button) {
        button.setPrefHeight(43);
        button.setStyle(
            "-fx-background-color: white;" +
            "-fx-text-fill: #142D4E;" +
            "-fx-font-weight: bold;" +
            "-fx-border-color: #D5DCE5;" +
            "-fx-border-radius: 7;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );
    }

    private void styleLogoutButton(Button button) {
        button.setPrefHeight(40);
        button.setStyle(
            "-fx-background-color: #FCE8E8;" +
            "-fx-text-fill: #B42318;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );
    }
}
