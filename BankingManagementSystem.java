package JAVAASSIGN;

import java.util.*;
import java.text.SimpleDateFormat;

public class BankingManagementSystem {
    private static Scanner sc = new Scanner(System.in);
    private static Map<String, Customer> customers = new HashMap<>();
    private static Map<String, BankAccount> accounts = new HashMap<>();
    private static Map<String, Loan> loans = new HashMap<>();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": addCustomer(); break;
                case "2": openAccount(); break;
                case "3": depositMoney(); break;
                case "4": withdrawMoney(); break;
                case "5": applyLoan(); break;
                case "6": displayAccountDetails(); break;
                case "7": checkBalance(); break;
                case "8": System.out.println("Exiting..."); running = false; break;
                default: System.out.println("Invalid choice. Try again.");
            }
            System.out.println();
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("=== Banking Management System ===");
        System.out.println("1. Add Customer");
        System.out.println("2. Open Account");
        System.out.println("3. Deposit Money");
        System.out.println("4. Withdraw Money");
        System.out.println("5. Apply Loan");
        System.out.println("6. Display Account Details");
        System.out.println("7. Check Balance");
        System.out.println("8. Exit");
        System.out.print("Choose an option: ");
    }

    private static void addCustomer() {
        System.out.print("Enter customer name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter address: ");
        String address = sc.nextLine().trim();
        String id = IdUtils.nextId("C");
        Customer c = new Customer(id, name, address);
        customers.put(id, c);
        System.out.println("Customer added. ID: " + id);
    }

    private static void openAccount() {
        System.out.print("Enter customer ID: ");
        String cid = sc.nextLine().trim();
        Customer c = customers.get(cid);
        if (c == null) { System.out.println("Customer not found."); return; }
        System.out.print("Enter account type (SAVINGS/CURRENT): ");
        String type = sc.nextLine().trim().toUpperCase();
        System.out.print("Initial deposit amount: ");
        double amt = Double.parseDouble(sc.nextLine().trim());
        BankAccount acc = null;
        if ("SAVINGS".equals(type)) {
            acc = new SavingsAccount(IdUtils.nextId("A"), c, amt, 0.04);
        } else if ("CURRENT".equals(type)) {
            acc = new CurrentAccount(IdUtils.nextId("A"), c, amt, 1000.0);
        } else {
            System.out.println("Unknown account type."); return;
        }
        accounts.put(acc.getAccountNumber(), acc);
        c.addAccount(acc);
        System.out.println(type + " account opened successfully.");
        System.out.println("Account No: " + acc.getAccountNumber());
    }

    private static void depositMoney() {
        System.out.print("Enter account number: ");
        String accNo = sc.nextLine().trim();
        BankAccount acc = accounts.get(accNo);
        if (acc == null) { System.out.println("Account not found."); return; }
        System.out.print("Amount to deposit: ");
        double amt = Double.parseDouble(sc.nextLine().trim());
        Transaction t = new DepositTransaction(acc, amt, "Cash deposit");
        if (t.execute()) {
            System.out.println(t.printReceipt());
        } else {
            System.out.println("Deposit failed.");
        }
    }

    private static void withdrawMoney() {
        System.out.print("Enter account number: ");
        String accNo = sc.nextLine().trim();
        BankAccount acc = accounts.get(accNo);
        if (acc == null) { System.out.println("Account not found."); return; }
        System.out.print("Amount to withdraw: ");
        double amt = Double.parseDouble(sc.nextLine().trim());
        Transaction t = new WithdrawalTransaction(acc, amt, "Cash withdrawal");
        if (t.execute()) {
            System.out.println(t.printReceipt());
        } else {
            System.out.println("Withdrawal failed: insufficient funds or overdraft limit exceeded.");
        }
    }

    private static void applyLoan() {
        System.out.print("Enter customer ID: ");
        String cid = sc.nextLine().trim();
        Customer c = customers.get(cid);
        if (c == null) { System.out.println("Customer not found."); return; }
        System.out.print("Loan amount: ");
        double amt = Double.parseDouble(sc.nextLine().trim());
        System.out.print("Term (months): ");
        int term = Integer.parseInt(sc.nextLine().trim());
        Loan loan = new Loan(IdUtils.nextId("L"), c, amt, term);

        // Loan approval based strictly on eligibility criteria
        boolean approved = loan.evaluateEligibility();
        loans.put(loan.getLoanId(), loan);

        if (approved) {
            System.out.println(" Loan Approved! Loan ID: " + loan.getLoanId());
        } else {
            System.out.println(" Loan Rejected! Eligibility criteria not met.");
            System.out.println("  - Minimum total balance required: ₹5000");
            System.out.println("  - Loan amount ≤ 5 × Total balance");
        }
        System.out.println("Customer total balance: ₹" + String.format("%.2f", c.getTotalBalance()));
    }

    private static void displayAccountDetails() {
        System.out.print("Enter account number: ");
        String accNo = sc.nextLine().trim();
        BankAccount acc = accounts.get(accNo);
        if (acc == null) { System.out.println("Account not found."); return; }
        System.out.println(acc.getAccountDetails());
    }

    private static void checkBalance() {
        System.out.print("Enter account number: ");
        String accNo = sc.nextLine().trim();
        BankAccount acc = accounts.get(accNo);
        if (acc == null) { System.out.println("Account not found."); return; }
        System.out.println("Current Balance: ₹" + String.format("%.2f", acc.getBalance()));
    }
}

