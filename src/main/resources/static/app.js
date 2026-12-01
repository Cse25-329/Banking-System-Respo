
// Switch between login and registration
function showForm(form) {
    const loginForm = document.getElementById("loginForm");
    const registerForm = document.getElementById("registerForm");

    document.getElementById("loginTab").classList.toggle("active", form !== "register");
    document.getElementById("registerTab").classList.toggle("active", form === "register");

    loginForm.classList.toggle("hidden", form === "register");
    registerForm.classList.toggle("hidden", form !== "register");
}

// Display a message
function showMessage(elementId, message, success = false) {
    const element = document.getElementById(elementId);
    if (!element) return;

    element.textContent = message;
    element.style.color = success ? "green" : "red";
}

// Send JSON requests to the backend
async function apiRequest(url, method = "GET", data = null) {
    const options = { method, headers: {} };

    if (data !== null) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(data);
    }

    const response = await fetch(url, options);
    const result = await response.json();

    if (!response.ok) {
        throw new Error(result.message || "Request failed.");
    }

    return result;
}

// Customer registration
document.getElementById("registerForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const customer = {
        firstname: document.getElementById("firstName").value.trim(),
        surname: document.getElementById("surname").value.trim(),
        gender: document.getElementById("gender").value,
        username: document.getElementById("registerUsername").value.trim(),
        password: document.getElementById("registerPassword").value
    };

    try {
        const result = await apiRequest("/api/register", "POST", customer);
        alert(result.message);

        if (result.message === "Registration successful.") {
            this.reset();
            showForm("login");
        }
    } catch (error) {
        alert(error.message || "Could not connect to the banking server.");
        console.error(error);
    }
});

// Customer login
document.getElementById("loginForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const credentials = {
        username: document.getElementById("loginUsername").value.trim(),
        password: document.getElementById("loginPassword").value
    };

    try {
        const result = await apiRequest("/api/login", "POST", credentials);

        if (result.message === "Login successful.") {
            document.getElementById("authPanel").classList.add("hidden");
            document.getElementById("dashboard").classList.remove("hidden");

            document.getElementById("welcomeName").textContent =
                credentials.username;

            localStorage.setItem("customerId", result.customerId);

            await loadAccounts();
        } else {
            alert(result.message || "Login failed.");
        }
    } catch (error) {
        alert(error.message || "Could not connect to the banking server.");
        console.error(error);
    }
});

// Display account-opening form
function showAccountForm() {
    const card = document.getElementById("openAccountCard");
    card.classList.remove("hidden");
    card.scrollIntoView({ behavior: "smooth", block: "start" });
}

// Hide account-opening form
function hideAccountForm() {
    document.getElementById("openAccountCard").classList.add("hidden");
    document.getElementById("openAccountForm").reset();
    document.getElementById("accountMessage").textContent = "";
    updateAccountFields();
}

// Show fields according to account type
function updateAccountFields() {
    const type = document.getElementById("accountType").value;

    const isCheque = type === "Cheque Account";
    const isInvestment = type === "Investment Account";

    document.getElementById("employmentFields").classList.toggle("hidden", !isCheque);
    document.getElementById("investmentHint").classList.toggle("hidden", !isInvestment);

    document.getElementById("employed").required = isCheque;
    document.getElementById("employerName").required = isCheque;
    document.getElementById("employerAddress").required = isCheque;
}

document.getElementById("accountType").addEventListener(
    "change",
    updateAccountFields
);

