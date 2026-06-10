package com.bank.util;

import com.bank.util.Logger;
import com.bank.model.Transaction;

/**
 * Concrete observer that simulates sending an email notification.
 */
public class EmailNotificationListener implements EventListener {
    private final Logger logger = Logger.getInstance();

    @Override
    public void onTransactionCompleted(Transaction transaction) {
        // Simulate email sending
        logger.info("EMAIL NOTIFICATION: Transaction completed -> " + transaction.getId() + 
                    " Type: " + transaction.getType() + 
                    " Amount: " + transaction.getAmount());
    }
}
