package com.wallet;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class to manage Java File I/O for storing and retrieving records.
 */
public class FileManager {
    private static final String USERS_FILE = "data/users.txt";
    private static final String ACCOUNTS_FILE = "data/accounts.txt";
    private static final String TXN_FILE = "data/transactions.txt";

    /**
     * Loads all users from the data file.
     *
     * @return a list of users
     */
    public static List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 4) {
                    users.add(new User(parts[0], parts[1], parts[2], parts[3]));
                }
            }
        } catch (IOException e) {
            // File might not exist yet, ignore
        }
        return users;
    }

    /**
     * Appends a newly registered user to the file.
     *
     * @param user the user to save
     */
    public static void saveUser(User user) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
            bw.write(String.join(",", user.getUserId(), user.getName(), user.getEmail(), user.getPasswordHash()));
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error saving user: " + e.getMessage());
        }
    }

    /**
     * Loads all accounts from the data file.
     *
     * @return a list of accounts
     */
    public static List<Account> loadAccounts() {
        List<Account> accounts = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(ACCOUNTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 4) {
                    accounts.add(new Account(
                            parts[0],
                            parts[1],
                            new BigDecimal(parts[2]),
                            LocalDateTime.parse(parts[3], DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    ));
                }
            }
        } catch (IOException e) {
            // File might not exist yet, ignore
        }
        return accounts;
    }

    /**
     * Rewrites the entire accounts file to ensure updated balances are persisted.
     * This is an intentional full overwrite.
     *
     * @param accounts the list of all accounts to persist
     */
    public static void saveAccounts(List<Account> accounts) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ACCOUNTS_FILE, false))) {
            for (Account acc : accounts) {
                bw.write(String.join(",",
                        acc.getAccountId(),
                        acc.getUserId(),
                        acc.getBalance().toString(),
                        acc.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                ));
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving accounts: " + e.getMessage());
        }
    }

    /**
     * Loads all transactions from the text file.
     *
     * @return list of transactions
     */
    public static List<Transaction> loadTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(TXN_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 7) {
                    transactions.add(Transaction.create(
                            parts[0],
                            parts[1],
                            parts[2],
                            new BigDecimal(parts[3]),
                            TransactionType.valueOf(parts[4]),
                            TransactionStatus.valueOf(parts[5]),
                            LocalDateTime.parse(parts[6], DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    ));
                }
            }
        } catch (IOException e) {
            // File might not exist yet, ignore
        }
        return transactions;
    }

    /**
     * Appends a transaction to the end of the transaction file.
     *
     * @param tx the transaction to append
     */
    public static void appendTransaction(Transaction tx) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(TXN_FILE, true))) {
            bw.write(String.join(",",
                    tx.getTxnId(),
                    tx.getFromAccountId(),
                    tx.getToAccountId(),
                    tx.getAmount().toString(),
                    tx.getType().name(),
                    tx.getStatus().name(),
                    tx.getTimestamp().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            ));
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error appending transaction: " + e.getMessage());
        }
    }
}
