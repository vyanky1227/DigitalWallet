package com.wallet;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a User Account holding the balance.
 */
public class Account {
    private String accountId;
    private String userId;
    private BigDecimal balance;
    private LocalDateTime createdAt;

    /**
     * Constructs a new Account.
     *
     * @param accountId the unique account identifier
     * @param userId    the associated user identifier
     * @param balance   the current balance
     * @param createdAt the time the account was created
     */
    public Account(String accountId, String userId, BigDecimal balance, LocalDateTime createdAt) {
        this.accountId = accountId;
        this.userId = userId;
        this.balance = balance;
        this.createdAt = createdAt;
    }

    public String getAccountId() { return accountId; }
    public String getUserId() { return userId; }
    public BigDecimal getBalance() { return balance; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    /**
     * Sets the balance of the account.
     *
     * @param balance the new balance to set
     */
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