// Open a new account
document.getElementById("openAccountForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const customerId = localStorage.getItem("customerId");

    if (!customerId) {
        alert("Please log in again.");
        return;
    }

    const type = document.getElementById("accountType").value;
    const deposit = Number(document.getElementById("openingDeposit").value);
    const message = document.getElementById("accountMessage");

    if (!Number.isFinite(deposit) || deposit <= 0) {
        showMessage("accountMessage", "Enter a valid opening deposit.");
        return;
    }

    if (type === "Investment Account" && deposit < 500) {
        showMessage("accountMessage", "Investment accounts require at least BWP 500.");
        return;
    }

    if (type === "Cheque Account") {
        const employed = document.getElementById("employed").checked;
        const employerName = document.getElementById("employerName").value.trim();
        const employerAddress = document.getElementById("employerAddress").value.trim();

        if (!employed || !employerName || !employerAddress) {
            showMessage(
                "accountMessage",
                "Cheque accounts require employment and employer details."
            );
            return;
        }
    }

    const account = {
        customerId,
        accountType: type,
        branch: document.getElementById("branch").value.trim(),
        accountNumber: document.getElementById("accountNumber").value.trim(),
        openingDeposit: deposit,
        employed: document.getElementById("employed").checked,
        employerName: document.getElementById("employerName").value.trim(),
        employerAddress: document.getElementById("employerAddress").value.trim()
    };

    try {
        message.textContent = "Opening your account...";
        message.style.color = "#1d4ed8";

        const result = await apiRequest("/api/accounts", "POST", account);

        const success = result.message === "Account opened successfully.";
        showMessage("accountMessage", result.message, success);

        if (success) {
            this.reset();
            updateAccountFields();
            await loadAccounts();
        }
    } catch (error) {
        showMessage("accountMessage", error.message || "Account opening failed.");
        console.error(error);
    }
});

// Friendly account names
function friendlyAccountType(type) {
    const names = {
        SavingsAccount: "Savings Account",
        ChequeAccount: "Cheque Account",
        InvestementAccount: "Investment Account"
    };

    return names[type] || type;
}

// Populate account dropdowns
function populateAccountDropdowns(accounts) {
    const dropdownIds = [
        "depositAccount",
        "withdrawAccount",
        "transactionAccount"
    ];

    dropdownIds.forEach(id => {
        const select = document.getElementById(id);
        if (!select) return;

        const previousValue = select.value;
        select.innerHTML = "";

        const defaultOption = document.createElement("option");
        defaultOption.value = "";
        defaultOption.textContent = accounts.length
            ? "Select an account"
            : "No accounts available";

        select.appendChild(defaultOption);

        accounts.forEach(account => {
            const option = document.createElement("option");
            option.value = account.accountNumber;
            option.textContent =
                `${friendlyAccountType(account.accountType)} - ${account.accountNumber}`;

            select.appendChild(option);
        });

        if (accounts.some(account => account.accountNumber === previousValue)) {
            select.value = previousValue;
        }
    });
}

// Load customer accounts
async function loadAccounts() {
    const customerId = localStorage.getItem("customerId");
    const accountContainer = document.getElementById("accountsList");

    if (!customerId || !accountContainer) return;

    accountContainer.innerHTML = "<p>Loading accounts...</p>";

    try {
        const accounts = await apiRequest(`/api/accounts/${customerId}`);

        populateAccountDropdowns(accounts);

        if (accounts.length === 0) {
            accountContainer.innerHTML =
                "<p>You have no accounts yet. Open your first account below.</p>";

            document.getElementById("transactionsList").innerHTML =
                "<p>Open an account to view transactions.</p>";
            return;
        }

        accountContainer.innerHTML = "";

        accounts.forEach(account => {
            const card = document.createElement("div");
            card.className = "account-item";

            const heading = document.createElement("h4");
            heading.textContent = friendlyAccountType(account.accountType);

            const number = document.createElement("p");
            number.textContent = `Account Number: ${account.accountNumber}`;

            const branch = document.createElement("p");
            branch.textContent = `Branch: ${account.branch}`;

            const balance = document.createElement("p");
            balance.textContent =
                `Balance: BWP ${Number(account.balance).toFixed(2)}`;

            card.append(heading, number, branch, balance);
            accountContainer.appendChild(card);
        });

        // Load history for the currently selected account
        await loadTransactions();

    } catch (error) {
        accountContainer.innerHTML =
            "<p>Unable to load accounts. Please try again.</p>";
        console.error(error);
    }
}

