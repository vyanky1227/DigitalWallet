package com.wallet;

import com.wallet.exceptions.*;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Main application class handling the console-driven REPL.
 */
public class Main {
    private static User loggedInUser = null;
    private static Account loggedInAccount = null;
    private static final WalletService walletService = new WalletService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("       Welcome to Digital Wallet System");
        System.out.println("=================================================");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        handleRegister();
                        break;
                    case "2":
                        handleLogin();
                        break;
                    case "3":
                        requireLogin();
                        handleBalance();
                        break;
                    case "4":
                        requireLogin();
                        handleDeposit();
                        break;
                    case "5":
                        requireLogin();
                        handleWithdraw();
                        break;
                    case "6":
                        requireLogin();
                        handleTransfer();
                        break;
                    case "7":
                        requireLogin();
                        handleHistory();
                        break;
                    case "0":
                        running = false;
                        System.out.println("Data flushed to files successfully. Terminating...");
                        break;
                    default:
                        System.out.println("Invalid option. Please choose a number between 0 and 7.");
                }
            } catch (AuthenticationException | DuplicateUserException | AccountNotFoundException 
                     | InvalidAmountException | InsufficientFundsException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalStateException e) {
                System.out.println(e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
        
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n--- MENU ---");
        if (loggedInUser == null) {
            System.out.println("[1] Register");
            System.out.println("[2] Login");
        } else {
            System.out.println("Logged in as: " + loggedInUser.getName() + " (" + loggedInUser.getEmail() + ")");
        }
        System.out.println("[3] Balance");
        System.out.println("[4] Deposit");
        System.out.println("[5] Withdraw");
        System.out.println("[6] Transfer");
        System.out.println("[7] History");
        System.out.println("[0] Exit");
    }

    private static void requireLogin() {
        if (loggedInUser == null || loggedInAccount == null) {
            throw new IllegalStateException("Please login first.");
        }
    }

    private static void handleRegister() throws DuplicateUserException {
        System.out.print("Enter full name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter email address: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            System.out.println("Error: All fields are required.");
            return;
        }

        walletService.register(name, email, password);
        System.out.println("Registration successful. Please login.");
    }

    private static void handleLogin() throws AuthenticationException, AccountNotFoundException {
        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        User user = walletService.login(email, password);
        Account account = walletService.getAccountByUserId(user.getUserId());
        
        loggedInUser = user;
        loggedInAccount = account;
        System.out.println("Login successful! Welcome, " + user.getName());
    }

    private static void handleBalance() throws AccountNotFoundException {
        // Refresh account object to get latest balance
        loggedInAccount = walletService.getAccountByUserId(loggedInUser.getUserId());
        System.out.println("Current Balance: $" + loggedInAccount.getBalance().toPlainString());
    }

    private static void handleDeposit() throws InvalidAmountException, AccountNotFoundException {
        System.out.print("Enter deposit amount: ");
        BigDecimal amount = readAmount();
        
        walletService.deposit(loggedInAccount.getAccountId(), amount);
        System.out.println("Deposit of $" + amount.toPlainString() + " successful.");
        handleBalance(); // Show updated balance
    }

    private static void handleWithdraw() throws InvalidAmountException, InsufficientFundsException, AccountNotFoundException {
        System.out.print("Enter withdrawal amount: ");
        BigDecimal amount = readAmount();
        
        walletService.withdraw(loggedInAccount.getAccountId(), amount);
        System.out.println("Withdrawal of $" + amount.toPlainString() + " successful.");
        handleBalance(); // Show updated balance
    }

    private static void handleTransfer() throws InvalidAmountException, InsufficientFundsException, AccountNotFoundException {
        System.out.println("Your User ID is: " + loggedInUser.getUserId());
        System.out.print("Enter recipient's User ID: ");
        String toUserId = scanner.nextLine().trim();
        System.out.print("Enter transfer amount: ");
        BigDecimal amount = readAmount();

        walletService.transfer(loggedInAccount.getAccountId(), toUserId, amount);
        System.out.println("Transfer of $" + amount.toPlainString() + " successful.");
        handleBalance(); // Show updated balance
    }

    private static void handleHistory() {
        List<Transaction> history = walletService.getHistory(loggedInAccount.getAccountId());
        System.out.println("\n--- TRANSACTION HISTORY ---");
        System.out.printf("%-40s | %-12s | %-12s | %-10s | %-25s%n", "Txn ID", "Type", "Amount", "Status", "Timestamp");
        System.out.println("----------------------------------------------------------------------------------------------------------------");
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (Transaction tx : history) {
            String displayAmount = (tx.getType() == TransactionType.WITHDRAWAL ||
                                    (tx.getType() == TransactionType.TRANSFER && tx.getFromAccountId().equals(loggedInAccount.getAccountId())))
                                    ? "-" + tx.getAmount().toPlainString()
                                    : "+" + tx.getAmount().toPlainString();
                                    
            System.out.printf("%-40s | %-12s | %-12s | %-10s | %-25s%n",
                    tx.getTxnId(),
                    tx.getType(),
                    displayAmount,
                    tx.getStatus(),
                    tx.getTimestamp().format(formatter)
            );
        }
        System.out.println("----------------------------------------------------------------------------------------------------------------");
    }

    private static BigDecimal readAmount() throws InvalidAmountException {
        try {
            String input = scanner.nextLine().trim();
            return new BigDecimal(input);
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Non-numeric or invalid amount entered.");
        }
    }
}
