package com.bank.util;

import com.bank.model.Transaction;

/**
 * Observer interface for transaction events.
 */
public interface EventListener {
    void onTransactionCompleted(Transaction transaction);
}
