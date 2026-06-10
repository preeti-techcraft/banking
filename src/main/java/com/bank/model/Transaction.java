package com.bank.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a single financial transaction.
 * Uses the Builder design pattern.
 */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String accountId;
    private final BigDecimal amount;
    private final TransactionType type;
    private final LocalDateTime timestamp;
    private final String description;
    private final String targetAccountId; // For transfers

    private Transaction(Builder builder) {
        this.id = builder.id != null ? builder.id : UUID.randomUUID().toString();
        this.accountId = builder.accountId;
        this.amount = builder.amount;
        this.type = builder.type;
        this.timestamp = builder.timestamp != null ? builder.timestamp : LocalDateTime.now();
        this.description = builder.description;
        this.targetAccountId = builder.targetAccountId;
    }

    public String getId() { return id; }
    public String getAccountId() { return accountId; }
    public BigDecimal getAmount() { return amount; }
    public TransactionType getType() { return type; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDescription() { return description; }
    public String getTargetAccountId() { return targetAccountId; }

    @Override
    public String toString() {
        return "Transaction{" +
                "id='" + id + '\'' +
                ", type=" + type +
                ", amount=" + amount +
                ", timestamp=" + timestamp +
                '}';
    }

    public static class Builder {
        private String id;
        private String accountId;
        private BigDecimal amount;
        private TransactionType type;
        private LocalDateTime timestamp;
        private String description;
        private String targetAccountId;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder accountId(String accountId) {
            this.accountId = accountId;
            return this;
        }

        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder type(TransactionType type) {
            this.type = type;
            return this;
        }

        public Builder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder targetAccountId(String targetAccountId) {
            this.targetAccountId = targetAccountId;
            return this;
        }

        public Transaction build() {
            if (accountId == null || amount == null || type == null) {
                throw new IllegalStateException("AccountId, amount, and type are required");
            }
            return new Transaction(this);
        }
    }
}
