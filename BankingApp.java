import java.io.*;
import java.util.*;

/**
 * Console-Based Banking Application
 * Features:
 *  - Create account
 *  - Deposit, Withdraw, Check balance
 *  - List all accounts
 *  - File persistence (accounts.txt)
 *  - Input validation + custom exceptions
 */
public class BankingApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Bank bank = new Bank("accounts.txt");

        try {
            bank.loadAccountsFromFile();
            System.out.println("Loaded existing accounts from file.");
        } catch (IOException e) {
            System.out.println("No existing data found. Starting fresh.");
        }

        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Choose option: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        createAccountFlow(sc, bank);
                        break;
                    case "2":
                        depositFlow(sc, bank);
                        break;
                    case "3":
                        withdrawFlow(sc, bank);
                        break;
                    case "4":
                        balanceFlow(sc, bank);
                        break;
                    case "5":
                        listAccountsFlow(bank);
                        break;
                    case "0":
                        bank.saveAccountsToFile();
                        System.out.println("Data saved. Exiting...");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid option. Try again.");
                }
            } catch (InsufficientFundsException | InvalidAmountException | NoSuchAccountException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }

        sc.close();
    }

    private static void printMenu() {
        System.out.println("====================================");
        System.out.println("      Console Banking Application   ");
        System.out.println("====================================");
        System.out.println("1) Create Account");
        System.out.println("2) Deposit");
        System.out.println("3) Withdraw");
        System.out.println("4) Check Balance");
        System.out.println("5) List All Accounts");
        System.out.println("0) Save & Exit");
        System.out.println("====================================");
    }

    private static void createAccountFlow(Scanner sc, Bank bank) throws IOException {
        System.out.print("Enter Account Number: ");
        String accNum = sc.nextLine().trim();

        System.out.print("Enter Account Holder Name: ");
        String name = sc.nextLine().trim();

        double openingBalance = readDouble(sc, "Enter Opening Balance: ");

        try {
            Account acc = new Account(accNum, name, openingBalance);
            bank.createAccount(acc);
            System.out.println("Account created successfully.");
        } catch (InvalidAmountException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void depositFlow(Scanner sc, Bank bank)
            throws InvalidAmountException, NoSuchAccountException {
        System.out.print("Enter Account Number: ");
        String accNum = sc.nextLine().trim();
        double amount = readDouble(sc, "Enter amount to deposit: ");
        bank.deposit(accNum, amount);
        System.out.println("Deposit successful.");
    }

    private static void withdrawFlow(Scanner sc, Bank bank)
            throws InvalidAmountException, InsufficientFundsException, NoSuchAccountException {
        System.out.print("Enter Account Number: ");
        String accNum = sc.nextLine().trim();
        double amount = readDouble(sc, "Enter amount to withdraw: ");
        bank.withdraw(accNum, amount);
        System.out.println("Withdrawal successful.");
    }

    private static void balanceFlow(Scanner sc, Bank bank)
            throws NoSuchAccountException {
        System.out.print("Enter Account Number: ");
        String accNum = sc.nextLine().trim();
        Account acc = bank.findAccount(accNum);
        System.out.printf("Account: %s | Holder: %s | Balance: ₹%.2f%n",
                acc.getAccountNumber(), acc.getAccountHolderName(), acc.getBalance());
    }

    private static void listAccountsFlow(Bank bank) {
        List<Account> list = bank.getAccounts();
        if (list.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }
        System.out.println("All Accounts:");
        for (Account a : list) {
            System.out.printf("- %s | %s | ₹%.2f%n",
                    a.getAccountNumber(), a.getAccountHolderName(), a.getBalance());
        }
    }

    private static double readDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String in = sc.nextLine();
            try {
                return Double.parseDouble(in);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }
}

class Account {
    private String accountNumber;
    private String accountHolderName;
    private double balance;

    public Account(String accountNumber, String accountHolderName, double balance)
            throws InvalidAmountException {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        if (balance < 0) {
            throw new InvalidAmountException("Opening balance cannot be negative.");
        }
        this.balance = balance;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getAccountHolderName() { return accountHolderName; }
    public double getBalance() { return balance; }

    public void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0) throw new InvalidAmountException("Deposit must be positive.");
        balance += amount;
    }

    public void withdraw(double amount)
            throws InvalidAmountException, InsufficientFundsException {
        if (amount <= 0) throw new InvalidAmountException("Withdrawal must be positive.");
        if (amount > balance) throw new InsufficientFundsException("Insufficient balance.");
        balance -= amount;
    }

    public String toCsv() {
        String safeName = accountHolderName.replace(",", " ");
        return accountNumber + "," + safeName + "," + balance;
    }

    public static Account fromCsv(String line) throws InvalidAmountException {
        String[] parts = line.split(",", 3);
        if (parts.length < 3) throw new IllegalArgumentException("Bad account data.");
        String acc = parts[0].trim();
        String name = parts[1].trim();
        double bal = Double.parseDouble(parts[2].trim());
        return new Account(acc, name, bal);
    }
}

class Bank {
    private final List<Account> accounts = new ArrayList<>();
    private final String dataFile;

    public Bank(String dataFile) {
        this.dataFile = dataFile;
    }

    public List<Account> getAccounts() { return accounts; }

    public void createAccount(Account account) {
        for (Account a : accounts) {
            if (a.getAccountNumber().equals(account.getAccountNumber())) {
                throw new IllegalArgumentException("Account number already exists.");
            }
        }
        accounts.add(account);
    }

    public Account findAccount(String accNum) throws NoSuchAccountException {
        for (Account a : accounts) {
            if (a.getAccountNumber().equals(accNum)) return a;
        }
        throw new NoSuchAccountException("Account not found.");
    }

    public void deposit(String accNum, double amount)
            throws NoSuchAccountException, InvalidAmountException {
        findAccount(accNum).deposit(amount);
    }

    public void withdraw(String accNum, double amount)
            throws NoSuchAccountException, InvalidAmountException, InsufficientFundsException {
        findAccount(accNum).withdraw(amount);
    }

    public void saveAccountsToFile() throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(dataFile))) {
            for (Account a : accounts) {
                pw.println(a.toCsv());
            }
        }
    }

    public void loadAccountsFromFile() throws IOException {
        File f = new File(dataFile);
        if (!f.exists()) return;

        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                try {
                    accounts.add(Account.fromCsv(line));
                } catch (Exception ignored) {}
            }
        }
    }
}

class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String msg) { super(msg); }
}
class InvalidAmountException extends Exception {
    public InvalidAmountException(String msg) { super(msg); }
}
class NoSuchAccountException extends Exception {
    public NoSuchAccountException(String msg) { super(msg); }
}

