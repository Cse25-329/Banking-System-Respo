
package banking.webapi;

import banking.Customer;
import banking.CustomerDAO;
import banking.Account;
import banking.AccountDAO;
import banking.SavingsAccount;
import banking.ChequeAccount;
import banking.InvestementAccount;
import banking.Transaction;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BankingWebController {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    @GetMapping("/status")
    public Map<String, String> getStatus() {
        return Map.of(
            "application", "Northstar Banking System",
            "status", "Backend is running"
        );
    }

    // Customer registration
    @PostMapping("/register")
    public Map<String, String> registerCustomer(
            @RequestBody Map<String, String> details) {

        Customer customer = new Customer(
            details.get("firstname"),
            details.get("surname"),
            details.get("gender"),
            details.get("username"),
            details.get("password")
        );

        boolean registered = customerDAO.registerCustomer(
            customer,
            details.get("password")
        );

        if (registered) {
            return Map.of("message", "Registration successful.");
        }

        return Map.of(
            "message",
            "Registration failed. Check the details or username."
        );
    }

    // Customer login
    @PostMapping("/login")
    public Map<String, String> loginCustomer(
            @RequestBody Map<String, String> details) {

        String username = details.get("username");
        String password = details.get("password");

        boolean loggedIn = customerDAO.loginCustomer(username, password);

        if (loggedIn) {
            int customerId = customerDAO.getCustomerId(username);

            return Map.of(
                "message", "Login successful.",
                "customerId", String.valueOf(customerId)
            );
        }

        return Map.of("message", "Invalid username or password.");
    }

    // Open a new account
    @PostMapping("/accounts")
    public Map<String, String> openAccount(
            @RequestBody Map<String, Object> details) {

        try {
            int customerId =
                Integer.parseInt(details.get("customerId").toString());

            String type = details.get("accountType").toString();
            String branch = details.get("branch").toString().trim();
            String accountNumber =
                details.get("accountNumber").toString().trim();

            double openingDeposit =
                Double.parseDouble(details.get("openingDeposit").toString());

            if (customerId <= 0 || branch.isEmpty()
                    || accountNumber.isEmpty()
                    || !Double.isFinite(openingDeposit)
                    || openingDeposit <= 0) {
                throw new IllegalArgumentException(
                    "Please provide valid account details."
                );
            }

            Account account;

            switch (type) {
                case "Savings Account":
                    account = new SavingsAccount(
                        branch, accountNumber, openingDeposit
                    );
                    break;

                case "Cheque Account":
                    boolean employed =
                        Boolean.parseBoolean(
                            String.valueOf(details.get("employed"))
                        );

                    String employerName =
                        String.valueOf(details.getOrDefault(
                            "employerName", ""
                        )).trim();

                    String employerAddress =
                        String.valueOf(details.getOrDefault(
                            "employerAddress", ""
                        )).trim();

                    account = new ChequeAccount(
                        branch,
                        accountNumber,
                        openingDeposit,
                        employed,
                        employerName,
                        employerAddress
                    );
                    break;

                case "Investment Account":
                    account = new InvestementAccount(
                        branch, accountNumber, openingDeposit
                    );
                    break;

                default:
                    throw new IllegalArgumentException(
                        "Please select a valid account type."
                    );
            }

            Transaction openingTransaction =
                new Transaction("OPENING_DEPOSIT", openingDeposit);

            boolean saved =
                accountDAO.saveAccountWithOpeningTransaction(
                    customerId,
                    account,
                    openingTransaction
                );

            if (!saved) {
                return Map.of(
                    "message",
                    "Account opening failed. Check the account number and try again."
                );
            }

            return Map.of("message", "Account opened successfully.");

        } catch (Exception e) {
            return Map.of(
                "message",
                e.getMessage() == null
                    ? "Account opening failed."
                    : e.getMessage()
            );
        }
    }

    // Retrieve customer accounts
    @GetMapping("/accounts/{customerId}")
    public List<Map<String, Object>> getCustomerAccounts(
            @PathVariable int customerId) {

        List<Account> accounts =
            accountDAO.loadCustomerAccounts(customerId);

        List<Map<String, Object>> result = new ArrayList<>();

        for (Account account : accounts) {
            Map<String, Object> details = new HashMap<>();

            details.put("accountNumber", account.getAccountNumber());
            details.put("accountType", account.getClass().getSimpleName());
            details.put("branch", account.getBranch());
            details.put("balance", account.getBalance());

            result.add(details);
        }

        return result;
    }

    // Deposit money
    @PostMapping("/deposit")
    public Map<String, String> deposit(
            @RequestBody Map<String, Object> details) {

        try {
            int customerId =
                Integer.parseInt(details.get("customerId").toString());

            String accountNumber =
                details.get("accountNumber").toString().trim();

            double amount =
                Double.parseDouble(details.get("amount").toString());

            validateTransaction(customerId, accountNumber, amount);

            Account account =
                accountDAO.loadAccount(customerId, accountNumber);

            if (account == null) {
                return Map.of("message", "Account not found.");
            }

            account.deposit(amount);

            Transaction transaction =
                new Transaction("DEPOSIT", amount);

            boolean saved =
                accountDAO.updateBalanceAndRecordTransaction(
                    customerId,
                    accountNumber,
                    account.getBalance(),
                    transaction
                );

            if (!saved) {
                return Map.of(
                    "message",
                    "Deposit could not be completed. Please try again."
                );
            }

            return Map.of("message", "Deposit successful.");

        } catch (Exception e) {
            return Map.of("message", safeMessage(e, "Deposit failed."));
        }
    }

    // Withdraw money
    @PostMapping("/withdraw")
    public Map<String, String> withdraw(
            @RequestBody Map<String, Object> details) {

        try {
            int customerId =
                Integer.parseInt(details.get("customerId").toString());

            String accountNumber =
                details.get("accountNumber").toString().trim();

            double amount =
                Double.parseDouble(details.get("amount").toString());

            validateTransaction(customerId, accountNumber, amount);

            Account account =
                accountDAO.loadAccount(customerId, accountNumber);

            if (account == null) {
                return Map.of("message", "Account not found.");
            }

            account.withdraw(amount);

            Transaction transaction =
                new Transaction("WITHDRAWAL", amount);

            boolean saved =
                accountDAO.updateBalanceAndRecordTransaction(
                    customerId,
                    accountNumber,
                    account.getBalance(),
                    transaction
                );

            if (!saved) {
                return Map.of(
                    "message",
                    "Withdrawal could not be completed. Please try again."
                );
            }

            return Map.of("message", "Withdrawal successful.");

        } catch (UnsupportedOperationException e) {
            return Map.of(
                "message",
                "Withdrawals are not permitted on savings accounts."
            );
        } catch (Exception e) {
            return Map.of("message", safeMessage(e, "Withdrawal failed."));
        }
    }

    // Retrieve transaction history
    @GetMapping("/transactions/{customerId}/{accountNumber}")
    public List<Map<String, Object>> getTransactionHistory(
            @PathVariable int customerId,
            @PathVariable String accountNumber) {

        List<Transaction> transactions =
            accountDAO.getTransactionHistory(customerId, accountNumber);

        List<Map<String, Object>> result = new ArrayList<>();

        for (Transaction transaction : transactions) {
            Map<String, Object> details = new HashMap<>();

            details.put("transactionId", transaction.getTransactionId());
            details.put("transactionType", transaction.getTransactionType());
            details.put("amount", transaction.getAmount());
            details.put("transactionDate", transaction.getTransactionDate());

            result.add(details);
        }

        return result;
    }

    // Validate deposit and withdrawal details
    private void validateTransaction(
            int customerId,
            String accountNumber,
            double amount) {

        if (customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer.");
        }

        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Select an account.");
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                "Enter an amount greater than zero."
            );
        }
    }

    private String safeMessage(Exception e, String fallback) {
        return e.getMessage() == null || e.getMessage().isBlank()
            ? fallback
            : e.getMessage();
    }
}
