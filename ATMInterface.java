import java.util.*;  
import java.time.LocalDateTime;  
import java.time.format.DateTimeFormatter;  

public class ATMInterface {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);


        User sampleUser  = new User("12345", "6789", new BankAccount(2000));
        ATMOperations atmOperations = new ATMOperations(sampleUser );

        System.out.println("Welcome to the ATM!");
        System.out.print("Please enter your User ID: ");
        String userId = scanner.nextLine();
        System.out.print("Please enter your PIN: ");
        String pin = scanner.nextLine();

        
        if (sampleUser .validateCredentials(userId, pin)) {
            atmOperations.start();
        } else {
            System.out.println("Invalid User ID or PIN. Exiting the ATM. Please try again later.");
        }
    }
}


class User {
    private String userId;
    private String pin;
    private BankAccount account;

    public User(String userId, String pin, BankAccount account) {
        this.userId = userId;
        this.pin = pin;
        this.account = account;
    }

    public boolean validateCredentials(String id, String enteredPin) {
        return this.userId.equals(id) && this.pin.equals(enteredPin);
    }

    public BankAccount getAccount() {
        return account;
    }
}

class BankAccount {
    private double balance;

    public BankAccount(double initialBalance) {
        this.balance = initialBalance;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        balance += amount;
    }

    public boolean withdraw(double amount) {
        if (amount <= balance) {
            balance -= amount;
            return true;
        }
        return false;
    }

    public boolean transfer(BankAccount receiver, double amount) {
        if (amount <= balance) {
            balance -= amount;
            receiver.deposit(amount);
            return true;
        }
        return false;
    }
}


class Transaction {
    private String type;
    private double amount;
    private String timestamp;

    public Transaction(String type, double amount) {
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Override
    public String toString() {
        return timestamp + " | " + type + " | Amount: " + amount;
    }
}


class ATMOperations {
    private User user;
    private ArrayList<Transaction> transactionHistory;
    private Scanner scanner;

    public ATMOperations(User user) {
        this.user = user;
        this.transactionHistory = new ArrayList<>();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        while (true) {
            System.out.println("\n--- ATM Menu ---");
            System.out.println("1. View Transaction History");
            System.out.println("2. Withdraw Funds");
            System.out.println("3. Deposit Funds");
            System.out.println("4. Transfer Funds");
            System.out.println("5. Exit");
            System.out.print("Please choose an option: ");

            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    displayTransactionHistory();
                    break;
                case 2:
                    performWithdrawal();
                    break;
                case 3:
                    performDeposit();
                    break;
                case 4:
                    performTransfer();
                    break;
                case 5:
                    System.out.println("Thank you for using the ATM! Have a great day!");
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private void displayTransactionHistory() {
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions have been made yet.");
        } else {
            System.out.println("--- Transaction History ---");
            for (Transaction transaction : transactionHistory) {
                System.out.println(transaction);
            }
        }
    }

    private void performWithdrawal() {
        System.out.print("Enter the amount you wish to withdraw: ");
        double amount = scanner.nextDouble();
        if (user.getAccount().withdraw(amount)) {
            System.out.println("Withdrawal successful! Your remaining balance is: " + user.getAccount().getBalance());
            transactionHistory.add(new Transaction("Withdrawal", amount));
        } else {
            System.out.println("Insufficient balance! Please try a smaller amount.");
        }
    }

    private void performDeposit() {
        System.out.print("Enter the amount you wish to deposit: ");
        double amount = scanner.nextDouble();
        user.getAccount().deposit(amount);
        System.out.println("Deposit successful! Your new balance is: " + user.getAccount().getBalance());
        transactionHistory.add(new Transaction("Deposit", amount));
    }

    private void performTransfer() {
        System.out.print("Enter the initial balance of the receiver's account for this demo: ");
        double receiverBalance = scanner.nextDouble();
        BankAccount receiverAccount = new BankAccount(receiverBalance);

        System.out.print("Enter the amount you wish to transfer: ");
        double amount = scanner.nextDouble();

        if (user.getAccount().transfer(receiverAccount, amount)) {
            System.out.println("Transfer successful! Your remaining balance is: " + user.getAccount().getBalance());
            transactionHistory.add(new Transaction("Transfer", amount));
        } else {
            System.out.println("Insufficient balance! Please try a smaller amount.");
        }
    }
}
