package com.wallet;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a discrete monetary operation (deposit, withdrawal, transfer) 
 * connecting accounts.
 */
public class Transaction {
    private String txnId;
    private String fromAccountId;
    private String toAccountId;
    private BigDecimal amount;
    private TransactionType type;
    private TransactionStatus status;
    private LocalDateTime timestamp;

    private Transaction() {}

    /**
     * Factory method for creating an outgoing/incoming transfer transaction, or deposit/withdrawal.
     */
    public static Transaction create(String txnId, String fromAccountId, String toAccountId, 
                                     BigDecimal amount, TransactionType type, 
                                     TransactionStatus status, LocalDateTime timestamp) {
        Transaction tx = new Transaction();
        tx.txnId = txnId;
        tx.fromAccountId = fromAccountId;
        tx.toAccountId = toAccountId;
        tx.amount = amount;
        tx.type = type;
        tx.status = status;
        tx.timestamp = timestamp;
        return tx;
    }

    public String getTxnId() { return txnId; }
    public String getFromAccountId() { return fromAccountId; }
    public String getToAccountId() { return toAccountId; }
    public BigDecimal getAmount() { return amount; }
    public TransactionType getType() { return type; }
    public TransactionStatus getStatus() { return status; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