// Deposit money
document.getElementById("depositForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const customerId = localStorage.getItem("customerId");
    const accountNumber = document.getElementById("depositAccount").value;
    const amount = Number(document.getElementById("depositAmount").value);

    if (!customerId) {
        showMessage("depositMessage", "Please log in again.");
        return;
    }

    if (!accountNumber) {
        showMessage("depositMessage", "Please select an account.");
        return;
    }

    if (!Number.isFinite(amount) || amount <= 0) {
        showMessage("depositMessage", "Enter a valid deposit amount.");
        return;
    }

    try {
        showMessage("depositMessage", "Processing deposit...", true);

        const result = await apiRequest("/api/deposit", "POST", {
            customerId,
            accountNumber,
            amount
        });

        const success = result.message === "Deposit successful.";
        showMessage("depositMessage", result.message, success);

        if (success) {
            this.reset();
            await loadAccounts();
            await loadTransactions();
        }
    } catch (error) {
        showMessage("depositMessage", error.message || "Deposit failed.");
    }
});

// Withdraw money
document.getElementById("withdrawForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const customerId = localStorage.getItem("customerId");
    const accountNumber = document.getElementById("withdrawAccount").value;
    const amount = Number(document.getElementById("withdrawAmount").value);

    if (!customerId) {
        showMessage("withdrawMessage", "Please log in again.");
        return;
    }

    if (!accountNumber) {
        showMessage("withdrawMessage", "Please select an account.");
        return;
    }

    if (!Number.isFinite(amount) || amount <= 0) {
        showMessage("withdrawMessage", "Enter a valid withdrawal amount.");
        return;
    }

    try {
        showMessage("withdrawMessage", "Processing withdrawal...", true);

        const result = await apiRequest("/api/withdraw", "POST", {
            customerId,
            accountNumber,
            amount
        });

        const success = result.message === "Withdrawal successful.";
        showMessage("withdrawMessage", result.message, success);

        if (success) {
            this.reset();
            await loadAccounts();
            await loadTransactions();
        }
    } catch (error) {
        showMessage("withdrawMessage", error.message || "Withdrawal failed.");
    }
});

// Automatically load transaction history when an account is selected
document.getElementById("transactionAccount").addEventListener(
    "change",
    loadTransactions
);

// Load transaction history
async function loadTransactions() {
    const customerId = localStorage.getItem("customerId");
    const accountSelect = document.getElementById("transactionAccount");
    const container = document.getElementById("transactionsList");

    if (!customerId) {
        container.textContent = "Please log in again.";
        return;
    }

    if (!accountSelect || !container) return;

    const accountNumber = accountSelect.value;

    if (!accountNumber) {
        container.textContent = "Please select an account.";
        return;
    }

    container.innerHTML = "<p>Loading transactions...</p>";

    try {
        const transactions = await apiRequest(
            `/api/transactions/${customerId}/${encodeURIComponent(accountNumber)}`
        );

        if (!Array.isArray(transactions) || transactions.length === 0) {
            container.innerHTML = "<p>No transactions found for this account.</p>";
            return;
        }

        container.innerHTML = "";

        transactions.forEach(transaction => {
            const card = document.createElement("div");
            card.className = "account-item";

            const heading = document.createElement("h4");
            heading.textContent = transaction.transactionType || "Transaction";

            const amount = document.createElement("p");
            amount.textContent =
                `Amount: BWP ${Number(transaction.amount).toFixed(2)}`;

            const date = document.createElement("p");
            const parsedDate = new Date(transaction.transactionDate);

            date.textContent = "Date: " +
                (Number.isNaN(parsedDate.getTime())
                    ? transaction.transactionDate
                    : parsedDate.toLocaleString());

            card.append(heading, amount, date);
            container.appendChild(card);
        });

    } catch (error) {
        container.innerHTML = "<p>Unable to load transaction history.</p>";
        console.error("Transaction history error:", error);
    }
}

// Logout
function logout() {
    localStorage.removeItem("customerId");

    document.getElementById("dashboard").classList.add("hidden");
    document.getElementById("authPanel").classList.remove("hidden");

    document.getElementById("loginForm").reset();
    document.getElementById("registerForm").reset();
    document.getElementById("accountsList").innerHTML = "";

    document.getElementById("openAccountForm").reset();
    document.getElementById("depositForm").reset();
    document.getElementById("withdrawForm").reset();

    document.getElementById("transactionsList").innerHTML = "";

    populateAccountDropdowns([]);
    hideAccountForm();
    showForm("login");
}
