
package banking;

import java.util.ArrayList;
import java.util.List;

public class Customer {

    private String firstname;
    private String surname;
    private String gender;
    private String username;
    private String password;

    private List<Account> accounts;

    public Customer(String firstname, String surname,
                    String gender, String username, String password) {

        this.firstname = firstname;
        this.surname = surname;
        this.gender = gender;
        this.username = username;
        this.password = password;
        this.accounts = new ArrayList<>();
    }

    public void register() {
        System.out.println("Customer registered successfully.");
    }

    public boolean login(String username, String password) {
        return this.username.equals(username)
                && this.password.equals(password);
    }

    public void updateDetails(String firstname, String surname,
                              String gender) {

        this.firstname = firstname;
        this.surname = surname;
        this.gender = gender;
    }

    public void addAccount(Account account) {

        if (account == null) {
            throw new IllegalArgumentException(
                "Account cannot be null."
            );
        }

        accounts.add(account);
    }

    public List<Account> viewAccounts() {
        return new ArrayList<>(accounts);
    }

    public String getFirstname() {
        return firstname;
    }

    public String getSurname() {
        return surname;
    }

    public String getGender() {
        return gender;
    }

    public String getUsername() {
        return username;
    }
}
