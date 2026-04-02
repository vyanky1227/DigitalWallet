package com.wallet;

import com.wallet.exceptions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service class handling all the core business logic.
 * It maintains the in-memory state of users, accounts, and transactions,
 * and delegates File I/O persistence to FileManager.
 */
public class WalletService {

    private List<User> users;
    private List<Account> accounts;
    private List<Transaction> transactions;

    /**
     * Constructs the WalletService and initializes lists from files.
     */
    public WalletService() {
        this.users = FileManager.loadUsers();
        this.accounts = FileManager.loadAccounts();
        this.transactions = FileManager.loadTransactions();
    }

    /**
     * Registers a new User and creating a corresponding Account.
     *
     * @param name     the user's name
     * @param email    the user's email
     * @param password the password (plaintext or hash)
     * @return the newly created Account
     * @throws DuplicateUserException if the email already exists
     */
    public Account register(String name, String email, String password) throws DuplicateUserException {
        if (users.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email))) {
            throw new DuplicateUserException("A user with this email already exists: " + email);
        }

        String newUserId = UUID.randomUUID().toString();
        User newUser = new User(newUserId, name, email, password);
        users.add(newUser);
        FileManager.saveUser(newUser);

        String newAccountId = "ACC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Account newAccount = new Account(newAccountId, newUserId, BigDecimal.ZERO, LocalDateTime.now());
        accounts.add(newAccount);
        FileManager.saveAccounts(accounts); // Re-saving all since saveAccount is a full re-write

        return newAccount;
    }

    /**
     * Validates credentials and returns the User object.
     *
     * @param email    the user's email
     * @param password the user's password
     * @return the matched User
     * @throws AuthenticationException if validation fails
     */
    public User login(String email, String password) throws AuthenticationException {
        return users.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email) && u.getPasswordHash().equals(password))
                .findFirst()
                .orElseThrow(() -> new AuthenticationException("Invalid credentials. Please try again."));
    }

    /**
     * Retrieves the account associated with the given userId.
     *
     * @param userId the user ID
     * @return the Account object
     * @throws AccountNotFoundException if no account is found
     */
    public Account getAccountByUserId(String userId) throws AccountNotFoundException {
        return accounts.stream()
                .filter(a -> a.getUserId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new AccountNotFoundException("No account found for user: " + userId));
    }

    /**
     * Deposits money into the given account.
     *
     * @param accountId the account ID
     * @param amount    the amount to deposit
     * @throws InvalidAmountException if amount is <= 0
     * @throws AccountNotFoundException if account is invalid
     */
    public void deposit(String accountId, BigDecimal amount) throws InvalidAmountException, AccountNotFoundException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Deposit amount must be greater than zero.");
        }

        Account acc = getAccountById(accountId);
        acc.setBalance(acc.getBalance().add(amount));

        Transaction tx = generateTransaction(null, accountId, amount, TransactionType.DEPOSIT, TransactionStatus.SUCCESS);
        transactions.add(tx);

        FileManager.saveAccounts(accounts);
        FileManager.appendTransaction(tx);
    }

    /**
     * Withdraws money from the given account.
     *
     * @param accountId the account ID
     * @param amount    the amount to withdraw
     * @throws InvalidAmountException     if amount is <= 0
     * @throws InsufficientFundsException if the balance is too low
     * @throws AccountNotFoundException   if account is invalid
     */
    public void withdraw(String accountId, BigDecimal amount) throws InvalidAmountException, InsufficientFundsException, AccountNotFoundException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }

        Account acc = getAccountById(accountId);
        if (acc.getBalance().compareTo(amount) < 0) {
            Transaction failedTx = generateTransaction(accountId, null, amount, TransactionType.WITHDRAWAL, TransactionStatus.FAILED);
            transactions.add(failedTx);
            FileManager.appendTransaction(failedTx);
            throw new InsufficientFundsException("Insufficient funds. Current balance: " + acc.getBalance());
        }

        acc.setBalance(acc.getBalance().subtract(amount));
        Transaction tx = generateTransaction(accountId, null, amount, TransactionType.WITHDRAWAL, TransactionStatus.SUCCESS);
        transactions.add(tx);

        FileManager.saveAccounts(accounts);
        FileManager.appendTransaction(tx);
    }

    /**
     * Transfers money from one user to another securely.
     *
     * @param fromAccountId the sender's account ID
     * @param toUserId      the recipient's User ID
     * @param amount        the amount to transfer
     * @throws InvalidAmountException     if amount is <= 0
     * @throws InsufficientFundsException if sender does not have enough funds
     * @throws AccountNotFoundException   if recipient account is not found
     */
    public void transfer(String fromAccountId, String toUserId, BigDecimal amount) 
            throws InvalidAmountException, InsufficientFundsException, AccountNotFoundException {
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Transfer amount must be greater than zero.");
        }

        Account senderAcc = getAccountById(fromAccountId);
        Account recipientAcc = getAccountByUserId(toUserId);

        if (senderAcc.getAccountId().equals(recipientAcc.getAccountId())) {
            throw new InvalidAmountException("Cannot transfer funds to yourself.");
        }

        if (senderAcc.getBalance().compareTo(amount) < 0) {
            Transaction failedTx = generateTransaction(senderAcc.getAccountId(), recipientAcc.getAccountId(), amount, TransactionType.TRANSFER, TransactionStatus.FAILED);
            transactions.add(failedTx);
            FileManager.appendTransaction(failedTx);
            throw new InsufficientFundsException("Insufficient funds for transfer.");
        }

        // Apply debit
        senderAcc.setBalance(senderAcc.getBalance().subtract(amount));

        try {
            // Apply credit
            recipientAcc.setBalance(recipientAcc.getBalance().add(amount));
            
            Transaction tx = generateTransaction(senderAcc.getAccountId(), recipientAcc.getAccountId(), amount, TransactionType.TRANSFER, TransactionStatus.SUCCESS);
            transactions.add(tx);

            FileManager.saveAccounts(accounts);
            FileManager.appendTransaction(tx);

        } catch (Exception e) {
            // Manual Rollback if applying credit fails for some unexpected runtime reason
            senderAcc.setBalance(senderAcc.getBalance().add(amount)); // Re-credit
            
            Transaction failedTx = generateTransaction(senderAcc.getAccountId(), recipientAcc.getAccountId(), amount, TransactionType.TRANSFER, TransactionStatus.FAILED);
            transactions.add(failedTx);
            FileManager.appendTransaction(failedTx);
            
            throw new RuntimeException("Transfer failed during critical section. Transaction rolled back.");
        }
    }

    /**
     * Returns history of an account.
     *
     * @param accountId the account ID
     * @return list of relevant transactions
     */
    public List<Transaction> getHistory(String accountId) {
        return transactions.stream()
                .filter(tx -> accountId.equals(tx.getFromAccountId()) || accountId.equals(tx.getToAccountId()))
                .collect(Collectors.toList());
    }
    
    private Account getAccountById(String accountId) throws AccountNotFoundException {
        return accounts.stream()
                .filter(a -> a.getAccountId().equals(accountId))
                .findFirst()
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));
    }
    
    private Transaction generateTransaction(String fromAcc, String toAcc, BigDecimal amount, TransactionType type, TransactionStatus status) {
        String txnId = "TXN-" + UUID.randomUUID().toString();
        // Replacing null with "SYSTEM" for clarity in flat files
        if (fromAcc == null) fromAcc = "SYSTEM";
        if (toAcc == null) toAcc = "SYSTEM";
        return Transaction.create(txnId, fromAcc, toAcc, amount, type, status, LocalDateTime.now());
    }
}