// Utility for generating IDs
class IdUtils {
    private static long counter = 1000;
    public static synchronized String nextId(String prefix) {
        counter++;
        return prefix + counter;
    }
}

// Customer class
class Customer {
    private String customerId;
    private String name;
    private String address;
    private List<BankAccount> accounts = new ArrayList<>();

    public Customer(String customerId, String name, String address) {
        this.customerId = customerId;
        this.name = name;
        this.address = address;
    }
    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public void addAccount(BankAccount a) { accounts.add(a); }
    public List<BankAccount> getAccounts() { return accounts; }
    public double getTotalBalance() {
        double total = 0.0;
        for (BankAccount a : accounts) total += a.getBalance();
        return total;
    }
    public String toString() {
        return String.format("Customer[%s] %s, %s", customerId, name, address);
    }
}

// Abstract BankAccount
abstract class BankAccount {
    private String accountNumber;
    private double balance;
    private Customer owner;

    public BankAccount(String accountNumber, Customer owner, double initialBalance) {
        this.accountNumber = accountNumber;
        this.owner = owner;
        this.balance = initialBalance;
    }
    public String getAccountNumber() { return accountNumber; }
    public Customer getOwner() { return owner; }
    public double getBalance() { return balance; }
    protected void setBalance(double b) { this.balance = b; }

    public String getAccountDetails() {
        return "Account No: " + accountNumber + "\nOwner: " + owner.getName() +
                " (ID: " + owner.getCustomerId() + ")\nBalance: ₹" + String.format("%.2f", balance);
    }
}

// SavingsAccount
class SavingsAccount extends BankAccount {
    private double interestRate;
    public SavingsAccount(String accountNumber, Customer owner, double initialBalance, double interestRate) {
        super(accountNumber, owner, initialBalance);
        this.interestRate = interestRate;
    }
}

// CurrentAccount
class CurrentAccount extends BankAccount {
    private double overdraftLimit;
    public CurrentAccount(String accountNumber, Customer owner, double initialBalance, double overdraftLimit) {
        super(accountNumber, owner, initialBalance);
        this.overdraftLimit = overdraftLimit;
    }
    public double getOverdraftLimit() { return overdraftLimit; }
}

// Abstract Transaction
abstract class Transaction {
    protected String transactionId;
    protected Date date;
    protected double amount;
    protected BankAccount account;
    protected String note;

    public Transaction(BankAccount account, double amount, String note) {
        this.transactionId = IdUtils.nextId("T");
        this.date = new Date();
        this.account = account;
        this.amount = amount;
        this.note = note;
    }
    public abstract boolean execute();

    public String printReceipt() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return "--- Transaction Receipt ---\n" +
                "Transaction ID: " + transactionId + "\n" +
                "Date: " + sdf.format(date) + "\n" +
                "Account: " + account.getAccountNumber() + "\n" +
                "Type: " + this.getClass().getSimpleName() + "\n" +
                "Amount: ₹" + String.format("%.2f", amount) + "\n" +
                "Note: " + note + "\n" +
                "Balance after: ₹" + String.format("%.2f", account.getBalance()) + "\n" +
                "---------------------------";
    }
}

// DepositTransaction
class DepositTransaction extends Transaction {
    public DepositTransaction(BankAccount account, double amount, String note) {
        super(account, amount, note);
    }
    @Override
    public boolean execute() {
        if (amount <= 0) return false;
        account.setBalance(account.getBalance() + amount);
        return true;
    }
}

// WithdrawalTransaction
class WithdrawalTransaction extends Transaction {
    public WithdrawalTransaction(BankAccount account, double amount, String note) {
        super(account, amount, note);
    }
    @Override
    public boolean execute() {
        double current = account.getBalance();
        double allowed = current;
        if (account instanceof CurrentAccount)
            allowed = current + ((CurrentAccount) account).getOverdraftLimit();
        if (amount > allowed) return false;
        account.setBalance(current - amount);
        return true;
    }
}

// Loan class
class Loan {
    private String loanId;
    private Customer customer;
    private double amount;
    private int termMonths;
    private boolean approved;

    public Loan(String loanId, Customer customer, double amount, int termMonths) {
        this.loanId = loanId;
        this.customer = customer;
        this.amount = amount;
        this.termMonths = termMonths;
    }

    // Loan eligibility criteria
    // - Customer must have total balance >= 5000
    // - Loan amount <= 5x total balance
    public boolean evaluateEligibility() {
        double total = customer.getTotalBalance();
        if (total < 5000) {
            approved = false;
        } else if (amount > total * 5) {
            approved = false;
        } else {
            approved = true;
        }
        return approved;
    }

    public String getLoanId() { return loanId; }
    public boolean isApproved() { return approved; }
}


